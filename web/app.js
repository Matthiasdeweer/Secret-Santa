import { createClient } from 'https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2/+esm';

const SUPABASE_URL = 'https://rpfdoaufvzyfynhfltdi.supabase.co';
const SUPABASE_ANON_KEY = 'sb_publishable_ht1z17BS9uPAy2xgagrsQw_4DfY6aTh';
const supabase = createClient(SUPABASE_URL, SUPABASE_ANON_KEY);

const LANGS = {
  en: { label: 'English', createAcc: 'Create Account', title: 'Secret Santa', signInSub: 'Sign in with your username and password', regSub: 'Pick your language & register', firstHint: 'Name (e.g. Matthias)', lastHint: 'Surname (e.g. De Weer)', userHint: 'Username (no email needed)', passHint: 'Password (min 6 chars)', regBtn: 'Register & Continue', signBtn: 'Sign In', toSignIn: 'Already have an account? Sign In', toReg: 'New here? Create an account', navGroups: 'Groups', navChat: 'Chat', navMatch: 'My Match', navProf: 'Profile', settings: 'Settings — Language', noChat: 'Create or join a Secret Santa party to chat.', msgHint: 'Write a message...', saveEnter: 'Save & Enter App', save: 'Save Changes', signOut: 'Sign Out' },
  fr: { label: 'Français', createAcc: 'Créer un compte', title: 'Secret Santa', signInSub: 'Connectez-vous avec votre pseudo et mot de passe', regSub: 'Choisissez votre langue et inscrivez-vous', firstHint: 'Prénom (ex. Matthias)', lastHint: 'Nom (ex. Dupont)', userHint: 'Pseudo (pas besoin d\'e-mail)', passHint: 'Mot de passe (min 6 car.)', regBtn: 'S\'inscrire et continuer', signBtn: 'Se connecter', toSignIn: 'Déjà un compte ? Se connecter', toReg: 'Nouveau ? Créer un compte', navGroups: 'Groupes', navChat: 'Chat', navMatch: 'Mon Tirage', navProf: 'Profil', settings: 'Paramètres — Langue', noChat: 'Créez ou rejoignez un groupe pour discuter.', msgHint: 'Écrire un message...', saveEnter: 'Enregistrer et entrer', save: 'Enregistrer', signOut: 'Se déconnecter' },
  ru: { label: 'Русский', createAcc: 'Регистрация', title: 'Тайный Санта', signInSub: 'Войдите по логину и паролю', regSub: 'Выберите язык и зарегистрируйтесь', firstHint: 'Имя (напр. Иван)', lastHint: 'Фамилия (напр. Петров)', userHint: 'Логин (почта не нужна)', passHint: 'Пароль (мин. 6 символов)', regBtn: 'Зарегистрироваться', signBtn: 'Войти', toSignIn: 'Уже есть аккаунт? Войти', toReg: 'Нет аккаунта? Создать', navGroups: 'Группы', navChat: 'Чат', navMatch: 'Кому дарю', navProf: 'Профиль', settings: 'Настройки — Язык', noChat: 'Создайте или вступите в группу, чтобы общаться.', msgHint: 'Написать сообщение...', saveEnter: 'Сохранить и войти', save: 'Сохранить', signOut: 'Выйти' },
  tr: { label: 'Türkçe', createAcc: 'Hesap Oluştur', title: 'Gizli Noel Baba', signInSub: 'Kullanıcı adı ve şifre ile giriş yap', regSub: 'Dilini seç ve kayıt ol', firstHint: 'Ad (ör. Mehmet)', lastHint: 'Soyad (ör. Yılmaz)', userHint: 'Kullanıcı Adı (e-posta gerekmez)', passHint: 'Şifre (en az 6 karakter)', regBtn: 'Kayıt Ol ve Devam Et', signBtn: 'Giriş Yap', toSignIn: 'Zaten hesabın var mı? Giriş Yap', toReg: 'Yeni misin? Hesap oluştur', navGroups: 'Gruplar', navChat: 'Sohbet', navMatch: 'Eşleşmem', navProf: 'Profil', settings: 'Ayarlar — Dil', noChat: 'Sohbet etmek için bir gruba katıl.', msgHint: 'Bir mesaj yaz...', saveEnter: 'Kaydet ve Giriş Yap', save: 'Değişiklikleri Kaydet', signOut: 'Çıkış Yap' },
  es: { label: 'Español', createAcc: 'Crear Cuenta', title: 'Amigo Invisible', signInSub: 'Inicia sesión con tu usuario y contraseña', regSub: 'Elige tu idioma y regístrate', firstHint: 'Nombre (ej. Carlos)', lastHint: 'Apellido (ej. García)', userHint: 'Usuario (sin correo)', passHint: 'Contraseña (mín. 6)', regBtn: 'Registrarse y continuar', signBtn: 'Iniciar Sesión', toSignIn: '¿Ya tienes cuenta? Inicia sesión', toReg: '¿Nuevo aquí? Crear una cuenta', navGroups: 'Grupos', navChat: 'Chat', navMatch: 'Mi Amigo', navProf: 'Perfil', settings: 'Ajustes — Idioma', noChat: 'Únete a un grupo para chatear.', msgHint: 'Escribe un mensaje...', saveEnter: 'Guardar y Entrar', save: 'Guardar Cambios', signOut: 'Cerrar Sesión' },
  de: { label: 'Deutsch', createAcc: 'Konto erstellen', title: 'Wichteln', signInSub: 'Mit Benutzername und Passwort anmelden', regSub: 'Sprache wählen & registrieren', firstHint: 'Vorname (z. B. Lukas)', lastHint: 'Nachname (z. B. Müller)', userHint: 'Benutzername (keine E-Mail)', passHint: 'Passwort (min. 6 Zeichen)', regBtn: 'Registrieren & weiter', signBtn: 'Anmelden', toSignIn: 'Schon ein Konto? Anmelden', toReg: 'Neu hier? Konto erstellen', navGroups: 'Gruppen', navChat: 'Chat', navMatch: 'Mein Los', navProf: 'Profil', settings: 'Einstellungen — Sprache', noChat: 'Tritt einer Gruppe bei, um zu chatten.', msgHint: 'Nachricht schreiben...', saveEnter: 'Speichern & starten', save: 'Änderungen speichern', signOut: 'Abmelden' }
};

