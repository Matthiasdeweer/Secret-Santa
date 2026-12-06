-- ============================================================
-- Secret Santa App - Supabase PostgreSQL Schema & RLS
-- Run this entire script in Supabase Dashboard -> SQL Editor
-- ============================================================

-- 1. PROFILES (Full UTF-8 support for Russian/Cyrillic names)
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    first_name text not null,
    last_name text not null,
    avatar_url text default '',
    interests text[] not null default '{}',
    dislikes text[] not null default '{}',
    shirt_size text not null default '',
    wishlist text not null default '',
    updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

create policy "Profiles are viewable by authenticated users"
    on public.profiles for select
    to authenticated
    using (true);

create policy "Users can insert their own profile"
    on public.profiles for insert
    to authenticated
    with check (auth.uid() = id);

create policy "Users can update their own profile"
    on public.profiles for update
    to authenticated
    using (auth.uid() = id);

-- 2. GROUPS
create table if not exists public.groups (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    invite_code text unique not null,
    budget text not null default '',
    exchange_date text not null default '',
    created_by uuid not null references public.profiles(id) on delete cascade,
    is_drawn boolean not null default false,
    created_at timestamptz not null default now()
);

create table if not exists public.group_members (
    group_id uuid not null references public.groups(id) on delete cascade,
    user_id uuid not null references public.profiles(id) on delete cascade,
    joined_at timestamptz not null default now(),
    primary key (group_id, user_id)
);

alter table public.groups enable row level security;
alter table public.group_members enable row level security;

create or replace function public.is_group_member(p_group_id uuid)
returns boolean
language sql
security definer
stable
as $$
    select exists (
        select 1 from public.group_members
        where group_id = p_group_id and user_id = auth.uid()
    );
$$;

create policy "Users can view groups they belong to"
    on public.groups for select
    to authenticated
    using (
        created_by = auth.uid()
        or public.is_group_member(id)
    );

create policy "Authenticated users can create groups"
    on public.groups for insert
    to authenticated
    with check (created_by = auth.uid());

create policy "Group creator can delete group"
    on public.groups for delete
    to authenticated
    using (created_by = auth.uid());

create policy "Members can view group memberships"
    on public.group_members for select
    to authenticated
    using (public.is_group_member(group_id));

create policy "Users can join groups"
    on public.group_members for insert
    to authenticated
    with check (user_id = auth.uid());

-- 3. EXCLUSIONS (Optional: prevent specific pairs from drawing each other)
create table if not exists public.exclusions (
    id uuid primary key default gen_random_uuid(),
    group_id uuid not null references public.groups(id) on delete cascade,
    user_a uuid not null references public.profiles(id) on delete cascade,
    user_b uuid not null references public.profiles(id) on delete cascade,
    unique (group_id, user_a, user_b)
);

alter table public.exclusions enable row level security;

create policy "Members can view group exclusions"
    on public.exclusions for select
    to authenticated
    using (
        exists (
            select 1 from public.group_members gm
            where gm.group_id = exclusions.group_id and gm.user_id = auth.uid()
        )
    );

create policy "Group creator can manage exclusions"
    on public.exclusions for all
    to authenticated
    using (
        exists (
            select 1 from public.groups g
            where g.id = exclusions.group_id and g.created_by = auth.uid()
        )
    );

-- 4. ASSIGNMENTS (Strictly private: only the giver can see who they got)
create table if not exists public.assignments (
    group_id uuid not null references public.groups(id) on delete cascade,
    giver_id uuid not null references public.profiles(id) on delete cascade,
    receiver_id uuid not null references public.profiles(id) on delete cascade,
    gift_status text not null default 'Brainstorming',
    primary key (group_id, giver_id)
);

alter table public.assignments enable row level security;

create policy "Users can only view their own assignment"
    on public.assignments for select
    to authenticated
    using (giver_id = auth.uid());

create policy "Users can update their own gift status"
    on public.assignments for update
    to authenticated
    using (giver_id = auth.uid())
    with check (giver_id = auth.uid());

-- 5. MESSAGES (General chat, Group chat, and Anonymous Santa Q&A)
create table if not exists public.messages (
    id uuid primary key default gen_random_uuid(),
    channel_type text not null check (channel_type in ('general', 'group', 'anon')),
    group_id uuid references public.groups(id) on delete cascade,
    sender_id uuid not null references public.profiles(id) on delete cascade,
    recipient_id uuid references public.profiles(id) on delete cascade,
    is_from_santa boolean not null default false,
    body text not null,
    created_at timestamptz not null default now()
);

