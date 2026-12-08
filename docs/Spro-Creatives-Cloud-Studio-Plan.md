# Spro Animate — Cloud Animation Studio (v2 Plan)
Product name (2026-12-05, Samir): Spro Animate. Theme: Purple, White, Orange — glossy smooth UI, smooth animations, glossy buttons.
Date: 2026-12-05 | Owner: Samir | Base: sproedit.samirprooofice.shop (existing Remotion editor on Contabo VPS)

## Idea (from Samir's article + screenshots)
A cloud app where anyone can make viral motion videos themselves and edit everything afterwards — like Adobe Animate, but AI-powered, in Bangla + English, in the browser and on Android. No install, no heavy PC. Price target: ~200 BDT.

## What it must do — better than the screenshots
1. **Character:** Ready library (Bangladeshi family — 30+ like screenshots: Rahima, Karim Mia, Amena Begum, Sobhan Ali, Shirin, Rafi, Jamal, Nasima, Jahangir, Maran Saheb…) + Custom Character Creator (name, age, boy/girl, skin, hair, dress colour, body, voice, pose). One character stays same in every scene of a video.
2. **AI Script:** Topic → viral script + story, 5-act structure, scene-by-scene (10 sec each), Bangla/English/Hindi. Uses Samir's locked 2D prompt skill — full character profile repeated in every scene, never shortened.
3. **Format & Length:** 9:16 Reels/Shorts, 16:9 YouTube, 1:1 Post. Length selector: 15s / 30s / 60s / 3 min.
4. **Timeline Editor (like screenshots):** Shot track (wide_push, low_angle, orbit_right, crane_up…), Camera (preset, target, distance, angle), Caption track, Voice track, SFX track (birds, boing, swoosh_up, thud, pop, chime). Per-shot: start/end sec, light/mood (golden/morning), Effects (dust, birds, rain, snow, fireflies, shake, leaves). Every shot editable after render.
5. **Voice:** AI voice per character (ElevenLabs-style voices, Bangla + English), voice script in Samir's locked one-box-per-speaker format.
6. **Thumbnail:** AI thumbnail — Style A/B split-scene, massive title, 3 variants.
7. **Preview & Render:** Live preview in browser (Remotion Player), then cloud render queue on VPS → MP4 download. HTML/CSS/JS animation + Remotion = the render engine. No video is lost — project saved in cloud, reopen and change anything.
8. **Publish Kit:** YouTube + Facebook title, description, hashtags, tags — auto-generated per video.
9. **Cloud:** Login (email + password, like SproEdit now), My Projects, autosave, works on phone browser too.

## Android app
Phase 3: same cloud site as an installable app (Capacitor/TWA wrapper first) — timeline + preview work on phone. Native editor later only if needed. No separate codebase at v1.

## Tech
- Web: React + Remotion Player/Renderer, Timeline UI from screenshots (Bengali labels kept)
- Server: existing Contabo VPS, Remotion render queue, project storage, auth
- AI: Gemini for script/prompts, ElevenLabs for voice, image gen for character/scene (Flow/Nano Banana where Samir already uses it)
- Payment: SamirProPayments, ~200 BDT (one-time — to confirm; or monthly, to confirm)

## Phases
- **Phase 1 — Website MVP:** Dashboard + Projects + Character library/creator + Timeline editor + Preview (no AI render yet, Remotion render of HTML animation)
- **Phase 2 — AI full:** Script gen + Voice gen + Thumbnail + Publish Kit + Render queue + Payment
- **Phase 3 — Android:** Installable app wrapper, phone timeline check, Play listing prep

## Decisions needed from Samir
1. Build order: Website first, or Website + Android together?
2. Price: 200 BDT one-time, or 200 BDT/month?
3. UI language: Bangla first (like screenshots) + English switch?
4. Keep name Spro Creatives + domain sproedit.samirprooofice.shop?

## Roadmap (Samir, 2026-12-06)
- Phase A (now): Web version complete first — Spro Animate web app.
- Phase B (after web): Computer software (Windows/Mac desktop) + Android app.
- GitHub: everything pushed to a repo named SproAnimate. NOTE Dec 6: both GitHub tokens (samirprostudio-dev + saminulislamsamirinfo-dev) returned 403 "Resource not accessible by personal access token" on repo creation — token lacks repo-create scope, so Samir must create the repo via GitHub web UI (or grant scope), then code is pushed there.