const STICKERS = ['🎅', '🎄', '🎁', '⛄', '🦌', '❄️', '🔔', '🧦', '🍪', '✨', '🎉', '❤️', '😂', '🤔', '👍', '🤫'];

const CATEGORIES = [
  { title: 'Drinks & Snacks', options: ['Coffee', 'Tea / Matcha', 'Dark Chocolate', 'Milk Chocolate', 'Sweets & Candy', 'Savory Snacks', 'Craft Soda / Juice'] },
  { title: 'Hobbies & Free Time', options: ['Video Games', 'Books & Manga', 'Anime', 'Movies & Series', 'Music & Vinyl', 'Photography', 'Cooking & Baking', 'Gym / Running', 'Art & DIY', 'Travel', 'Pets & Animals'] },
  { title: 'Style & Cozy', options: ['Warm Socks / Hoodies', 'Jewelry / Accessories', 'Perfume / Skincare', 'Candles & Room Decor', 'Plants', 'Tech & Gadgets', 'Desk Setup', 'Board Games', 'Stationery & Notebooks'] },
  { title: 'Favorite Colors', options: ['Black / Neutral', 'Warm / Earthy', 'Pastel', 'Bright / Colorful', 'Red / Burgundy'] },
  { title: 'Gift Vibe', options: ['Practical & Useful', 'Funny / Meme', 'Cozy & Relaxing', 'Handmade', 'Experience / Ticket', 'Surprise Me!'] }
];

const DISLIKES = ['Nuts', 'Dairy / Lactose', 'Alcohol', 'Strong Perfume', 'Spicy Food', 'Clothes (sizing)', 'Clutter / Knick-knacks'];
const SHIRT_SIZES = ['XS', 'S', 'M', 'L', 'XL', 'XXL', 'Skip'];
const GIFT_STATUSES = ['Brainstorming', 'Bought', 'Wrapped', 'Ready'];

const IDEA_MAP = {
  'Coffee': ['Specialty coffee beans', 'Insulated travel mug', 'Milk frother or pour-over dripper'],
  'Tea / Matcha': ['Loose-leaf tea sampler', 'Matcha whisk set', 'Double-wall glass mug'],
  'Chocolate & Sweets': ['Artisan chocolate box', 'Imported candy variety pack', 'Hot cocoa bomb set'],
  'Savory Snacks': ['Gourmet nuts/jerky/chips box', 'Truffle or hot sauce trio', 'Cheese & cracker kit'],
  'Craft Soda / Juice': ['Craft soda tasting pack', 'Reusable glass bottle', 'Cocktail/mocktail syrup set'],
  'Video Games': ['Steam/PSN/Nintendo gift card', 'Desk mat or controller stand', 'Cozy gaming socks'],
  'Books & Manga': ['Bestseller paperback or manga vol.', 'Clip-on reading light', 'Canvas tote bag + bookmark'],
  'Music & Vinyl': ['Band merch or vinyl record', 'Headphone stand', 'Portable mini Bluetooth speaker'],
  'Cooking & Baking': ['Quality olive oil or spice set', 'Silicone baking mat / apron', 'Digital kitchen thermometer'],
  'Fitness & Sport': ['Insulated gym bottle', 'Resistance bands set', 'Microfiber sports towel'],
  'Art & DIY': ['Sketchbook & fineliner pens', 'Paint-by-numbers / LEGO mini set', 'Air-dry clay starter kit'],
  'Warm Socks / Hoodies': ['Merino or fleece cozy socks', 'Oversized blanket hoodie', 'Soft knit beanie'],
  'Candles & Room Decor': ['Soy scented candle', 'Warm LED desk/fairy lamp', 'Minimalist ceramic planter'],
  'Tech & Gadgets': ['Magnetic power bank', 'Braided USB-C cable organizer', 'Tile / smart tracker tag'],
  'Board Games': ['Compact card game (Codenames, Uno Flip)', 'Travel chess / dice tray', 'Party trivia game'],
  'Stationery & Notebooks': ['Dotted hardcover journal', 'Smooth gel pen pack', 'Desk calendar or sticky note set'],
  'Practical & Useful': ['Everyday multi-tool / keychain light', 'Quality umbrella', 'Phone stand for desk'],
  'Funny / Meme': ['Custom printed mug', 'Ridiculous socks', 'Mini desktop punching bag / novelty item'],
  'Cozy & Relaxing': ['Weighted eye mask', 'Bath salts / shower steamers', 'Plush throw blanket'],
  'Handmade': ['Homemade cookies in a jar', 'Framed photo + handwritten card', 'Custom playlist + small treat'],
  'Experience / Ticket': ['Cinema / coffee shop voucher', 'Escape room or bowling pass', 'Museum or concert contribution']
};