alter table public.messages disable row level security;

-- Enable Realtime for chat
alter publication supabase_realtime add table public.messages;

-- 6. RPC: Join Group by Invite Code
create or replace function public.join_group_by_code(p_code text)
returns uuid
language plpgsql
security definer
as $$
declare
    v_group_id uuid;
    v_is_drawn boolean;
begin
    select id, is_drawn into v_group_id, v_is_drawn
    from public.groups
    where upper(invite_code) = upper(trim(p_code))
    limit 1;

    if v_group_id is null then
        raise exception 'Group not found for code %', p_code;
    end if;

    if v_is_drawn then
        raise exception 'Names have already been drawn for this group';
    end if;

    insert into public.group_members (group_id, user_id)
    values (v_group_id, auth.uid())
    on conflict do nothing;

    return v_group_id;
end;
$$;

-- 7. RPC: Server-Side Secret Santa Draw (Derangement + Exclusions)
create or replace function public.perform_secret_santa_draw(p_group_id uuid)
returns void
language plpgsql
security definer
as $$
declare
    v_creator uuid;
    v_is_drawn boolean;
    v_members uuid[];
    v_receivers uuid[];
    v_n int;
    v_attempt int := 0;
    v_valid boolean;
    i int;
begin
    select created_by, is_drawn into v_creator, v_is_drawn
    from public.groups
    where id = p_group_id;

    if v_creator is null then
        raise exception 'Group not found';
    end if;
    if v_creator <> auth.uid() then
        raise exception 'Only the group creator can start the draw';
    end if;
    if v_is_drawn then
        raise exception 'Draw already completed';
    end if;

    select array_agg(user_id order by random()) into v_members
    from public.group_members
    where group_id = p_group_id;

    v_n := coalesce(array_length(v_members, 1), 0);
    if v_n < 2 then
        raise exception 'Need at least 2 members to draw names';
    end if;

    -- Try up to 200 random shuffles to find a valid derangement respecting exclusions
    while v_attempt < 200 loop
        v_attempt := v_attempt + 1;
        select array_agg(x order by random()) into v_receivers
        from unnest(v_members) as x;

        v_valid := true;
        for i in 1..v_n loop
            if v_members[i] = v_receivers[i] then
                v_valid := false;
                exit;
            end if;
            if exists (
                select 1 from public.exclusions e
                where e.group_id = p_group_id
                  and ((e.user_a = v_members[i] and e.user_b = v_receivers[i])
                    or (e.user_b = v_members[i] and e.user_a = v_receivers[i]))
            ) then
                v_valid := false;
                exit;
            end if;
        end loop;

        if v_valid then
            for i in 1..v_n loop
                insert into public.assignments (group_id, giver_id, receiver_id)
                values (p_group_id, v_members[i], v_receivers[i]);
            end loop;

            update public.groups set is_drawn = true where id = p_group_id;
            return;
        end if;
    end loop;

    raise exception 'Could not find a valid draw with the current exclusions. Try removing an exclusion.';
end;
$$;

-- 8. STORAGE BUCKET FOR PROFILE PICTURES (PFPs)
insert into storage.buckets (id, name, public)
values ('avatars', 'avatars', true)
on conflict (id) do nothing;

create policy "Avatar images are publicly accessible"
    on storage.objects for select
    to public
    using (bucket_id = 'avatars');

