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
- Profiles, statistics, testimonials and skill counts are clearly marked sample/demo data.
- Log In / Join / profile actions show a "coming soon" notice — no fake backend.
- Ready for future Supabase integration (auth, profiles, matching).