const state = {
  lang: localStorage.getItem('ss_lang') || 'en',
  user: null,
  profile: null,
  profilesById: {},
  groups: [],
  selectedGroup: null,
  groupMembers: [],
  assignment: null,
  assignmentsByGroup: {},
  tab: 'groups',
  viewingGroupDetail: false,
  isOnboarding: false,
  isSignUp: false,
  showStickers: false,
  error: '',
  chatChannel: { type: 'none', groupId: null, toGiftee: true },
  messages: [],
  realtimeSub: null,
  pendingAvatarBlob: null,
  pendingAvatarPreview: ''
};

const t = () => LANGS[state.lang] || LANGS.en;

function usernameToEmail(username) {
  const bytes = new TextEncoder().encode(username.trim().toLowerCase());
  const hex = Array.from(bytes).map(b => b.toString(16).padStart(2, '0')).join('');
  return `u_${hex}@secretsanta.app`;
}

const esc = (s = '') => String(s)
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;');

const fullName = (p) => [p?.first_name, p?.last_name].filter(Boolean).join(' ') || 'Friend';

const avatarHtml = (name, url, size = 42) => {
  if (url) {
    return `<img class="avatar" src="${esc(url)}" alt="${esc(name)}" style="width:${size}px;height:${size}px">`;
  }
  const initials = (name || '?').trim().split(/\s+/).slice(0, 2).map(w => w[0]?.toUpperCase() || '').join('') || '?';
  return `<span class="avatar-fallback" style="width:${size}px;height:${size}px;font-size:${Math.round(size * 0.36)}px">${esc(initials)}</span>`;
};

function suggestIdeas(interests = []) {
  if (!interests.length) {
    return ['Ask them an anonymous question in Chat!', 'Cozy throw blanket or insulated mug', 'Snack & hot chocolate gift box'];
  }
  return [...new Set(interests.flatMap(i => IDEA_MAP[i] || []))].slice(0, 6);
}

async function compressImage(file, maxDim = 512) {
  const bitmap = await createImageBitmap(file);
  const ratio = Math.max(bitmap.width, bitmap.height) / maxDim;
  const w = ratio > 1 ? Math.round(bitmap.width / ratio) : bitmap.width;
  const h = ratio > 1 ? Math.round(bitmap.height / ratio) : bitmap.height;
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  canvas.getContext('2d').drawImage(bitmap, 0, 0, w, h);
  return new Promise(resolve => canvas.toBlob(resolve, 'image/jpeg', 0.8));
}

async function init() {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }
  const { data: { session } } = await supabase.auth.getSession();
  if (session?.user) {
    state.user = session.user;
    await loadAllData();
  } else {
    render();
  }
}

async function loadAllData() {
  const uid = state.user.id;
  const [{ data: profile }, { data: allProfiles }, { data: groups }, { data: allAssigns }] = await Promise.all([
    supabase.from('profiles').select('*').eq('id', uid).maybeSingle(),
    supabase.from('profiles').select('*'),
    supabase.from('groups').select('*').order('created_at', { ascending: false }),
    supabase.from('assignments').select('*').eq('giver_id', uid)
  ]);

  state.profile = profile || { id: uid, first_name: '', last_name: '', avatar_url: '', interests: [], dislikes: [], shirt_size: '', wishlist: '' };
  state.isOnboarding = !state.profile.first_name;
  state.profilesById = Object.fromEntries((allProfiles || []).map(p => [p.id, p]));
  state.groups = groups || [];
  state.assignmentsByGroup = Object.fromEntries((allAssigns || []).map(a => [a.group_id, a]));

  if (state.groups.length && state.chatChannel.type === 'none') {
    state.chatChannel = { type: 'group', groupId: state.groups[0].id, toGiftee: true };
  }

  const firstDrawn = state.groups.find(g => g.is_drawn) || null;
  state.selectedGroup = firstDrawn;
  if (firstDrawn) {
    state.assignment = state.assignmentsByGroup[firstDrawn.id] || null;
  }

  await loadMessages();
  subscribeRealtime();
  render();
}

async function loadMessages() {
  state.messages = [];
  state.error = '';
  const ch = state.chatChannel;
  if (ch.type === 'none') return;
  if (ch.type === 'anon') {
    const { data, error } = await supabase.rpc('get_anon_messages', { p_group_id: ch.groupId, p_with_giftee: ch.toGiftee });
    if (error) { state.error = error.message; return; }
    state.messages = data || [];
    return;
  }
  const { data, error } = await supabase.from('messages').select('*')
    .eq('channel_type', 'group')
    .eq('group_id', ch.groupId)
    .order('created_at', { ascending: true });
  if (error) { state.error = error.message; return; }
  state.messages = data || [];
}

function subscribeRealtime() {
  if (state.realtimeSub) supabase.removeChannel(state.realtimeSub);
  state.realtimeSub = supabase.channel('public-messages')
    .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'messages' }, ({ new: msg }) => {
      const ch = state.chatChannel;
      const uid = state.user?.id;
      const match =
        (ch.type === 'group' && msg.channel_type === 'group' && msg.group_id === ch.groupId) ||
        (ch.type === 'anon' && msg.channel_type === 'anon' && msg.group_id === ch.groupId &&
          ((ch.toGiftee && ((msg.is_from_santa && msg.sender_id === uid) || (!msg.is_from_santa && msg.recipient_id === uid))) ||
           (!ch.toGiftee && ((!msg.is_from_santa && msg.sender_id === uid) || (msg.is_from_santa && msg.recipient_id === uid)))));
      if (match) {
        if (state.messages.some(m => m.id === msg.id)) return;
        const safeMsg = (msg.channel_type === 'anon' && msg.is_from_santa && msg.sender_id !== uid)
          ? { ...msg, sender_id: '00000000-0000-0000-0000-000000000000' }
          : msg;
        state.messages.push(safeMsg);
        render();
        const box = document.getElementById('chatMessages');
        if (box) box.scrollTop = box.scrollHeight;
      }
    })
    .subscribe();
}