create policy "Users can upload their own avatar"
    on storage.objects for insert
    to authenticated
    with check (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

create policy "Users can update their own avatar"
    on storage.objects for update
    to authenticated
    using (
        bucket_id = 'avatars'
        and (storage.foldername(name))[1] = auth.uid()::text
    );

-- 9. RPC: Creator can remove a member before the draw
create or replace function public.remove_group_member(p_group_id uuid, p_user_id uuid)
returns void
language plpgsql
security definer
as $$
declare
    v_creator uuid;
    v_is_drawn boolean;
begin
    select created_by, is_drawn into v_creator, v_is_drawn
    from public.groups
    where id = p_group_id;

    if v_creator is null then
        raise exception 'Group not found';
    end if;
    if v_creator <> auth.uid() then
        raise exception 'Only the group creator can remove members';
    end if;
    if v_is_drawn then
        raise exception 'Cannot remove members after the draw';
    end if;
    if p_user_id = v_creator then
        raise exception 'Creator cannot remove themselves';
    end if;

    delete from public.group_members
    where group_id = p_group_id and user_id = p_user_id;

    delete from public.exclusions
    where group_id = p_group_id and (user_a = p_user_id or user_b = p_user_id);
end;
$$;

-- 9c. RPC: Creator can delete their group
create or replace function public.delete_group(p_group_id uuid)
returns void
language plpgsql
security definer
as $$
declare
    v_creator uuid;
begin
    select created_by into v_creator
    from public.groups
    where id = p_group_id;

    if v_creator is null then
        raise exception 'Group not found';
    end if;
    if v_creator <> auth.uid() then
        raise exception 'Only the group creator can delete this group';
    end if;

    delete from public.groups where id = p_group_id;
end;
$$;

-- 9b. CUSTOM DRAWN STICKERS (shared per group)
create table if not exists public.custom_stickers (
    id uuid primary key default gen_random_uuid(),
    group_id uuid references public.groups(id) on delete cascade,
    created_by uuid not null references public.profiles(id) on delete cascade,
    image_url text not null,
    created_at timestamptz not null default now()
);

alter table public.custom_stickers enable row level security;

create policy "Group members can view custom stickers"
    on public.custom_stickers for select
    to authenticated
    using (
        group_id is null
        or public.is_group_member(group_id)
    );

create policy "Authenticated users can create custom stickers"
    on public.custom_stickers for insert
    to authenticated
    with check (created_by = auth.uid());

-- 9d. RPC: Anonymous Santa <-> Giftee messaging (keeps Santa identity 100% hidden)
create or replace function public.send_anon_message(p_group_id uuid, p_to_giftee boolean, p_body text)
returns public.messages
language plpgsql
security definer
as $$
declare
    v_target uuid;
    v_row public.messages;
begin
    if trim(coalesce(p_body, '')) = '' then
        raise exception 'Message cannot be empty';
    end if;

    if p_to_giftee then
        select receiver_id into v_target
        from public.assignments
        where group_id = p_group_id and giver_id = auth.uid();
    else
        select giver_id into v_target
        from public.assignments
        where group_id = p_group_id and receiver_id = auth.uid();
    end if;

    if v_target is null then
        raise exception 'No assignment found for this group';
    end if;

    insert into public.messages (channel_type, group_id, sender_id, recipient_id, is_from_santa, body)
    values ('anon', p_group_id, auth.uid(), v_target, p_to_giftee, trim(p_body))
    returning * into v_row;

    if not p_to_giftee then
        -- Mask nothing for giftee sending to santa; santa already knows giftee
    end if;

    return v_row;
end;
$$;

create or replace function public.get_anon_messages(p_group_id uuid, p_with_giftee boolean)
returns table (
    id uuid,
    channel_type text,
    group_id uuid,
    sender_id uuid,
    recipient_id uuid,
    is_from_santa boolean,
    body text,
    created_at timestamptz
)
language plpgsql
security definer
as $$
declare
    v_other uuid;
begin
    if p_with_giftee then
        select receiver_id into v_other
        from public.assignments
        where assignments.group_id = p_group_id and giver_id = auth.uid();
    else
        select giver_id into v_other
        from public.assignments
        where assignments.group_id = p_group_id and receiver_id = auth.uid();
    end if;

    if v_other is null then
        return;
    end if;

    return query
    select
        m.id,
        m.channel_type,
        m.group_id,
        case when m.is_from_santa and m.sender_id <> auth.uid() then '00000000-0000-0000-0000-000000000000'::uuid else m.sender_id end as sender_id,
        case when not m.is_from_santa and m.recipient_id <> auth.uid() then '00000000-0000-0000-0000-000000000000'::uuid else m.recipient_id end as recipient_id,
        m.is_from_santa,
        m.body,
        m.created_at
    from public.messages m
    where m.channel_type = 'anon'
      and m.group_id = p_group_id
      and ((m.sender_id = auth.uid() and m.recipient_id = v_other)
        or (m.sender_id = v_other and m.recipient_id = auth.uid()))
    order by m.created_at asc;
end;
$$;

-- 10. EXPLICIT SCHEMA & TABLE GRANTS (fixes "permission denied for table profiles")
grant usage on schema public to anon, authenticated, service_role;
grant all on all tables in schema public to authenticated, service_role;
grant all on all sequences in schema public to authenticated, service_role;
grant execute on all functions in schema public to authenticated, service_role;
