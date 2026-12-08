# Spro Animate — web app source

## Why there is no `web/` source code in this repo

The Spro Animate web app is built and hosted as a **Muse fullstack web
artifact** (`spro-creatives-cloud-studio`, live at v40 as of Dec 8, 2026).
Muse does **not** provide any way to export a fullstack artifact's source
code — the export tool only supports static pages, and this app's behaviour
(cloud-saved projects, OTP login, subscriptions, admin panel, AI features)
lives outside the page. There is no web source on disk anywhere to push:
the artifact is edited through the Muse builder (`artifact.edit`), not
through files.

So this repo honestly contains everything that *can* be versioned in git
today: the complete Android app source, the product plan, promo scripts,
and the logo assets.

## If the web source is ever needed in git

Options, in order of preference:

1. Keep editing the web app through the Muse builder (current workflow)
   and keep this repo for the Android app + docs + assets.
2. If Samir wants the web app in git too, the web app would need to be
   rebuilt as a standalone codebase (e.g. a Vite + Remotion project) from
   the artifact's behaviour — a separate, larger job, not an export.

## Web app facts (Dec 8, 2026)

- Artifact slug: `spro-creatives-cloud-studio` (fullstack, cloud DB)
- Live version: v40 (Format Converter / Auto Reframe, Run 32)
- Login: email + OTP (name, email, phone on signup)
- Plans: Monthly ৳250 / Yearly ৳1,990 / One-time Lifetime ৳200, 24h trial
- Intended domain: `https://sproedit.samirprooofice.shop/` (VPS wiring pending)
- 18 characters, Motion Graphics Studio (6 modes), AI (Claude Prompt Mode
  + API Connect), Voice Generator, Post-Production Pack, Admin panel
