# SkillSwap — Exchange Skills. Unlock Potential.

Premium bilingual (English / বাংলা) homepage for a global skill-exchange platform.
Pure HTML5 + CSS3 + Vanilla JavaScript. No build step, no paid services.

## Structure
```
skillswap/
  index.html
  css/ style.css · responsive.css · animations.css
  js/  main.js · translations.js · interactions.js
  assets/ images/ · icons/
```

## Run locally
Open `index.html` in a browser, or serve the folder:
`python3 -m http.server 8000` then visit http://localhost:8000

## Publish on GitHub Pages
1. Create a repository (e.g. `skillswap`) on GitHub.
2. Upload all files in this folder to the repository root.
3. Repo → Settings → Pages → Source: **Deploy from a branch** → `main` / `(root)` → Save.
4. Your site appears at `https://<username>.github.io/skillswap/` within a minute or two.

## Notes
- Sample profiles, statistics, testimonials and skill counts are clearly marked sample/demo data.
- Real platform features (js/app.js + js/catalog.js): email/password signup & login
  (PBKDF2-hashed passwords), profiles with teach/learn skills, 48-skill searchable
  catalog with examples, real-member explore with match %, swap requests, messaging,
  session scheduling/completion, skill credits (50 welcome, 10 per session), trust
  score from reviews, learning passport, and notifications.
- Storage is the existing Firebase RTDB (secret-hangout) using derived
  `sh-<hash>` topics. PROTOTYPE SECURITY: records sit at predictable paths, so
  anyone who knows an email could read its password hash or overwrite a record.
  Do not reuse important passwords. Before public launch, move to Firebase Auth
  with security rules (or Supabase) — the UI/data model here carries over.