function render() {
  const root = document.getElementById('app');
  if (!state.user) {
    root.innerHTML = renderAuth();
    bindAuth();
    return;
  }
  if (state.isOnboarding) {
    root.innerHTML = `<div class="main-content">${renderProfileForm(true)}</div>`;
    bindProfileForm(true);
    return;
  }
  if (state.viewingGroupDetail && state.selectedGroup) {
    root.innerHTML = `<div class="main-content">${renderGroupDetail()}</div>${renderBottomNav()}`;
    bindGroupDetail();
    bindNav();
    return;
  }

  let body = '';
  if (state.tab === 'groups') body = `<div class="main-content">${renderGroups()}</div>`;
  if (state.tab === 'chat') body = `<div class="main-content chat-mode">${renderChat()}</div>`;
  if (state.tab === 'match') body = `<div class="main-content">${renderMatch()}</div>`;
  if (state.tab === 'profile') body = `<div class="main-content">${renderProfileForm(false)}</div>`;

  root.innerHTML = `${body}${renderBottomNav()}`;
  if (state.tab === 'groups') bindGroups();
  if (state.tab === 'chat') bindChat();
  if (state.tab === 'match') bindMatch();
  if (state.tab === 'profile') bindProfileForm(false);
  bindNav();
}

function renderLangChips() {
  return `<div class="chips" style="justify-content:center">${Object.entries(LANGS).map(([k, v]) =>
    `<span class="chip ${state.lang === k ? 'selected' : ''}" data-lang="${k}">${v.label}</span>`
  ).join('')}</div>`;
}

function renderAuth() {
  const s = t();
  return `
    <div class="main-content" style="display:flex;flex-direction:column;justify-content:center;min-height:100dvh">
      <div style="margin-bottom:18px">${renderLangChips()}</div>
      <div style="text-align:center;margin-bottom:20px">
        <img src="icon.jpg" alt="Icon" style="width:64px;height:64px;border-radius:16px;object-fit:cover;margin-bottom:12px" />
        <h1>${state.isSignUp ? s.createAcc : s.title}</h1>
        <div class="muted">${state.isSignUp ? s.regSub : s.signInSub}</div>
      </div>
      <div class="card">
        ${state.isSignUp ? `
          <input id="firstName" class="input" placeholder="${esc(s.firstHint)}" />
          <input id="lastName" class="input" placeholder="${esc(s.lastHint)}" />
        ` : ''}
        <input id="username" class="input" placeholder="${esc(s.userHint)}" />
        <input id="password" class="input" type="password" placeholder="${esc(s.passHint)}" />
        ${state.error ? `<div class="error-text">${esc(state.error)}</div>` : ''}
        <button id="authSubmit" class="btn btn-primary">${state.isSignUp ? s.regBtn : s.signBtn}</button>
      </div>
      <button id="toggleAuth" class="btn btn-ghost">${state.isSignUp ? s.toSignIn : s.toReg}</button>
    </div>
  `;
}

function bindAuth() {
  document.querySelectorAll('[data-lang]').forEach(el => {
    el.onclick = () => {
      state.lang = el.getAttribute('data-lang');
      localStorage.setItem('ss_lang', state.lang);
      render();
    };
  });
  document.getElementById('toggleAuth').onclick = () => {
    state.isSignUp = !state.isSignUp;
    state.error = '';
    render();
  };
  document.getElementById('authSubmit').onclick = async () => {
    state.error = '';
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;
    if (!username || password.length < 6) { state.error = 'Username & 6+ char password required.'; render(); return; }
    const email = usernameToEmail(username);
    if (state.isSignUp) {
      const first_name = document.getElementById('firstName').value.trim();
      const last_name = document.getElementById('lastName').value.trim();
      if (!first_name || !last_name) { state.error = 'Please enter your name and surname.'; render(); return; }
      const { data, error } = await supabase.auth.signUp({ email, password });
      if (error) { state.error = error.message; render(); return; }
      if (!data.user) { state.error = 'Disable Confirm Email in Supabase Auth.'; render(); return; }
      state.user = data.user;
      await supabase.from('profiles').upsert({ id: data.user.id, first_name, last_name });
      await loadAllData();
    } else {
      const { data, error } = await supabase.auth.signInWithPassword({ email, password });
      if (error) { state.error = error.message; render(); return; }
      state.user = data.user;
      await loadAllData();
    }
  };
}

