# Asset register and terms

This packet is for the owner's internal design review and implementation planning. The following materials have distinct rights and uses. There is no blanket open-source licence for the brand, app or this design.

| Files | Provenance and permitted scope |
|---|---|
| `assets/brand/hulk_sa_logo.png`, `hulk_sa_tv_launcher_v14.png`, `hulk_sa_mark_reference.xml` and `hulk_sa_tv_mark_fitted.xml` | Unchanged project resources from the official tree. Original internal filenames are retained. See [the blob register](../evidence/authority-register.csv). Owner-controlled NEO 4K identity. No independent trademark or public redistribution grant |
| `assets/brand/neo4k.svg` and the symbol `mark` | Review export of the original fitted vector and transform in gold. No logo redesign. Use the fitted official asset in the app |
| `assets/icons/*.svg` and `design/web/symbols.svg` except the brand mark | 149 Phosphor core glyphs, package @phosphor-icons/core 2.1.1. MIT. Preserve the [copyright and licence](%40phosphor-icons-core.txt). [Icon map](../assets/icons/icon-index.csv) lists the original glyph name and weight. Duotone shading is intentional. The mapping text uses ! for fill, * for bold and the default for duotone |
| `alexandria-arabic-wght-normal.woff2` and corresponding static TTFs | @fontsource-variable/alexandria 5.3.1, [SIL OFL 1.1](%40fontsource-variable-alexandria.txt) |
| `manrope-latin-wght-normal.woff2` and corresponding static TTFs | @fontsource-variable/manrope 5.3.2, [SIL OFL 1.1](%40fontsource-variable-manrope.txt) |
| `aref-ruqaa-arabic-700-normal.woff2` and corresponding static TTF | @fontsource/aref-ruqaa 5.3.1, [SIL OFL 1.1](%40fontsource-aref-ruqaa.txt). Observe reserved names in that file |
| `design/media/*.webp` | Five inherited Horizon Gold illustration sheets for prototype and board demonstration only. The supplied project design materials do not include a separate public media licence. Do not ship or redistribute these fixtures as catalogue imagery. Native screens use authorized content sources and the project fallback art |
| `design/web/core.js` and `account.js` | Inline illustrative avatars, category and station badges and demonstration QR artwork from the approved model. Keep as design examples. Use the current application avatar and QR data owners on Android. Sample identity, media titles, counters, credentials and status text are synthetic |

[Web subsets and static font map](../assets/fonts/font-index.csv) records each source file, weight and OpenType coverage. WOFF2 was decoded to sfnt, variable fonts were instantiated at 400, 500, 600, 700 and 800 and the static display face was preserved at 700. Keep the OFL notices with all redistributed font copies. The font files remain under their respective font licences. Do not sell fonts by themselves. Keep the MIT notice with substantial copies of the icon set.

The prototype can be opened offline. It does not load artwork or fonts from a third-party host. No Android executable, credentials, production playlist, customer data, operating-system font or Chromium binary is bundled.
