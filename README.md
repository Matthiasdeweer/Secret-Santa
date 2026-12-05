# Secret Santa — Android (Kotlin + Jetpack Compose)

A clean, **\$0-cost** Secret Santa app for friends with:
- **Full Russian / Cyrillic UTF-8 support** for names and chat
- **Profile picture (PFP)** upload (compressed client-side to save storage)
- **Proposition-based Preference Questionnaire** (tappable chips for drinks, hobbies, cozy items, gift vibe, dislikes/allergies, shirt size, and optional wishlist)
- **Groups & Server-Side Draw** (6-character invite codes, exclusion pairs, secure Postgres RPC draw)
- **General Chat, Group Chat & Anonymous Santa Q&A** (powered by Supabase Realtime)
- **Offline Gift Idea Suggestions** (tag-based matcher — no paid AI APIs)

---

## 1. Set Up Free Backend (Supabase — \$0, No Credit Card)
1. Create a free account and project at [supabase.com](https://supabase.com).
2. Open **SQL Editor → New Query**, paste the contents of `supabase/schema.sql`, and click **Run**.
3. *(Recommended for friends)* Go to **Authentication → Providers → Email** and turn **off** "Confirm email" so friends can register and enter the app immediately.
4. Go to **Project Settings → API** and copy your **Project URL** and **`anon` public key**.

---

## 2. Configure & Build the Android App
1. Install **Android Studio** (latest stable) with Android SDK 35.
2. Copy `local.properties.example` to `local.properties` in the project root and add your Supabase credentials (Android Studio will also add `sdk.dir` automatically):
   ```properties
   SUPABASE_URL=https://YOUR_PROJECT_ID.supabase.co
   SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY
   ```
3. Open the folder in **Android Studio** and let **Gradle Sync** finish.
4. Run on an Emulator or Android phone, or go to **Build → Generate Signed Bundle / APK → APK** to export a `.apk` file you can send directly to your friends (no \$25 Google Play fee needed).

---

## 3. iPhone / Apple Friends (Free PWA via GitHub Pages)
The `web/` folder contains a mobile-first **PWA** connected to the same Supabase database and Realtime chat:
1. Push this repository to GitHub.
2. In your GitHub repo, go to **Settings → Pages → Source** and select **GitHub Actions**.
3. Share the published `https://YOUR_USERNAME.github.io/YOUR_REPO/` link with iPhone friends — in Safari they tap **Share → Add to Home Screen** to install it like a native app at \$0 cost.