function renderProfileForm(isOnboarding) {
  const s = t();
  const p = state.profile;
  const interests = new Set(p.interests || []);
  const dislikes = new Set(p.dislikes || []);
  const preview = state.pendingAvatarPreview || p.avatar_url;

  return `
    <h1>${isOnboarding ? 'Quick Gift Questionnaire' : s.navProf}</h1>
    ${!isOnboarding ? `<div class="card"><h2>${s.settings}</h2>${renderLangChips()}</div>` : ''}

    <div class="card">
      <div class="row" style="margin-bottom:14px">
        ${avatarHtml(fullName(p), preview, 60)}
        <label class="btn btn-outline" style="width:auto;padding:9px 14px;font-size:14px">
          Choose Photo
          <input id="pfpInput" type="file" accept="image/*" hidden />
        </label>
      </div>
      <input id="profFirst" class="input" value="${esc(p.first_name)}" placeholder="${esc(s.firstHint)}" />
      <input id="profLast" class="input" value="${esc(p.last_name)}" placeholder="${esc(s.lastHint)}" />
    </div>

    ${CATEGORIES.map(cat => `
      <div class="card">
        <h2>${esc(cat.title)}</h2>
        <div class="chips">
          ${cat.options.map(opt => `
            <span class="chip ${interests.has(opt) ? 'selected' : ''}" data-interest="${esc(opt)}">${esc(opt)}</span>
          `).join('')}
        </div>
      </div>
    `).join('')}

    <div class="card">
      <h2>Allergies / Please Don't Gift</h2>
      <div class="chips">
        ${DISLIKES.map(opt => `
          <span class="chip ${dislikes.has(opt) ? 'selected' : ''}" data-dislike="${esc(opt)}">${esc(opt)}</span>
        `).join('')}
      </div>
    </div>

    <div class="card">
      <h2>T-Shirt / Hoodie Size (Optional)</h2>
      <div class="chips" style="margin-bottom:12px">
        ${SHIRT_SIZES.map(sz => `
          <span class="chip ${(p.shirt_size || 'Skip') === sz ? 'selected' : ''}" data-size="${esc(sz)}">${esc(sz)}</span>
        `).join('')}
      </div>
      <textarea id="profWishlist" rows="2" placeholder="Wishlist / Specific Notes (Optional)">${esc(p.wishlist)}</textarea>
    </div>

    ${state.error ? `<div class="error-text">${esc(state.error)}</div>` : ''}
    <button id="saveProfileBtn" class="btn btn-primary" style="margin-bottom:10px">${isOnboarding ? s.saveEnter : s.save}</button>
    ${!isOnboarding ? `<button id="signOutBtn" class="btn btn-outline">${s.signOut}</button>` : ''}
  `;
}

function bindProfileForm(isOnboarding) {
  document.querySelectorAll('[data-lang]').forEach(el => {
    el.onclick = () => {
      state.lang = el.getAttribute('data-lang');
      localStorage.setItem('ss_lang', state.lang);
      render();
    };
  });
  document.getElementById('pfpInput').onchange = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    state.pendingAvatarBlob = await compressImage(file);
    state.pendingAvatarPreview = URL.createObjectURL(state.pendingAvatarBlob);
    render();
  };

  document.querySelectorAll('[data-interest]').forEach(el => {
    el.onclick = () => {
      const val = el.getAttribute('data-interest');
      const set = new Set(state.profile.interests || []);
      set.has(val) ? set.delete(val) : set.add(val);
      state.profile.interests = [...set];
      render();
    };
  });

  document.querySelectorAll('[data-dislike]').forEach(el => {
    el.onclick = () => {
      const val = el.getAttribute('data-dislike');
      const set = new Set(state.profile.dislikes || []);
      set.has(val) ? set.delete(val) : set.add(val);
      state.profile.dislikes = [...set];
      render();
    };
  });

  document.querySelectorAll('[data-size]').forEach(el => {
    el.onclick = () => {
      const val = el.getAttribute('data-size');
      state.profile.shirt_size = val === 'Skip' ? '' : val;
      render();
    };
  });

  document.getElementById('saveProfileBtn').onclick = async () => {
    state.error = '';
    const first_name = document.getElementById('profFirst').value.trim();
    const last_name = document.getElementById('profLast').value.trim();
    const wishlist = document.getElementById('profWishlist').value.trim();
    if (!first_name || !last_name) { state.error = 'Name and surname are required.'; render(); return; }

    let avatar_url = state.profile.avatar_url || '';
    if (state.pendingAvatarBlob) {
      const path = `${state.user.id}/avatar_${Date.now()}.jpg`;
      const { error: upErr } = await supabase.storage.from('avatars').upload(path, state.pendingAvatarBlob, { contentType: 'image/jpeg', upsert: true });
      if (!upErr) {
        avatar_url = supabase.storage.from('avatars').getPublicUrl(path).data.publicUrl;
      }
      state.pendingAvatarBlob = null;
      state.pendingAvatarPreview = '';
    }

    const updated = {
      id: state.user.id,
      first_name,
      last_name,
      avatar_url,
      interests: state.profile.interests || [],
      dislikes: state.profile.dislikes || [],
      shirt_size: state.profile.shirt_size || '',
      wishlist
    };
    const { error } = await supabase.from('profiles').upsert(updated);
    if (error) { state.error = error.message; render(); return; }
    state.profile = updated;
    state.isOnboarding = false;
    if (isOnboarding) await loadAllData();
    else render();
  };

  const signOut = document.getElementById('signOutBtn');
  if (signOut) {
    signOut.onclick = async () => {
      await supabase.auth.signOut();
      state.user = null;
      state.profile = null;
      render();
    };
  }
}

function renderGroups() {
  return `
    <h1>Secret Santa Parties</h1>
    <div class="row" style="margin:12px 0 16px">
      <button id="createGroupBtn" class="btn btn-primary" style="flex:1">+ Create</button>
      <button id="joinGroupBtn" class="btn btn-outline" style="flex:1">Join Code</button>
    </div>
    ${state.error ? `<div class="error-text">${esc(state.error)}</div>` : ''}
    ${state.groups.length === 0 ? `
      <div class="card" style="text-align:center;padding:24px">
        <h2>No parties yet</h2>
        <div class="muted">Create a party for your friends or join with a 6-character invite code.</div>
      </div>
    ` : state.groups.map(g => `
      <div class="card" data-group-id="${esc(g.id)}" style="cursor:pointer">
        <div class="row-between">
          <div>
            <div style="font-weight:600;font-size:16px">${esc(g.name)}</div>
            <div class="muted">${[g.budget ? `Budget: ${g.budget}` : '', g.exchange_date].filter(Boolean).join(' • ')}</div>
            <div class="muted" style="font-size:12px;margin-top:4px">Code: <strong>${esc(g.invite_code)}</strong></div>
          </div>
          <span class="badge ${g.is_drawn ? 'badge-drawn' : 'badge-open'}">${g.is_drawn ? 'Drawn' : 'Open'}</span>
        </div>
      </div>
    `).join('')}
  `;
}

