# Astra · Horizon Gold V6 for Android

[Shared UI design contract](../HULK-SHARED-UI-DESIGN-CONTRACT.md) · [All 319 states](states.md) · [Offline layout](Astra-V6-layout.html)

Download the HTML using GitHub's **Download raw file** action, then open it locally in a browser with JavaScript enabled. No server or account is required. Choose TV, phone, tablet or foldable in the prototype. Open the index or append a fragment such as `#search` to the local URL. Compare the app viewport only, excluding the prototype controls and letterboxing.

| Surface | Entry points |
|---|---|
| Live, Movies, Series | HG-014 `#live` · HG-028 `#movies` · HG-033 `#series` |
| Movie and series details | HG-040 `#movie` · HG-044 `#show` · HG-045 `#episodes` |
| Search | HG-074–080 · `#search` · `#results` · `#noRecent` |
| Favorites | HG-081–083 · `#favorites` · `#favFilter` · `#favEmpty` |
| Login and profiles | HG-105 `#login` · HG-111 `#profiles` · HG-192 `#err14` |

## Review decisions

- Distinguish idle search history rows from result cards. Check the separate microphone and individual removal actions. Check counted text tabs and the selected underline in Favorites.
- Check the horizontal boundary between app and provider categories in all three browsers. Keep the owner label «متابعة المشاهدة» and provider rows without icons. Preserve the approved content cards and typography where protected.
- Sample data, artwork and counts illustrate layout. Keep production state, access rules and behavior. Document exceptions against the applicable owner decision. Reference access grants no implementation, capture or publication authority.

## Provenance

The original archive stays in the project sources under the SHA-256 in §21.1. This public layout copy replaces five embedded WebP sheets with plain SVG surfaces at identical intrinsic dimensions. Use the original for artwork, contrast over images and cropping. Never ship this prototype as an application asset.

Run `python3 verify.py` from this directory to verify the public HTML and ordered index. To check the full correspondence offline, supply the original ZIP as the sole argument to the same command. It checks the archive hash and compares every byte outside the five image data URLs. Keep the ZIP outside the public checkout.

[Font and icon notices](NOTICES.txt)