function bindGroups() {
  document.getElementById('createGroupBtn').onclick = async () => {
    const name = prompt('Party name (e.g. Friends 2026):');
    if (!name?.trim()) return;
    const budget = prompt('Budget (e.g. €25 or 2000₽):') || '';
    const exchange_date = prompt('Exchange date (e.g. Dec 25):') || '';
    const invite_code = Math.random().toString(36).substring(2, 8).toUpperCase();
    const { data, error } = await supabase.from('groups').insert({
      name: name.trim(),
      invite_code,
      budget: budget.trim(),
      exchange_date: exchange_date.trim(),
      created_by: state.user.id
    }).select().single();
    if (error) { state.error = error.message; render(); return; }
    await supabase.from('group_members').insert({ group_id: data.id, user_id: state.user.id });
    await loadAllData();
  };

  document.getElementById('joinGroupBtn').onclick = async () => {
    const code = prompt('Enter 6-character invite code:');
    if (!code?.trim()) return;
    const { error } = await supabase.rpc('join_group_by_code', { p_code: code.trim() });
    if (error) { state.error = error.message; render(); return; }
    await loadAllData();
  };

  document.querySelectorAll('[data-group-id]').forEach(el => {
    el.onclick = async () => {
      const id = el.getAttribute('data-group-id');
      state.selectedGroup = state.groups.find(g => g.id === id);
      const { data: memberRows } = await supabase.from('group_members').select('user_id').eq('group_id', id);
      const ids = new Set((memberRows || []).map(r => r.user_id));
      state.groupMembers = Object.values(state.profilesById).filter(p => ids.has(p.id));
      state.viewingGroupDetail = true;
      render();
    };
  });
}

function renderGroupDetail() {
  const g = state.selectedGroup;
  const isCreator = g.created_by === state.user.id;
  return `
    <div class="row-between" style="margin-bottom:14px">
      <button id="backGroupsBtn" class="btn btn-outline" style="width:auto;padding:8px 14px">← Back</button>
      <button id="openGroupChatBtn" class="btn btn-outline" style="width:auto;padding:8px 14px">Party Chat</button>
    </div>
    <h1>${esc(g.name)}</h1>
    <div class="card row-between">
      <div>
        <div class="muted" style="font-size:12px">Invite Code</div>
        <div style="font-size:20px;font-weight:700;color:var(--red)">${esc(g.invite_code)}</div>
      </div>
      <button id="copyCodeBtn" class="btn btn-outline" style="width:auto;padding:8px 14px">Copy</button>
    </div>

    ${g.is_drawn ? `
      <button id="revealMatchBtn" class="btn btn-primary" style="margin-bottom:14px">Reveal My Match</button>
    ` : isCreator ? `
      <button id="drawNamesBtn" class="btn btn-primary" style="margin-bottom:14px" ${state.groupMembers.length < 2 ? 'disabled' : ''}>
        ${state.groupMembers.length >= 2 ? `Draw Names (${state.groupMembers.length} friends)` : 'Need at least 2 members'}
      </button>
    ` : ''}

    ${state.error ? `<div class="error-text">${esc(state.error)}</div>` : ''}
    <h2>Members (${state.groupMembers.length})</h2>
    ${state.groupMembers.map(m => `
      <div class="card row" style="padding:12px">
        ${avatarHtml(fullName(m), m.avatar_url, 40)}
        <div>
          <div style="font-weight:600">${esc(fullName(m))}</div>
          <div class="muted" style="font-size:12px">${esc((m.interests || []).slice(0, 3).join(' • '))}</div>
        </div>
      </div>
    `).join('')}
  `;
}

function bindGroupDetail() {
  document.getElementById('backGroupsBtn').onclick = () => { state.viewingGroupDetail = false; render(); };
  document.getElementById('copyCodeBtn').onclick = () => { navigator.clipboard?.writeText(state.selectedGroup.invite_code); };
  document.getElementById('openGroupChatBtn').onclick = async () => {
    state.viewingGroupDetail = false;
    state.tab = 'chat';
    state.chatChannel = { type: 'group', groupId: state.selectedGroup.id, recipientId: null, recipientName: '', isFromSanta: false };
    await loadMessages();
    render();
  };
  const revealBtn = document.getElementById('revealMatchBtn');
  if (revealBtn) {
    revealBtn.onclick = async () => {
      state.viewingGroupDetail = false;
      state.tab = 'match';
      const { data } = await supabase.from('assignments').select('*').eq('group_id', state.selectedGroup.id).eq('giver_id', state.user.id).maybeSingle();
      state.assignment = data || null;
      render();
    };
  }
  const drawBtn = document.getElementById('drawNamesBtn');
  if (drawBtn) {
    drawBtn.onclick = async () => {
      const { error } = await supabase.rpc('perform_secret_santa_draw', { p_group_id: state.selectedGroup.id });
      if (error) { state.error = error.message; render(); return; }
      state.viewingGroupDetail = false;
      await loadAllData();
    };
  }
}

function renderMatch() {
  const drawn = state.groups.filter(g => g.is_drawn);
  if (!drawn.length) {
    return `
      <h1>My Match</h1>
      <div class="card">
        <h2>No draw yet</h2>
        <div class="muted">Once a party creator taps "Draw Names", your match will appear here.</div>
      </div>
    `;
  }
  const g = state.selectedGroup?.is_drawn ? state.selectedGroup : drawn[0];
  const receiver = state.assignment ? state.profilesById[state.assignment.receiver_id] : null;
  return `
    <h1>My Match</h1>
    ${drawn.length > 1 ? `
      <div class="chips" style="margin-bottom:14px">
        ${drawn.map(gr => `<span class="chip ${gr.id === g.id ? 'selected' : ''}" data-match-group="${esc(gr.id)}">${esc(gr.name)}</span>`).join('')}
      </div>
    ` : ''}
    ${receiver ? `
      <div class="reveal-card">
        <div class="muted-white">You are Secret Santa for</div>
        <div style="margin:12px 0">${avatarHtml(fullName(receiver), receiver.avatar_url, 80)}</div>
        <h1>${esc(fullName(receiver))}</h1>
        ${g.budget ? `<div class="muted-white">Budget: ${esc(g.budget)}</div>` : ''}
      </div>

      <button id="anonChatBtn" class="btn btn-outline" style="margin-bottom:14px">Ask ${esc(receiver.first_name)} Anonymously</button>

      <div class="card">
        <h2>What They Like</h2>
        <div class="chips" style="margin-bottom:10px">
          ${(receiver.interests || []).length ? receiver.interests.map(i => `<span class="chip">${esc(i)}</span>`).join('') : '<span class="muted">No preferences selected yet.</span>'}
        </div>
        ${(receiver.dislikes || []).length ? `
          <h2>Allergies / Avoid</h2>
          <div class="chips" style="margin-bottom:10px">
            ${receiver.dislikes.map(d => `<span class="chip warning">${esc(d)}</span>`).join('')}
          </div>
        ` : ''}
        ${receiver.shirt_size ? `<div class="muted">T-Shirt / Hoodie Size: <strong>${esc(receiver.shirt_size)}</strong></div>` : ''}
        ${receiver.wishlist ? `<div style="margin-top:8px"><strong>Wishlist:</strong> ${esc(receiver.wishlist)}</div>` : ''}
      </div>

      <div class="card">
        <h2>Gift Ideas Based on Their Picks</h2>
        ${suggestIdeas(receiver.interests).map(idea => `<div style="margin-bottom:4px">• ${esc(idea)}</div>`).join('')}
      </div>

      <div class="card">
        <h2>Your Gift Progress (Private)</h2>
        <div class="chips">
          ${GIFT_STATUSES.map(st => `<span class="chip ${state.assignment.gift_status === st ? 'selected' : ''}" data-gift-status="${esc(st)}">${esc(st)}</span>`).join('')}
        </div>
      </div>
    ` : ''}
  `;
}

function bindMatch() {
  document.querySelectorAll('[data-match-group]').forEach(el => {
    el.onclick = async () => {
      const id = el.getAttribute('data-match-group');
      state.selectedGroup = state.groups.find(g => g.id === id);
      const { data } = await supabase.from('assignments').select('*').eq('group_id', id).eq('giver_id', state.user.id).maybeSingle();
      state.assignment = data || null;
      render();
    };
  });
  document.querySelectorAll('[data-gift-status]').forEach(el => {
    el.onclick = async () => {
      const st = el.getAttribute('data-gift-status');
      await supabase.from('assignments').update({ gift_status: st }).eq('group_id', state.selectedGroup.id).eq('giver_id', state.user.id);
      state.assignment.gift_status = st;
      render();
    };
  });
  const anonBtn = document.getElementById('anonChatBtn');
  if (anonBtn && state.assignment) {
    anonBtn.onclick = async () => {
      state.tab = 'chat';
      state.chatChannel = { type: 'anon', groupId: state.selectedGroup.id, toGiftee: true };
      await loadMessages();
      render();
    };
  }
}

function renderChat() {
  const s = t();
  const ch = state.chatChannel;
  const uid = state.user.id;
  const drawn = state.groups.filter(g => g.is_drawn);
  return `
    <div class="chat-header">
      <h1 style="margin-bottom:8px">${s.navChat}</h1>
      <div class="chips">
        ${state.groups.map(g => `<span class="chip ${ch.type === 'group' && ch.groupId === g.id ? 'selected' : ''}" data-chat-group="${esc(g.id)}">${esc(g.name)}</span>`).join('')}
      </div>
      ${drawn.length ? `
        <div class="muted" style="font-size:11px;margin:8px 0 4px">Anonymous Secret Santa</div>
        <div class="chips">
          ${drawn.map(g => {
            const recId = state.assignmentsByGroup[g.id]?.receiver_id;
            const recName = recId ? (state.profilesById[recId]?.first_name || 'Giftee') : 'Giftee';
            return `
              <span class="chip ${ch.type === 'anon' && ch.groupId === g.id && ch.toGiftee ? 'selected' : ''}" data-anon-giftee="${esc(g.id)}">🎁 To: ${esc(recName)} (${esc(g.name)})</span>
              <span class="chip ${ch.type === 'anon' && ch.groupId === g.id && !ch.toGiftee ? 'selected' : ''}" data-anon-santa="${esc(g.id)}">🎅 From: Santa (${esc(g.name)})</span>
            `;
          }).join('')}
        </div>
      ` : ''}
      ${state.error ? `<div class="error-text" style="margin-top:6px">${esc(state.error)}</div>` : ''}
    </div>
    ${ch.type === 'none' ? `
      <div class="main-content" style="display:flex;align-items:center;justify-content:center">
        <div class="card muted" style="text-align:center">${esc(s.noChat)}</div>
      </div>
    ` : `
      <div id="chatMessages" class="chat-messages">
        ${state.messages.map(m => {
          const isMe = m.sender_id === uid;
          const sender = state.profilesById[m.sender_id];
          const name = (m.channel_type === 'anon' && m.is_from_santa && !isMe) ? 'Your Secret Santa' : (isMe ? 'You' : fullName(sender));
          const isSticker = m.body.startsWith('[sticker:') && m.body.endsWith(']');
          const isImgSticker = m.body.startsWith('[imgsticker:') && m.body.endsWith(']');
          const glyph = isSticker ? m.body.slice(9, -1) : '';
          const imgUrl = isImgSticker ? m.body.slice(12, -1) : '';
          return `
            <div class="msg-row ${isMe ? 'me' : ''}">
              ${!isMe ? avatarHtml(name, (m.channel_type === 'anon' && m.is_from_santa) ? '' : sender?.avatar_url, 30) : ''}
              ${isImgSticker ? `
                <div>
                  ${!isMe ? `<div class="msg-sender">${esc(name)}</div>` : ''}
                  <img src="${esc(imgUrl)}" alt="Sticker" style="width:110px;height:110px;object-fit:contain;border-radius:12px" />
                </div>
              ` : isSticker ? `
                <div>
                  ${!isMe ? `<div class="msg-sender">${esc(name)}</div>` : ''}
                  <div style="font-size:44px;line-height:1.1">${esc(glyph)}</div>
                </div>
              ` : `
                <div class="msg-bubble">
                  ${!isMe ? `<div class="msg-sender">${esc(name)}</div>` : ''}
                  <div>${esc(m.body)}</div>
                </div>
              `}
            </div>
          `;
        }).join('')}
      </div>
      ${state.showStickers ? `
        <div style="background:#fff;border-top:1px solid var(--border);padding:10px 12px">
          <div class="chips">${STICKERS.map(st => `<span class="chip" data-sticker="${st}" style="font-size:22px;padding:4px 10px">${st}</span>`).join('')}</div>
        </div>
      ` : ''}
      <div class="chat-input-bar">
        <button id="stickerToggleBtn" class="btn-ghost" style="font-size:20px;padding:6px">😊</button>
        <input id="chatDraft" class="input" placeholder="${esc(s.msgHint)}" />
        <button id="sendMsgBtn" class="send-btn">➤</button>
      </div>
    `}
  `;
}

function bindChat() {
  const box = document.getElementById('chatMessages');
  if (box) box.scrollTop = box.scrollHeight;

  document.querySelectorAll('[data-chat-group]').forEach(el => {
    el.onclick = async () => {
      state.chatChannel = { type: 'group', groupId: el.getAttribute('data-chat-group'), toGiftee: true };
      await loadMessages();
      render();
    };
  });
  document.querySelectorAll('[data-anon-giftee]').forEach(el => {
    el.onclick = async () => {
      state.chatChannel = { type: 'anon', groupId: el.getAttribute('data-anon-giftee'), toGiftee: true };
      await loadMessages();
      render();
    };
  });
  document.querySelectorAll('[data-anon-santa]').forEach(el => {
    el.onclick = async () => {
      state.chatChannel = { type: 'anon', groupId: el.getAttribute('data-anon-santa'), toGiftee: false };
      await loadMessages();
      render();
    };
  });

  if (state.chatChannel.type === 'none') return;

  document.getElementById('stickerToggleBtn').onclick = () => {
    state.showStickers = !state.showStickers;
    render();
  };

  document.querySelectorAll('[data-sticker]').forEach(el => {
    el.onclick = async () => {
      const st = el.getAttribute('data-sticker');
      state.showStickers = false;
      await sendChatBody(`[sticker:${st}]`);
    };
  });

  const send = async () => {
    const input = document.getElementById('chatDraft');
    const body = input.value.trim();
    if (!body) return;
    input.value = '';
    await sendChatBody(body);
  };
  document.getElementById('sendMsgBtn').onclick = send;
  document.getElementById('chatDraft').onkeydown = (e) => { if (e.key === 'Enter') send(); };
}

async function sendChatBody(body) {
  const ch = state.chatChannel;
  if (ch.type === 'anon') {
    const { data } = await supabase.rpc('send_anon_message', { p_group_id: ch.groupId, p_to_giftee: ch.toGiftee, p_body: body });
    if (data && !state.messages.some(m => m.id === data.id)) {
      state.messages.push(data);
      render();
    }
    return;
  }
  await supabase.from('messages').insert({
    channel_type: 'group',
    group_id: ch.groupId,
    sender_id: state.user.id,
    is_from_santa: false,
    body
  });
}

function renderBottomNav() {
  const s = t();
  const items = [
    ['groups', '👥', s.navGroups],
    ['chat', '💬', s.navChat],
    ['match', '🎁', s.navMatch],
    ['profile', '👤', s.navProf]
  ];
  return `
    <nav class="bottom-nav">
      ${items.map(([id, icon, label]) => `
        <button class="nav-item ${state.tab === id && !state.viewingGroupDetail ? 'active' : ''}" data-nav="${id}">
          <span style="font-size:18px">${icon}</span>
          <span>${esc(label)}</span>
        </button>
      `).join('')}
    </nav>
  `;
}

function bindNav() {
  document.querySelectorAll('[data-nav]').forEach(el => {
    el.onclick = () => {
      state.viewingGroupDetail = false;
      state.tab = el.getAttribute('data-nav');
      state.error = '';
      render();
    };
  });
}

init();
