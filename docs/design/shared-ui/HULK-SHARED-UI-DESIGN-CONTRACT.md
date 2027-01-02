# HULK SA Android — Shared UI Design Contract

**[Astra Horizon Gold V6 · interactive reference](astra-v6/Astra-V6-layout.html)** · [319 screen states](astra-v6/states.md) · [Use and verification](astra-v6/README.md)

For migrated V6 screens, start with §21 and the latest applicable owner amendments.

Version 5 · NEO 4K neutral surfaces and gold accents, owner direction 2026-11-19.
Movies foundation and the 2026-10-08 Live category adoption remain in force.

This is the single shared UI specification for future section work. It preserves the accepted
Movies result; Series and Live inherit its visual language while keeping their real functions.
Category selectors and Category Management use the later Live reference in section 4;
that scoped supersession does not replace the accepted Movies cards, Details or player.
It consolidates Shared UI Version 2, the approved player reference and the subsequent owner
decisions. Section 19 is the later, scoped V5 neutral-surface supersession; it applies to
confirmed affected ordinary windows/cards/secondary controls and new neutral surfaces.
Its adoption is documentation work, not permission to redesign unrelated sections.

## 1. Authority, baseline and adoption

Current owner instructions control scope. Applicable live repository engineering, execution,
physical and evidence contracts control implementation. This file controls shared appearance
and interaction requirements; it does not grant merge, release, capture or device-data authority.

The preserved Movies implementation is PR [#335](https://github.com/azoozrm/-HULK-SA-Android/pull/335):
- Accepted candidate: `7cc19ff7d4c6eff071b7f07ca1db523ebf969f8e`, including R25–R28.
- Merge: `90f854bcae2f56b7a1cc185438dbc41f43d8ad54`.
- Owner decision on 2026-10-06: «انتهى اخر تعديل كذا خلاص تمام قسم الافلام».
- The coordinator reviewed R28 source/hash, archive/manifest, recorded runtime and final CI.
  The TV Movies Recent route and phone Home route were exercised; TV Home Continue Watching
  remains NOT RUN in the executor evidence. Owner acceptance does not turn that limit into PASS.

These revisions are historical baseline identities, not instructions to reset newer source or
install old APKs. Re-query the live source before work. Movies is closed as an accepted UI section;
the owner's later category-only alignment is an explicit exception, not a whole-section restart.
Its acceptance does not certify every device/window or production release.

The category reference is the merged Live work in PR
[#337](https://github.com/azoozrm/-HULK-SA-Android/pull/337):

- Reviewed source: `dfe18e8985b30fc10a710951814c6689d583097c` (R9).
- Merge: `19f857534323e6a6688daa27f33d2a15d684883c`.
- Owner direction on 2026-10-08: adopt Live Category Management for ordering/hiding and
  the Live category-strip appearance when returning to Movies, then Series.
- The reference is `LiveCategoryBar`, `rememberLiveCategoryStripMetrics`, `LiveCategoryChip`
  and the reorder-enabled, `liveStyle = true` `CategoryManagerDialog` / `LiveCategoryManagerRow`
  in `MainShellScreen.kt`, with the committed state in `LiveCategoryVisibilityStore.kt`.
- Technical source/artifact/CI review and bounded Mi Box 4 (`MIBOX4`) evidence do not
  establish universal window coverage or complete migration of every Live player surface.

These are immutable reference identities. Resolve the active caller at the task's verified
live revision; do not reset source or install a historical reference APK.

Use this file as the canonical contract after repository adoption. The former VPS reference at
`/srv/hulk-android/references/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md` is a historical copy
unless synchronized to this version. `../player/APPROVED-PLAYER-REFERENCE.md` indexes the original
boards and points here; it is not a competing specification.

## 2. Shared foundations

Use `LocalHulkColors` and `HulkTheme.kt`. Preserve IBM Plex Sans Arabic regular, medium, semibold
and bold, existing typography roles, original HS assets, RTL policy, shapes and measured spacing.
Colors and dimensions come from accepted source, not photographed displays or generated boards.
For owner-adopted V5 neutral roles only, section 19.2 specifies the new exact source targets.

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

| Token | Exact value | Role |
| --- | --- | --- |
| gold | #E6C352 | Warm accent, semantic icons, primary fill, committed category, specified progress |
| goldBright | #FFF0A8 | Accepted pale focus/highlight and scoped player/Resume accents |
| goldDeep | #9A7A23 | Existing deeper accent where used |
| background | #030402 | Main background |
| surface | #111108 | Legacy base dark surface; use section 19 roles in migrated/new neutral surfaces |
| surfaceRaised | #1B1A0E | Legacy raised surface; use section 19 roles in migrated/new neutral controls |
| text | #FFF9EB | Ivory wording, titles, metadata values and Details tab labels |
| textMuted | #B8B3A4 | Secondary explanation and values where specified |
| line | ARGB 0x47E6C352 | Existing translucent warm-gold line for protected legacy/semantic callers; V5 uses neutral stroke for ordinary borders |
| danger | #FF746C | Existing semantic danger role; not the old pink Movies error banner |
| onPrimary | #100E04 | Dark foreground on theme primary gold |

Preserve accepted component surfaces/alpha rather than flattening every surface to one hex.
Source examples: Movie card #10110C, footer #12130E, notice #11120D, idle download #151711,
focused download #2A281B, player decision surface ARGB 0xF2141510, More ARGB 0xF20A0B08.
These are scoped roles, not authorization to recolor all callers. For section 19 migrated
ordinary neutral windows and controls, V5 paint supersedes the conflicting legacy role only.

### State matrix

| Component/state | Required treatment |
| --- | --- |
| Unselected category | Dark surface, ivory wording, warm-gold star/clock |
| Committed category | Gold fill, dark wording/simple icon; persists after focus leaves |
| Catalog/Details metadata | Gold semantic icon/field label, ivory real value |
| Details tabs | All labels ivory; selected short ivory underline |
| Primary action | Gold fill, accepted dark caption/icon |
| Secondary action | V5 neutral control surface in migrated/new ordinary windows (section 19); otherwise accepted dark surface, ivory caption, scoped gold semantic icon |
| Compact Movies transport | Normal ivory; selected favorite gold; focused pale accent; primary Play/Pause gold circle with dark glyph |
| VOD More/option focus | Gold 14% backing and 1.5dp gold edge; ivory label, goldBright glyph |
| Selected unfocused VOD option | Gold 16% backing and persistent gold check; reserved check slot |
| Disabled compact transport | textMuted at accepted 45% alpha; ineligible input |
| Resume decision | Accepted dark card, pale-gold history/title/progress accents, real title and muted saved-time wording |
| Movie blocking error | Same bounded dark-card family; warm-gold status glyph, ivory title/body, muted context |
| Category manager hidden row | Dark surface, muted label/VisibilityOff; remains manageable and reorderable |
| Category manager moving row | V5 neutral body with gold drag indication (section 19); draft movement is separate from focus and visibility |

Normal, focus, selection, favorite, disabled and loading are separate states. Focus never commits
an option or changes playback. Preserve `goldFocusEdge` inside existing bounds: 2dp goldBright
edge with the adjacent dark separator. No focus scale, size jump or position change.

Version 2's solid-gold/dark-text player menu focus is superseded for the shared target by the
accepted Movies VOD row treatment above. Current Live/legacy Series differences are migration
work for later authorized tasks; this contract does not claim they are already aligned.

## 3. Text and icon registry

App-authored Arabic follows the existing owner rule: `أ/إ/آ → ا` only; preserve `ئ/ؤ/ء`.
Keep `ملائم`, `استئناف`, `ملء الشاشة` and `مؤقت` correct. No added diacritics or terminal
full stops; when used, Arabic comma spacing is ` ، `. Server text remains unchanged.
Numeric media time, percentages and speeds keep stable LTR order inside the Arabic UI.

Action captions must remain complete. Do not shrink type or ellipsize buttons to force fit.
Card titles may use the accepted two-line slot/ellipsis. Long content remains reachable.

| Meaning/context | Accepted icon source |
| --- | --- |
| Catalog Favorites / Recent | Existing star / Schedule clock, warm gold |
| Details/player favorite | Favorite / FavoriteBorder heart from observed favorite state |
| Resume history | Rounded.History |
| Movies rewind / forward 10 seconds | MovieRewind10Icon / MovieForward10Icon in MovieTransportIcons.kt |
| Play / Pause / More | Rounded.PlayArrow / Pause / MoreHoriz |
| Go to time / speed / picture menu | Rounded.Schedule / Speed / current-mode vodPictureSizeGlyph |
| Restart / lock | Rounded.Replay / Lock |
| Picture options Fit / Zoom / Fill | FitScreen / ZoomIn / CropFree via vodPictureSizeGlyph |
| Time increment / decrement | KeyboardArrowUp / KeyboardArrowDown |
| Open child / selected option | ChevronLeft / Check |
| Confirmed network failure / other failure | WifiOff / ErrorOutline via moviesErrorIcon |
| Retry | Existing Refresh action glyph |

Use existing vector/assets and mappings. Do not substitute a visually different icon by name,
draw the number 10 twice, mirror numerals/media direction, or generate a replacement logo.
Download glyphs follow `movieDownloadControlIcon` and the actual status, not a fixed generic icon.

### Physical RTL placement

| Context | Physical RIGHT | Physical LEFT |
| --- | --- | --- |
| Catalog/Details/Resume/error simple action | Caption | Its single simple icon beside wording |
| Server category | Original framed HS badge | Caption following badge |
| Player child/value/option row | Semantic glyph immediately beside Arabic label | Value, left-facing opening chevron and/or reserved check |
| Player direct action | Arabic caption | Single action glyph |
| Numeric option | Value | Reserved selected-check column |
| Player main tool | Icon ABOVE caption | Same compact slot, not a menu-row layout |

Back navigation chevrons face physically right; child-opening chevrons at the left edge face left.
Do not duplicate glyphs in both columns. The accepted Favorites/Recent simple-icon gap is 6dp;
do not add hidden icon-box spacing or apply it to every unrelated component. Live fixed category
buttons retain that 6dp internal gap; server chips and spacing between chips use their own
accepted expressions in section 4.1.

## 4. Catalog, categories and cards

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

Keep the accepted toolbar hierarchy: real section title/count, Search, Refresh and Category
Management, with its existing type, shapes and content gutters. Category appearance and
management follow the later Live reference below. Category width follows real wording.
Physical RTL order is All, Favorites, Recent, then actual ordered server categories.
Movies labels include `الافلام`, `الكل`, `المفضلة`, `اخر مشاهدة` and `ادارة الفئات`.

Preserve category selection separately from focus, account/profile-scoped state, stable server
identity, search, restoration and management-trigger return. Selectors are selection-only;
long-press reorder belongs exclusively to Category Management. Notices stay within the content
gutter and do not cover the navigation rail.

### 4.1 Category strip and selector appearance — Live reference

> **Scoped V6 supersession pointer:** migrated V6 catalogs use vertical full-name category lists/drawers and V6 management chrome per section 21; selection-only semantics and manager-only mutation remain.

Use the accepted Live strip on phone and TV: `LiveCategoryBar`, its fixed-category `FocusButton`
call sites and its actual `rememberLiveCategoryStripMetrics` / `LiveCategoryChip` expressions.
Match each component's compact height, padding, corner radius and text/icon roles; real server
chips use the framed original HS badge. All, Favorites, Recent and server chips keep compatible
outer heights for the same window; focus/selection never enlarges or shifts a chip. Replace the
competing Movies-only category skin. Other Movies components retain their accepted appearance.

| Accepted Live spacing | Source expression |
| --- | --- |
| Fixed button label to its simple icon | `FocusButton`: 6dp |
| Server chip label to its framed HS badge | `LiveCategoryChip`: 7dp |
| Between category chips | `LiveCategoryBar`: 7dp |

These are separate roles, not one global gap. Preserve the respective source expressions and
adaptive outer-height calculation; do not substitute photo measurements or resize other controls.

| Category state | Appearance/input |
| --- | --- |
| Unselected | Accepted Live dark surface, ivory label; semantic star/clock and HS badge in their accepted gold roles |
| Selected | Persistent gold fill and dark label/simple icon; HS badge keeps its legible dark inset |
| Focused | Accepted pale edge inside existing bounds; no scale and no implicit selection |
| Hidden server category | Absent from selectors; still present in Category Management |

Keep complete server wording and distinguishing suffixes. Use content-dependent chip widths and
the existing scrolling/adaptive viewport; do not force equal widths, shrink text or add ellipsis
to fit an invented fixed width. Preserve physical RTL anatomy: simple caption RIGHT with its single
glyph LEFT, server HS badge RIGHT with its caption following LEFT. Keep each section's real fixed
shortcuts and their route semantics; reuse appearance, not Live category IDs or channel callbacks.

The Live main strip and channel browser read the same committed order/hidden set. A vertical
browser retains its functional list geometry while sharing category anatomy/state; this does not
turn it into a horizontal strip. No selector or browser may enter reorder mode, mutate order or
show reorder instructions after a long press. Channel/media-item long-press favorites remain
separate existing behavior.

### 4.2 Category Management — sole ordering and hide/show surface

> **Scoped V6 supersession pointer:** migrated V6 catalogs use vertical full-name category lists/drawers and V6 management chrome per section 21; selection-only semantics and manager-only mutation remain.

Use the accepted Live manager composition: centered bounded dark dialog, fixed title/scope line,
one scrolling category list and the fixed centered `تم` footer. Adapt within actual safe window
constraints; keep header/footer and all controls reachable at relevant font scales and sizes.

**Superseded for the Home, Live, Movies and Series managers by section 20** (owner decision
2026-11-25): those four windows keep a fixed header and a fixed contextual hint bar, remove the
long instruction paragraphs and the bottom `تم` button, and close/save from any list position.
Scope wording describes the actual affected section/consumers; do not copy channel-specific text
into Movies or Series.

Each real server category has one row: full name at physical RIGHT, visibility glyph and drag handle
at physical LEFT. Preserve the Live row anatomy and in-bounds focus edge; its ordinary modal,
row and move-state paint follows the V5 supersession in section 19.
Hidden rows use muted wording and VisibilityOff; visible rows use Visibility. Keep `مخفية` /
`ظاهرة` state semantics and meaningful hide/show activation. Do not add separate focus stops for
the eye and handle or competing pointer/click handlers. Names may wrap in the manager; do not
silently truncate them. All/Favorites/Recent and other synthetic fixed shortcuts stay outside
server-category ordering/hiding.

| Input/state | Required behavior |
| --- | --- |
| TV short OK / phone ordinary tap | Toggle hide/show once through the section's existing state owner |
| TV long OK | Enter a draft move for that stable category; its held/release sequence does not also hide/show or save |
| TV moving UP/DOWN | Move the draft within the list bounds and keep that same category revealed/focused |
| TV subsequent OK | Commit the order once and leave move mode; no extra visibility toggle |
| TV BACK while moving | Cancel the draft, keep the manager open and consume that whole BACK sequence; a later ordinary BACK closes |
| Phone long press then continuous drag | Move the draft under the finger; bounded edge scrolling follows current laid-out row geometry |
| Phone valid unconsumed drop | Commit once; consume completion so a tap/hide action cannot follow |
| Pointer cancellation/consumed release, disposal or obsolete scope/catalog | Discard the draft; no order save from that cancelled move |

An ordinary swipe before long-press belongs to list scrolling. Focus never toggles visibility.
Hide/show commits independently of order drafting: cancelling a later reorder does not undo an
earlier intentional visibility toggle. Closing (X or BACK) must not implicitly save an unfinished
move.
Modal input remains exclusive and ordinary closure restores the management trigger/context.

### 4.3 State ownership, adoption and regression boundary

Keep one committed order/hidden-state owner per section and account/profile scope; every selector
in that section consumes it. Movies, Series and Live retain independent category namespaces,
catalog IDs, favorites/history and business callbacks. Sharing a visual component is not sharing
their persisted data or copying Live preferences into another section.

Persist stable real category IDs, not positions or names. Hidden categories remain in management
and keep their order; show restores their committed position. Unknown/unavailable IDs cannot
produce phantom rows, duplicates or resets; genuinely new categories append in catalog order.
If a selected category becomes hidden/unavailable, use the existing deterministic selection/focus
fallback. Hiding a category does not delete media, favorites or history.

Bind manager writes to the scope it opened for; stale callbacks may not write into a different
account/profile. Preserve existing customization and verified legacy adoption/migration rules.
Resolve each destination's live persistence owners before a bounded implementation; do not reset
data, introduce a second mutable order or perform a cross-section migration to match appearance.

This contract update changes documentation only. At the reference revision Movies still has its
earlier strip reorder and visibility-only manager; Series also needs a separately authorized
alignment. The owner-directed next work is Movies categories, then Series Category Management,
without reopening their unrelated accepted layout or player work.

Applicable later regression evidence covers normal hide/show, hidden-row reorder, commit versus
cancel, consumed-release cancellation, scrolling versus dragging, close/reopen persistence,
selected-category fallback, focus/trigger restoration, refresh/new categories and account/profile
isolation. Verify main-selector/browser agreement where both exist, and no reorder mutation from
any selector. Technical checks and owner visual acceptance retain their distinct evidence scopes.

Movies catalog and Recent use accepted compact square artwork plus fixed footer slots. Neighboring
cards reserve the same two title lines and metadata area even when data is missing or arrives later.
Keep actual artwork/crop, gold metadata glyphs and ivory values. Missing data never becomes a fake
rating, duration or progress. Recent shows actual saved time/total/progress without a seek thumb;
the gold played segment starts at the physical LEFT and grows rightward, matching the player
timeline under RTL and LTR.

Series catalog inherits this card family. Season/episode cards and Live channel geometry may differ
when their content requires it, but typography, palette roles, corners, gutters and focus treatment
remain shared. Record that functional variant in its task; do not independently redesign it.

Card, footer and focus edge must fit the measured usable viewport including notice/header and
left/bottom TV safe insets. Preserve accepted column/adaptive artwork policies, not a photographed
column count. Short windows may use the existing bounded artwork reduction or scroll.

## 5. TV navigation and adaptive behavior

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

Preserve the accepted R10 Movies single scroll owner and scoped BringIntoView policy.
Fully visible LEFT/RIGHT moves in any row cause no vertical movement or card resizing.
UP/DOWN reveals only the required amount; rapid repeats/reversal cancel obsolete targets.
Entry/return restoration is separate from ordinary navigation. Acquire focus only after the
real target is attached; no arbitrary sleeps, competing relocation or second settling owner.

The identity is common across phone portrait/landscape, tablet, foldable and TV 720p/1080p/4K.
Adapt to actual width/height, density, font scale, safe insets and resizing. Do not force identical
fixed dimensions across devices. Full captions, readable text and reachable controls take priority.
Review relevant source constraints; runtime claims cover only the surfaces actually exercised.

## 6. Details, tabs and downloads

Retain accepted compact hero, original artwork/title, truthful metadata and centered actions.
Fitting wide order is Watch/Resume at physical RIGHT, Favorite middle, Download LEFT.
All have equal compact outer height and vertically centered contents. The accepted
`movieActionHeightDp` floor is 46dp normally, 42dp for compact-height non-TV; it is not a cap on
larger text. Narrow layout measures full captions: Watch first/full width, secondary pair when
it fits, otherwise stacked. Do not reintroduce oversized controls or blank telemetry space.

Inline Resume retains actual saved position/progress, ivory wording and gold clock; the gold
played segment starts at the physical LEFT and grows rightward under RTL and LTR.
Movies tabs remain `القصة` / `معلومات الفلم` / `افلام مشابهة`, all ivory with an ivory
selected underline. Information labels are gold, real values ivory. Selecting a tab reveals its
usable section and preserves the page's scrolling owner. Series retains its own real tabs,
season selection and episodes; do not globally rename Movie copy.

One permanent download control changes with observed state:

| State | Caption |
| --- | --- |
| No job | تحميل الفلم |
| QUEUED | في انتظار التحميل |
| CHECKING | جاري تجهيز التحميل |
| DOWNLOADING | جاري التحميل |
| PAUSED | استئناف التحميل |
| WAITING_SCHEDULE | في انتظار الموعد |
| WAITING_NETWORK | في انتظار الشبكة |
| WAITING_STORAGE | في انتظار المساحة |
| FAILED | اعادة التحميل |
| COMPLETED | تم التحميل |

The active source is `movieDownloadStatusCaption` / `movieDownloadControlCaption`, not the older
`movieDownloadActionLabel` helper. Idle has no reserved telemetry line/track. Active known-total
percentage is compact inline; the thin track does not grow the button. Unknown totals do not
produce fake 0%, total or ETA. Speed/bytes/ETA belong in the centered management dialog.
Opening management never mutates a job. Existing valid Pause/Resume/Retry/Cancel callbacks run
once and restore the download trigger. Preserve scheduler, storage and persistence ownership.

## 7. Resume and errors

Resume is one centered bounded dark dialog containing History, `اكمل المشاهدة`, real title,
`توقفت عند` plus saved time and truthful progress when duration is known. The gold progress fill
starts at the physical LEFT and grows rightward under RTL and LTR. Measure complete captions:
fitting three-action row, otherwise Resume above a secondary pair/stack as accepted. Initial
focus is Resume; the directional graph is closed on all actions.

While a Resume decision is pending, header, timeline, transport and background input are hidden
or ineligible. BACK exits on the FIRST press through one existing owner; it must not merely clear
focus. OK executes only the focused action once. Held/repeated BACK must not navigate twice.
Cancel exits without a player-chrome flash and restores the originating card/context.

R27 preservation is mandatory: preparation, readiness, periodic save, lifecycle/disposal and
late callbacks must not overwrite or remove saved position/duration while the choice is pending
or after cancellation. Only explicit Resume/From Beginning permits the corresponding persistence.
Check immediate cancellation and cancellation after readiness/several save ticks.

Errors use one dark bounded gold/ivory family, correct status glyph and reachable Retry/Back.
Catalog/Details notices are centered within their intended slot. Cached cards stay usable with
category, item and scroll identity preserved; without cache show one in-content empty/error state.
No old pink banner, duplicate toast/card, or simultaneous Resume/error.

| Remote playback state | Accepted copy |
| --- | --- |
| Internet lost during started playback | انقطع اتصال الانترنت / سيعود التشغيل تلقائيا عند عودة الاتصال / مكان توقفك محفوظ |
| Offline entry with pending Resume | لا يوجد اتصال بالانترنت / اتصل بالانترنت لاكمال المشاهدة / توقفت عند + saved time |

Use actual connectivity/failure classification. Do not call a server/media failure “offline”.
Retry uses the correct catalog/details/player owner. Offline retry stays stable; reconnection
returns an undecided Resume to the decision without autoplay. Preserve paused intent, request
cancellation, stale-result protection and valid local/downloaded-media exemption.

## 8. Player, timeline, More and time picker

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

The accepted Movies player is the implementation baseline for future shared players:
dominant video, restrained gradients, original top-bar assets/context, thin timeline and compact
icon-above-caption tools. No tall outlined dock or oversized play control.

Physical LEFT-to-RIGHT VOD slots are always:
`المزيد → رجوع 10 ث → تشغيل / ايقاف مؤقت → تقديم 10 ث → المفضلة`.
Retain that order and stable slots on touch and TV. Focus/selection/caption changes, timeline
movement and hide/show must not reflow the tools. Preserve measured fit/spacing and navigation
inset/TV safe-area ownership from `VodCompactControlStrip` and its policy helpers.

Timeline is physical LTR: start/past LEFT, end/future RIGHT. Left rewinds, right advances;
signed seek and media-key ownership remain unchanged and clamped to actual duration.
During a drag/remote target, show the accepted circle/thumb and real track state.

**R25 supersedes preview boards and all earlier preview instructions: no seek image preview,
floating timestamp bubble, preview pointer/card or Movies decoder/warm-up session on phone/TV.**
Keep normal elapsed/remaining labels. Internal seek intent is not a second saved playback position.
Legacy preview code remaining for other callers is not authority to reactivate Movies previews;
Series alignment is a later bounded task.

| VOD More row | Required arrangement |
| --- | --- |
| الانتقال الى وقت | Clock + label right, opening ChevronLeft at far left |
| السرعة | Speed glyph + label right, real value and chevron left |
| حجم الصورة | Picture glyph + label right, real value and chevron left |
| من البداية | Label right, one restart glyph left |
| قفل التحكم | Label right, one lock glyph left |

Speed options retain actual supported 0.75x, 1x, 1.25x, 1.5x and 2x; selection/check differs from focus.
Fit/Zoom/Fill use distinct glyphs and existing mode mappings. More is bounded above its trigger
inside the safe window; constrain/scroll its body when needed. Panels own navigation exclusively.
Child BACK returns to its originating More row; closing More restores its trigger through existing
touch/TV policy. Background seek/play/channel actions cannot run behind a panel.

**R26 time entry:** physical-LTR HH:MM:SS with non-editable values and up/down arrows for every
unit. Remote UP/DOWN changes the focused unit; phone taps the arrows. No TextField/editable
semantics, soft keyboard, cursor or IME entry. Use actual duration bounds, valid unit stepping,
disabled unknown-duration path and complete `انتقال` / `رجوع` actions. Cancel does not seek;
confirm commits once. BACK restores the Go-to-time More row.

## 9. Section-specific variants

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

> **V6 Matches exclusion:** Matches entry points and routes are omitted from V6 presentation; underlying code, data, football infrastructure and ordinary provider/live channel categories are preserved with no deletion authority.

| Section | Shared appearance | Functions that remain specific |
| --- | --- | --- |
| Movies | Accepted catalog, Details, player, Resume, error and download baseline | Film identity, film progress/favorite/end behavior |
| Series | Same palette/type/icons/state language, catalog family and five VOD slots | Actual seasons/episodes, episode progress, authoritative neighbors and existing countdown/cancel/autoplay |
| Live | Category-strip/manager reference in section 4; same shared visual identity and error/focus language | Actual channel next/previous/last/list and mute/reload/source/live recovery |

Series previous/next may be direct More actions only when authoritative neighbors/callbacks
exist. Do not restore Version 2's seven-tool Series strip. Preserve stable season/episode identity,
selected season, resume per episode, series favorite identity and once-only transitions.
No episode changes behind Resume/error/panels/lock/end decisions or duplicate UI countdown.

Live retains its existing channel-control order and callbacks outside the exact adopted scope.
Show Source only when real alternatives exist. Non-seekable Live does not gain VOD duration,
Resume, Go to time or a fabricated timeline. Current legacy Live appearance is not proof of
completed migration of every Live player surface. PR #337 supplies the bounded Live reference;
the latest owner-directed category alignment order is Movies then Series. Further player/section
work follows its own current task scope, not an automatic sequence imposed by this document.

## 10. Component reuse and change control

Reuse accepted theme/components rather than copying colors, vectors and focus styles into each
section. Resolve the active router/caller, not a dead fallback/helper. A necessary shared extension
must preserve unrelated callers' defaults; no broad refactor is authorized by this document.
New ordinary neutral surface colors and migrated owners follow section 19; this does not
replace existing accepted source-role exceptions or authorize a global palette substitution.

An implementation packet identifies component, accepted source reference, target section,
relevant states and protected neighbors. A functional variant changes only what that function
requires. Changing an accepted shared role requires an explicit owner decision and updates this
contract/acceptance record; do not silently revise Movies to accommodate Series.

Protected regression conditions include complete captions, fixed card/footer geometry, smooth
R10 navigation, category selection, one compact download control, centered dialogs, exclusive
foreground/input, first-press Back, saved history on cancelled Resume, stable mobile tools,
no preview/bubble and keyboard-free time entry. Categories additionally preserve manager-only
reorder, cancellation without order save, hide/show independence, stable scoped IDs, selector
agreement and management-trigger restoration.

## 11. Evidence and source map

Evidence follows `../../android-engineering-lab/DEEPSEEK-EVIDENCE-CONTRACT.md`. Each later task
records normal/focused/selected/disabled and loading/empty/error/content states as applicable,
with before/reference/after source expressions and actual candidate/APK/device evidence.
Build/source checks are not visual acceptance. Capture remains OFF unless currently authorized;
owner review is separate and tied to exact installed candidate/scope.

Primary source owners, relative to repository:
- `app/src/main/java/sa/hulksa/player/ui/theme/HulkTheme.kt`
- `app/src/main/java/sa/hulksa/player/ui/components/GoldFocusEdge.kt`
- `app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt`
- `app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt` and `TvCatalogGrid.kt`
- `MoviesApprovedUi.kt`, `DetailsProScreens.kt` and `DetailsProTvPolishScreens.kt` in that screens directory
- `LiveCategoryVisibilityStore.kt`, `MovieCategoryVisibilityStore.kt` and `LiveChannelBrowser.kt`
  for category state/consumers; section 4's named `MainShellScreen.kt` components own the reference
- `PlayerScreen.kt`, `VodPlayerControlsPolicy.kt` and `MovieTransportIcons.kt`
- `PlayerProEpisodeNavigation.kt` and `LivePlayerControlsPolicy.kt` for specific owners

Read the active source and live contracts. Old mockups and handoff snapshots illustrate history;
they do not override the accepted Movies implementation and later owner decisions recorded here.

## 12. Home section adoption record

The owner accepted the Home model `home-design-20261009-r01`
(`HULK-Home-Design-20261009.zip`, SHA-256
`2a91f9c8a164d3761e52e0b58bb9b221f5f5ea4d65ea30da5ba61a6a96eb9a7d`) and directed its Android
implementation (`home-ui-alignment-20261010`). The adopted Home presentation reuses this
contract's foundations and adds no competing owners:

- Hero keeps the original backdrop/gradient, the real content title, plot, genre and available
  technical metadata, the physical right-aligned Arabic composition, the gold primary action on
  the existing `onOpen` route at physical right and the honest favorite state to its left. Focus
  keeps stable geometry (`scaleOnFocus = false`) with the shared edge; no focus scale, clipping or
  neighbor movement.
- Home VOD rows use `MoviesCatalogBoxedCard` / `SeriesCatalogBoxedCard` with their real footers;
  Continue Watching uses the shared `BoxedHistoryCard` with the real HistoryEntry identity, saved
  time, played fraction and existing long-press removal; live channels use a contained 16:9 logo
  card with the real channel name and `بث مباشر`, and never a VOD duration/rating/resume footer.
- One Home message zone directly below the hero presents the eligible renewal
  (`GrowthPolicy.evaluateRenewalBanner`), the eligible Operations announcement and the current
  OPTIONAL update decision. The existing automatic overlays and status banner stay unchanged
  outside Home and before Home is ready; they are suppressed only while the active Home zone owns
  the same message id/version, and an explicit card action opens that message's existing complete
  detail. No second policy evaluator, queue, downloader or persistence owner is created.

Implementation status: local Android candidate under owner visual review — **PENDING**. Model
content, titles, ratings, badges, expiry and download values in the reference boards remain
illustrative and were not copied into production data.

### 12.1 Owner correction — Home hero details formatting (2026-10-10)

The owner reviewed the R02 Android Home and corrected only the hero presentation; the rest of
section 12 remains valid. The R02 eyebrow/facts/action presentation is superseded as follows:

- The `مختار لك` eyebrow is removed from the Home hero on TV and phone (no replacement label and
  no reserved empty line).
- Home hero facts delegate to the accepted Details renderers
  (`MovieDetailsHeroMetadataRow` / `SeriesDetailsHeroMetadataRow` and their shared
  `DetailsHeroMetadataRow` entry formatting): MOVIE `year | genre | duration (clock) | quality |
  rating (star)` and SERIES `genre | quality | season count | episode count | rating (star)`,
  physical right-to-left, with the Details `|` separator, typography and quality chip. A scoped
  `wrap = true` option lets Home flow complete field groups on narrow windows; the default
  `wrap = false` keeps every existing Details caller's centered single-line appearance unchanged.
  `detailsTvDuration` / `detailsTvRating` become `internal` for reuse; their output is unchanged.
- Both Home hero actions use the accepted compact Details atoms: `compact = true`,
  `scaleOnFocus = false`, 13sp bold caption, 17dp icon, 6dp gap, 12dp/9dp padding, shared 12dp
  shape, outlined gold-heart favorite, measured captions with the existing
  `movieActionHeightDp` floor (46dp TV/normal, 42dp compact-height non-TV) and the existing
  measured narrow-layout stacked fallback. Primary remains physical right with PlayArrow at its
  physical left; `قائمتي` / `في قائمتي` labels and callbacks are preserved.

R03 Android review remains **PENDING**. This is a bounded Home hero correction; no accepted
Details/player/section history is changed.

### 12.2 Owner Model 1 hero + notification/message alignment (2026-10-10)

Owner decision 2026-10-10 20:25 Asia/Riyadh («لا خلنا على 1 ممتاز...») selected the full-bleed
Model 1 hero and authorized aligning the Notification Center and every Home-visible error,
update, announcement and renewal surface to the shared dark/gold family. Recorded scope:

- Hero Model 1: full-bleed backdrop, visual weight at physical LEFT, right-side dark
  gradient/copy; the copy block rebalances to the physical-right half of the wide composition
  (`Alignment.CenterStart`, 0.5 width) while phone/short windows keep the lower right-aligned
  copy. Existing artwork/fallback/rotation and the R03 Details facts, `|` separators, quality
  chip, icon-left placement, measured compact actions and stable focus size are retained.
- Notification Center: the shared `NotificationActionButton` uses the accepted compact atoms
  (13sp bold, 12dp/9dp padding, 12dp shape, in-bounds pale focus edge, `movieActionHeightDp`
  floor) with the gold primary / dark outlined secondary roles; TV rows keep poster right,
  text middle, compact action column left and the existing `NotificationTvFocusGraph`; the
  empty state gains the small gold bell + ivory wording; a real notification-opening failure
  renders as a scoped in-app notice instead of an unstyled Toast. Data, order, profile
  isolation, callbacks, bring-into-view and acknowledgement semantics are unchanged.
- Home messages: cards render the semantic gold icon physically LEFT of the compact wording on
  the shared dark notice surface; announcement severity stays in the theme gold family (no
  orange skins). GrowthQrDialog keeps its dark/gold surface, QR white quiet zone and compact
  Back floor. Operations REQUIRED/Maintenance/Optional/announcement surfaces reuse the same
  compact action atoms and honest update progress (unknown stays indeterminate), with the
  shared danger role for failure text. All policy, gating, IDs/version suppression,
  downloader/installer and renewal/acknowledgement ownership are preserved.
- Home no-content/error: the generic pink `ErrorNotice` call is replaced by the accepted
  `MoviesErrorNotice` / `MoviesOfflineEmptyState` family with real connectivity classification
  and existing Home refresh.

R04 Android acceptance remains **PENDING**; this record is a bounded Home/notification/message
adoption, not a whole-app redesign.

### 12.3 R05 owner hero correction — Model 1 composition rebuilt (2026-10-10)

The owner rejected the R04 hero («الهيرو ماصار نفس الي صممناه ياخي») while keeping the Model 1
direction. Section 12.2's hero-composition wording is superseded by this bounded correction;
12.2's notification/message/error alignment remains recorded and R04-review PENDING.

- Wide hero: rebuilt as one seamless cinematic band with the copy stack anchored in the lower
  band of the hero (CTA end ~40dp above the hero bottom) growing upward on the physical right at
  ~46% width; the fixed 410dp TV height is replaced by a viewport-derived height
  (`screenHeightDp * 2/3` coerced to 350–420dp). The old three-entry horizontal brush is replaced
  by an explicit physical left-to-right mask (0.08 at 0.00–0.30, 0.20 at 0.40, 0.65 at 0.48,
  0.94 at 0.54, 1.00 from 0.68) plus the separate bottom fade; phone keeps a vertical mask and
  its previous heights.
- Artwork: the hero now uses ordered real candidates (owned metadata backdrop first, then the
  item backdrop/poster fields) classified by decoded dimensions — only aspect >= 1.3 selects the
  wide hero immediately; portrait/near-square sources are retained while later candidates are
  tried and, when no landscape is found, render as the same physical-left Crop background rather
  than a contained poster (12.5); an exhausted list keeps the original brand mark. Nothing is
  painted wide before the dimensions are known.
- Real plot/genre/backdrop reuse the existing bounded card-metadata payloads
  (`get_vod_info`/`get_series_info`) through the owner-keyed store: the active hero may trigger
  one marked presentation backfill with the existing cooldown/in-flight/owner protection, and the
  hero hoists that single load for both artwork and the accepted R03 Detail facts/actions. Row
  cards, completeness rules, policy/gating, navigation and all R04 notification/message/error
  surfaces are unchanged.

R05 Android visual acceptance remains **OWNER REVIEW PENDING**; this record does not label the
technical layout a Model 1 visual PASS.

### 12.4 R06 technical corrections — RTL artwork, retained fallback, fetch settling, uniform phone window (2026-10-10)

The coordinator's independent R05 review found three source defects, and the owner supplied a
phone-artwork sizing instruction. Section 12.3's artwork alignment/settling/phone-fallback
wording is superseded by this bounded correction; the R05 TV Model 1 composition, real metadata
parsing, R03 atoms and all R04 surfaces are preserved. R05/R06 Android acceptance remains
**OWNER REVIEW PENDING**; nothing here is a Model 1 visual PASS.

- Physical-left artwork alignment: hero artwork now uses
  `heroArtworkPhysicalLeftAlignment = AbsoluteAlignment.CenterLeft` for the brand fallback, the
  TV portrait/near-square Fit container and the wide Crop bias. Absolute alignment is
  direction-independent, so the app's RTL layout can no longer mirror the artwork into the dark
  copy region. RTL copy, physical-LTR mask and icon placement are unchanged.
- Retained fallback: the hero artwork classifier is a pure reducer
  (`HeroArtworkSelectionState`, `heroArtworkOnLoaded`, `heroArtworkOnFailed`). The first
  successfully decoded portrait/near-square source is retained while later candidates are tried,
  a successful landscape still wins, and the retained real image is rendered when later
  candidates fail (the brand mark only when no real image decoded). The classification pass
  reuses its successfully decoded painter for display (no second request, no separate render
  failure path), ignores superseded callbacks and keeps hidden/safe classification.
- Presentation settling: `MovieCardMetadataClient` / `SeriesCardMetadataClient` now report
  `succeeded` for a valid parsed payload, and the stores settle presentation only through the
  shared `presentationSettlesAfterFetch` policy (marker `presentation_settled_v2`). A failed,
  canceled, challenged, malformed or oversized attempt keeps cached facts/art, stays
  non-blocking and remains eligible for a later natural bounded retry after the existing
  cooldown; a legacy R05 marker alone no longer settles, so the selected hero can revalidate a
  genuinely absent presentation once. Technical completeness, cooldowns, series in-flight
  sharing, owner keying and stale-owner rejection are unchanged.
- Owner phone instruction (2026-10-10): «حتى الجوال الهيرو الخلفيه تظهر كبيره ومقربه مره وبعضها
  تجي صغار خليها نفس المقاس». Portrait phones now render every successful artwork source into
  one uniform 16:9 window (full Home-content width, height derived from that width, placed below
  the measured header/safe top inset, aspect-preserving centered Crop, lower edge blended by the
  existing vertical mask). The R05 0.56-width Fit side-poster phone presentation is removed;
  loading, retained portrait, failure and brand all stay inside that reserved window. TV/wide
  windows use the 12.5 full-bleed physical-left Crop background for landscape and retained
  portrait sources. Other adaptive windows keep their content fit; no zoom, scale, stretch,
  source-dependent sizing or tall TV container on phones.

### 12.5 Owner Home hero / Continue Watching correction (2026-10-24)

This bounded correction supersedes only the wide/TV contained `Fit` portrait fallback and the
old Continue Watching RTL-right fill origin. It preserves the accepted candidate order, decoded
aspect classification, retained-painter reuse, stale-result rejection, phone 16:9 window, hero
selection/rotation, favorite callbacks, focus and D-pad ownership.

- TV/wide artwork: every successful source, including a retained portrait fallback, renders as an
  aspect-preserving `Crop` background in the same full hero bounds, biased to the physical left.
  The 0.56-width contained poster branch is removed; no stretch, `FillBounds`, duplicate blurred
  image or new provider request is introduced.
- Hero copy: the header and copy are explicit vertical siblings, so the measured header reserves
  its own region before the copy receives the remaining height. The copy reserves one two-line
  title slot and a two-row facts budget; actions are measured and bottom-anchored. No narrative
  synopsis or plot band is rendered or reserved on Home; dense facts may wrap within their measured
  rows and never move the title or actions into the header. Hero height policy, phone header and
  phone artwork window are unchanged. The Details story remains unchanged.
- Continue Watching: the shared `BoxedHistoryCard` gold fill starts at the physical LEFT with
  `AbsoluteAlignment.CenterLeft` and grows rightward. The track, colors, truthful
  `movieRecentPlayedFraction`, invalid/unknown-duration behavior, Arabic text, time row, artwork,
  identity slots, removal and focus behavior are unchanged.

### 12.6 Resume progress direction continuation (2026-10-25)

The owner extended the physical-left watched-progress direction to the remaining resume surfaces.
This supersedes only the old physical-right/independent orientation wording for those indicators.
It preserves all accepted dialog, Details, player and focus contracts.

- The shared `PhysicalLeftProgressFill` atom is the production played fill for the Home/Movies/
  Series Continue Watching card, the shared `MovieInlineResumeStrip` used by Movie and Series
  Details on phone and TV, and the shared `ResumePrompt` used by Movie and Series playback.
- Track geometry, colors, labels, truthful `positionMs / durationMs` fraction, clamping and
  per-component visibility rules are unchanged. The unplayed remainder stays on the physical
  RIGHT; the fraction is never inverted.
- Dialog dimensions, typography, icons, action arrangement, initial focus, closed D-pad graph,
  Resume/From Beginning/Back callbacks, saved-position persistence, offline/recovery behavior and
  pending-Resume blocking are unchanged.

### 12.7 Hero insufficient-height correction (2026-10-25)

The owner-visible hero copy must never overlap its header or action row when the viewport cannot
carry the full reserved band. This supersedes only the fixed-copy-height assumption.

- Header height is measured from the real title/subtitle typography, the actual status-bar inset
  and the top-action minimum. The hero keeps its accepted viewport policy whenever that policy can
  carry the copy band.
- The minimum hero height is derived from the real HomeHeroFacts row height (24dp floor,
  font-scale-aware), the worst valid five-entry metadata wrap, and the measured/guarded action
  height. It is a viewport/font-scale floor, not an individual item or metadata dependent height.
- The final copy placement is executable: normal bottom-anchored band first, then compact gaps and
  finally minimal gaps when measured facts exceed the reservation. The placed rectangles keep the
  title below the header, facts below the title and facts plus a gap before the actions; actions
  stay inside the usable hero. Home reserves no narrative plot band.
- TV and portrait-phone heights are preserved when the band fits. A necessary fallback grows the
  hero item within the existing Home scrolling owner; no second scroll/focus owner, clipping,
  hidden buttons, universal font shrink or synthetic metadata is introduced.

### 12.8 Movies/Series Recent removal ownership (2026-10-25)

The shell-level select-gesture ownership proven by Home and Favorites now also protects the
Movies and Series `اخر مشاهدة` grids. This is a removal/focus correction; history keys, deletion
semantics and persistence are unchanged.

- One physical hold removes exactly one captured stable history key. The shell guard is armed
  before the parent-owned mutation, consumes every remaining select-key repeat and the final
  KeyUp, survives card/grid/last-item disposal and releases only on the real release.
- The grid waits for the owner-guarded updated list, then focuses the next surviving stable key or
  the nearest previous one, preserving the grid's scroll ownership. The card's `FocusRequester`
  is bound to an explicit focusable node; a request is never treated as success until the intended
  key reports current focus. The stale past-index is not proof of current focus.
- Surviving requesters are retained by stable key in a parent-owned cache across list updates and
  grid recreation. The handoff target remains owned after the controller finishes; scroll
  observation and ordinary restoration cannot overwrite it. A real move to a different card
  releases the ownership.
- When no card remains, the selected Recent/category control must report actual focus before the
  parent clears the pending handoff or finishes on TV. On non-TV presentation there is no TV
  category focus owner: after the authoritative empty presented-list update, clear the pending
  empty handoff, retry state and removal lock, then finish the controller. This is required when a
  search query filters Recent to one card and a later query clear reveals another card.
- Failure never falls through to Refresh and is not reported as complete.
- A new explicit `focusContentRequestId` supersedes completed removal ownership even when
  `focusFirstItemRequestId` is zero. Deletion → Up → OK on the already-selected Recent returns to
  the remembered surviving card, not index zero.
- The ordinary navigation-memory restoration effect yields to the removal transaction. The named
  notice is posted once only after the authoritative success result:
  `تمت إزالة «<display title>» من آخر مشاهدة` for Recent and
  `تمت إزالة «<display title>» من متابعة المشاهدة` for Home Continue Watching. The display title is
  captured with the exact key before mutation using the card's primary-title rule (Series prefers
  its real `seriesTitle`). Failed, stale or rejected operations post nothing.
- A category-entry focus request is consumable: it is cleared only after the intended attached
  item actually obtains focus (or the user deliberately moves elsewhere). A real move to a
  different card releases removal ownership.
- Short press still opens the card. Touch long-press uses the same one-key controller and does not
  create a second post-long-press click. Home and Favorites navigation behavior is unchanged.

### 12.9 Ambiguous SDR player-color compatibility (2026-10-25)

A compatibility assumption, not a universal decoder rule: only on the evidenced Amlogic platform,
for limited-range H.264 whose codec profile independently identifies an 8-bit profile, with
BT.2020 primaries, unspecified transfer, no HDR static data and no HDR transfer, the player may
treat the stream as SDR BT.709 limited and select a software H.264 decoder. The original incoming
format remains the classification input; decoder reuse is rejected when the active codec and the
new format do not share the compatibility policy. Full-range, explicit SDR, PQ/HLG, HDR static,
high-bit-depth, non-AVC and no-colorInfo content are not rewritten. CAVLC 4:4:4 Intra
(`avc1.2C…`, profile_idc 44) is also excluded because it does not independently establish 8-bit
input. The assumption does not claim visual color correctness; it removes the evidenced vendor
HDR promotion.

### 12.10 Owner Home hero typography and metadata layout correction (2026-11-09)

This bounded correction supersedes only the Home-hero title size/weight, the Home-only genre flow,
the Home technical-facts typography/row flow and the obsolete five-entry Home height reservation
recorded above. The accepted artwork window/crop/gradient, measured header, compact action atoms,
physical-right composition, navigation, focus ownership and all Details renderers remain unchanged.

- Title: existing title data and font family, now 28sp SemiBold with 34sp line height on TV and
  phone, maximum two lines inside the same accurate two-line slot. The existing final ellipsis
  remains only for a title longer than two lines; provider wording is not stripped or renamed.
- Genres: one dedicated 12sp Regular/18sp line. At most two complete provider-order labels are
  shown with a centered dot; omitted unique labels are represented by an LTR `+N`. If no complete
  label fits, only the count is shown. Verified delimiters are comma, Arabic comma, slash, pipe and
  semicolon; ampersands are never split, so compounds such as `Action & Adventure` stay whole.
  Labels are never translated, abbreviated or truncated. Full genres remain on Details.
- Technical facts: a separate line at TV 13sp Medium/20sp and non-TV 12sp Medium/18sp, retaining
  the truthful formatters, quality chip, gold semantic icons and available-field order
  (Movie year/duration/quality/rating; Series quality/seasons/episodes/rating; unavailable fields
  omitted). Normal TV facts fit one row; actual width/font scale may use at most two measured rows
  with whole groups. Separators appear only between groups on the same row. Facts prefer the
  normal copy width; when truthful whole-group widths cannot fit there, the existing Home caller
  may expand only the facts line, right-aligned, up to the hero's existing content bounds and only
  as far as the measured requirement. If even those bounds cannot carry the whole groups at the
  approved typography, the measured conflict is surfaced and no out-of-bounds row is placed; fonts,
  fields and row limits are not silently changed to claim a fit.
- The new typography/slot metrics are shared by rendering, slot budgets and minimum-height
  calculations; the former five-entry Home flow and 36/42sp TV title reservation are removed.
  Title, genre and two-row facts reservations keep the bottom-anchored actions stable across hero
  rotation/metadata arrival. Home renders no narrative synopsis and reserves no plot band; the
  Details story remains unchanged. The measured insufficient-height fallback remains.

Status: LOCAL_ROUND source candidate for independent review. Captures remain OFF; automated visual
validation is NOT RUN and owner visual acceptance of the new candidate is PENDING. This record does
not close the section or grant merge/signing/release authority.

### 12.11 Owner Home synopsis removal (2026-11-10)

The owner rejected the film/series synopsis appearing under the Home hero technical facts. The Home
hero now presents only the original title, the genre line when present, available technical facts
and the existing actions. No plot Text, semantics or reserved band is rendered even when metadata
or the catalog item contains a plot; plot arrival/removal or hero rotation cannot introduce a story
or a plot gap. The story on Details remains unchanged. This supersedes only the contradictory Home
plot/plot-reservation wording in 12.5, 12.7 and 12.10; all other accepted layout, title direction,
facts, actions, artwork, focus and navigation behavior remains. The unrelated 136px/152px
two-line-capacity finding stays open. Visual acceptance of this candidate is PENDING; captures
remain OFF.

### 12.12 Owner Home TV action-row spacing (2026-11-10)

For normal TV only, the Home hero facts-to-actions gap is 16dp and the hero bottom padding is 32dp
(previously 8dp/40dp). The paired sum remains 48dp, so the title, genre and facts upper coordinates,
hero minimum height and following sections stay unchanged while the measured action row and its
focus/hit bounds move down by 8dp. Non-TV spacing remains 10dp/24dp; compact and minimal
insufficient-height fallbacks are unchanged. This supersedes only the old normal-TV action-bottom
spacing; all other accepted Home, Details, focus and navigation behavior remains. Owner visual
acceptance is PENDING; captures remain OFF.

### 12.13 Owner Home hero right-edge alignment (2026-11-11)

The owner observed that the hero item name, genre line, technical facts and action buttons did not
share the alignment of `متابعة المشاهدة` and `الرئيسية`. The Home header text, the section-heading
text and every Home hero presentation group now resolve to one physical-right content axis. On TV
the hero copy host uses the same 26dp inset as the header text; the section-heading text already
reaches that edge through its existing heading-only inset, and its parent, card and row geometry is
unchanged. The hero title, the rightmost visible genre label/count, the rightmost visible fact or
quality-chip outer border on each row, and the primary action's outer border all end on that axis.
The favorite action remains physically left of the primary action.

The accepted title/copy width budget stays independent of the anchor and remains 27dp on TV, so
title measurement width, the two-line slot, ellipsis and the 0.46 TV copy policy do not change with
this alignment. Only the metadata's extra 10dp outer group gutter is compensated, and only at
placement time: the genre line keeps its unchanged selection width budget, and each fact row keeps
its logical measured width, row partition, separators, interior group gaps and chip padding. The
row-leading fact group is measured for rendering without its unused physical-right outer gutter, so
its padded box stays inside the row it reports while its visible content ends on the shared axis; no
child is placed outside the row. No graphics translation, absolute pixel offset, RTL change or
global padding removal is used. All vertical coordinates, the normal-TV 16dp/32dp action spacing,
header/hero heights, artwork, typography, colors, captions, callbacks, focus/hit bounds and the
non-TV composition are unchanged; Details, headings, cards and scrolling are untouched. This
supersedes only the old TV 27dp hero anchor and the genre/facts-only common inset. Captures remain
OFF, automated visual validation is NOT RUN and owner visual acceptance of this candidate is
PENDING.

## 13. Login / Who's Watching / entry-subflows adoption record (2026-10-11)

The owner accepted the R03 Login model (`HULK-SA-LOGIN-PROFILES-DESIGN-R03.zip`, SHA-256
`0fba8e5f03289759338ac5f4fbf2694035a185b489f3aa2664682926c9c36bca`) and directed its Android
implementation (`login-profiles-ui-alignment-20261011`, LOCAL_ROUND R03). This record adds the
section's adopted variant to the shared contract; it does not close or rewrite the accepted
Movies/Series/Live/Home records, and it grants no merge, signing, tag, release or capture
authority.

### 13.1 Login — adopted centered composition

- Login uses ONE bounded credential form centered horizontally and vertically in the safe
  viewport on TV, phone portrait/landscape, tablet and foldable. `resolveLoginLayoutPolicy`'s
  former TV/roomy `PREMIUM_SPLIT` brand column, logo node and reserved split/logo space are
  superseded for Login only; the original HS logo assets stay unchanged for their other callers.
- The form max width is the source expression `(width * .41f).coerceIn(420.dp, 520.dp)` on TV,
  `560.dp` for non-TV width at least 600dp, `480.dp` otherwise, always clamped to the real safe
  available width after the existing page/safe insets and applied as max-width before
  `fillMaxWidth` in a loose bounded parent. One bounded scroll owner keeps fields, checks, status
  and actions reachable under IME/short height/large text.
- The form surface is matte near-black with a restrained shape and NO external elevation or
  drop shadow. Decorative background: the bundled original poster walls
  `login_poster_wall_tv.webp` (1920x1080, sha `bbe95ec6…`) for landscape/TV and
  `login_poster_wall_phone.webp` (1080x2400, sha `1acedbde…`) for portrait, drawn static, local,
  non-focusable, aspect-preserving `Crop` with no semantics, no repeats, no added shadow/glow and
  no network load. Earlier Login backdrops (gold glow, geometry/neon, single city image,
  illustrated collages, sports imagery, split brand panel) are superseded.
- Exact copy: `تسجيل الدخول`, `ادخل بيانات اشتراكك للمتابعة`, `كود الدخول`, `اسم المستخدم`,
  `كلمة المرور`, `تذكر الحساب`, `اظهار كلمة المرور`, `اشتراك جديد`. Field order keeps the auth
  contract (access code, username, password).
- Scoped Login physical placement (this section only): each field's single existing key/person/lock
  glyph sits physically RIGHT, before the Arabic wording (key warm gold; person/lock source ivory).
  Each checkbox square sits physically RIGHT of its own caption; the remember group is at physical
  LEFT and the show-password group at physical RIGHT when both fit, wrapping whole groups when they
  do not. These are Login exceptions to the shared icon-left action rule, not global reversals.
- Actions fill only the bounded form content width: primary gold Login above secondary dark
  `اشتراك جديد`, complete captions, one existing glyph physically LEFT, compact shared heights with
  the movieActionHeightDp floor, in-bounds `goldFocusEdge`. TV/wide keeps the real Growth QR/URL
  routing and narrow keeps the real website callback; auth, focus, keyboard/IME and
  remember-account/password policies are unchanged.

Owner decision 2026-11-02: successful authentication restores the established local customer owner
automatically across host/code changes. The subscription-identity confirmation and its host labels
are retired entirely. Historical account-choice geometry is only a sizing reference for other
entry dialogs; it does not authorize a prompt, notice or pending-decision gate in authentication

Owner supersession2026-11-02, Login only: errors use typed resolver/provider/validation provenance,
not Arabic message equality. All Login notices are concise complete single-line copy with no
terminal punctuation, measured with maxLines=1/softWrap=false and no clipping/ellipsis/type shrink.
One Login-only status slot reserves its actual font/icon/padding height across empty/error/replaced/
cleared states; authentication and website failures cannot stack or move/resize the accepted actions.
Other shared EntryNotice callers retain full multiline copy. Confirmed offline is distinguished from
unknown/unvalidated connectivity by the existing callback owner; semantic API/expiry/auth errors
retain their cause. The owner selected option1 after real Compose narrow-width proof: expiry copy
is now «انتهت صلاحية اشتراكك», replacing the earlier requested longer renewal sentence. Other exact
Login copy follows CC371R11 owner packet. Existing form/fields/fonts/actions/RTL/single scroll and
polite live region remain. This supersedes earlier long Login connection/wrapping wording only;
source/tests/build do not establish visual acceptance, which remains PENDING
The Login form uses one remembered standard visibility-based BringIntoViewSpec: visible field/caret
bounds stay still, and offscreen targets remain reachable through its one existing scroll owner
This supersedes TV pivot alignment only inside that form; dialogs and other screens retain their
policies. Reserve actual measured text/icon pixels plus independently rounded padding-edge pixels,
then convert the reserved height to dp; do not sum unrounded padding and clip a line at fractional density

### 13.2 Who's Watching / management / entry options

- Picker keeps the small original HS header mark above `من يشاهد الان ؟`, the real stable-ID TV
  card row with the existing `profilePickerTvMetrics` family (card 154/176/190dp, avatar
  82/96/106dp, gaps 14/20/24dp), truthful current/Kids/protected indications and MAX_PROFILES Add
  availability; phone keeps two complete columns only when the measured footprints fit, otherwise
  one, with one scroll owner. Original avatar family only; no seeded names/profiles.
- Management/editor and entry options reuse the shared bounded entry-dialog expression: max
  560dp expanded (TV or width at least 720dp) / 440dp compact, clamped to safe width, applied as
  max-width before fill. Option controls, type choices and Back actions keep natural compact
  widths; fields and real lists may fill the bounded parent. The older subordinate board's
  stretched switch rows and full-width Back are superseded.
- All subordinate Login/Picker/management/PIN/parental/QR/account-choice loading, empty,
  validation, error, lockout and confirmation states keep the shared dark/gold/ivory bounded
  notice/action family, existing once-only callbacks, truthful connectivity classification and
  first-press Back/focus return.

Implementation status: owner instructed review-and-merge for this section on 2026-10-11
(«راجع وادمج»); the section publishes as one PR from `ui/login-profiles-ui-alignment-20261011`
(candidate `login-profiles-ui-alignment-20261011-r07`). Reference acceptance does not extend to
individually unexercised subordinate states, and optical/runtime limits remain as recorded in the
task's round RUNTIME-EVIDENCE files.

### 13.3 R04 owner corrections — scoped Login rules (2026-10-11)

These R04 corrections are scoped to Login and supersede only the conflicting R03 wording:

- Access-code glyph: the `كود الدخول` key uses exactly the same resolved neutral ivory icon-tint
  mapping as the `اسم المستخدم` person and `كلمة المرور` lock glyphs for normal/focus/disabled
  states. The R03 gold-key direction is superseded; no gold/goldBright/access-code-only override.
  Vector identity, 22dp size, physical RIGHT-before-wording placement and the field's own focus
  edge/cursor are unchanged. Person/lock colors are not altered to match the key.
- Caption-to-glyph gap: simple actions keep exactly ONE caption-to-glyph spacing owner
  (`EntryActionButton`'s single `Row(horizontalArrangement = Arrangement.spacedBy(6.dp))` with one
  17dp glyph/spinner slot). No duplicate Spacer, wrapper padding or second reserved slot; the
  loading replacement reuses that same single slot and adds no second gap or glyph.
- Busy primary rendering: while authentication is genuinely pending, the primary action keeps the
  theme gold fill at full opacity with the full-opacity `onPrimary` dark caption and spinner. The
  loading state is applied BEFORE the ordinary disabled treatment; only genuinely disabled
  non-loading actions use the existing dimmed surface. Eligibility/semantics/callback guards and
  the once-only submit remain unchanged, and completion/failure/cancellation restore the normal
  state through the real request lifecycle.
- Form surface: the Login form uses the opaque near-black matte gradient (alpha FF, same source
  hues) with no external elevation/drop shadow and no gold presentation frame.

### 13.4 R05 owner corrections — option anchoring, error copy, exact gap (2026-10-11)

- Login option row anchoring: when both full option groups fit one bounded form-content row, the
  complete `تذكر الحساب` group is anchored at the physical LEFT edge and the complete
  show-password group at the physical RIGHT edge (outer `Arrangement.SpaceBetween` over the full
  bounded width, or equivalent explicit physical slots). R05 supersedes any centered/relative-left
  interpretation. Inside each group the checkbox stays physically RIGHT of its own caption with the
  existing internal gap; checked state and callbacks are unchanged. When full captions do not fit
  (large font/IME/narrow), complete groups stack: show-password right-anchored in its own row,
  remember left-anchored in its own row, with reachable full captions and the stable focus graph.
- Error copy: app-authored error/validation text carries no terminal full stop or ellipsis. The
  scoped shared display formatter (`entryErrorDisplayText`) removes only trailing `.`/`…`/U+06D4
  sequences and trailing whitespace/directional marks for dynamic/server-provided error text;
  interior punctuation, decimals, domains, URLs and meaningful content stay unchanged, raw error
  identity/classification stays authoritative, and a punctuation-only result falls back to the
  existing truthful generic error wording. This supersedes the earlier "server text unchanged"
  wording only for trailing decoration of displayed error copy.
- Caption-to-glyph gap: simple actions use exactly ONE 6dp spacing owner (a single
  `Arrangement.spacedBy(6.dp)` or a single `Spacer(width = 6.dp)`, never both) with no second
  spacer, reserved leading-icon slot or icon-wrapper padding; the loading spinner reuses the same
  single slot. This concretizes the R04 open-ended "match New Subscription" wording for the Login
  action.

### 13.5 R06 owner corrections — one-space action gap, connection copy (2026-10-11)

- Login action gap: the visible caption-to-icon separation in `تسجيل الدخول` and `اشتراك جديد`
  is ONE ordinary U+0020 space, resolved from the live action caption font/style (13sp bold, theme
  IBM Plex Sans Arabic, current density/font scale) through the existing text measurement and used
  as the single spacing owner (`captionGlyphGap`). R06 supersedes R05's fixed 6dp for these two
  actions only; every other `EntryActionButton` caller keeps its default. No second spacer, literal
  edge space, reserved slot or wrapper padding; the loading spinner keeps the same single gap.
- Login connection copy: confirmed no-internet shows
  `لا يوجد اتصال بالانترنت ، تحقق من اتصالك وحاول مرة اخرى`; a service failure while availability
  is not disproved shows `تعذر الاتصال بخدمة HULK ، حاول مرة اخرى` (no period after HULK and no
  terminal punctuation). Confirmed offline is resolved from the existing authoritative
  `rememberUsableNetworkState` binding and applies only to the raw service-unavailable failure;
  validation, access-code and credential failures keep their own copy, and raw exception/status
  classification is unchanged. The confirmed-offline icon mapping is used only for confirmed
  offline; other failures keep the general error icon.

## 14. Favorites Model 01 adoption record (2026-10-11)

On 2026-10-11 22:15:46 Asia/Riyadh the owner selected Model 01 — Unified Grid after receiving the
three Favorites TV/phone model files (`نعم 1`). The accepted reference package is
`HULK-FAVORITES-MODEL-01-20261011.zip` (SHA-256
`89a267ac69d504e9faa5f0d0d09059ad074c3555ebed652b8aad1bd86d759a5f`). This record documents
**design-reference acceptance**. The Android implementation
(`favorites-ui-alignment-20261011`, LOCAL_ROUND R01) is under owner review — **PENDING**; no
Favorites merge, signing, tag or release is authorized or implied.




### 14.1 Adopted composition, naming supersession and reuse

- One unified adaptive grid. Title `المفضلة`, subtitle `كل ما حفظته في مكان واحد`, and the real
  current-projection count (`عنصر` for the mixed All projection, `فلم`/`مسلسل`/`قناة` for the real
  type filters). The compact existing Refresh action stays at physical left; no stretched pills,
  no focus scaling, no selection-driven size change.
- Compact type filters in physical RTL order `الكل` / `الافلام` / `المسلسلات` / `القنوات`, using
  the accepted Live fixed-category `FocusButton` anatomy and `rememberLiveCategoryStripMetrics`
  height/text expressions; selection is the committed gold fill and focus remains a separate
  in-bounds edge. Default is All; the selection and grid location persist through the existing
  per-account/profile navigation owner (`NavigationMemoryStore`), not a new store.
- Cards reuse `MoviesCatalogBoxedCard` / `SeriesCatalogBoxedCard` with their accepted square
  artwork, two reserved title lines, reserved footer slots and passive saved-heart badge, and the
  accepted Home live-channel variant (`LiveChannelHomeCard`) with contained 16:9 artwork, real
  name and `بث مباشر`; channels gain no VOD rating/duration/season/progress. Missing metadata stays
  absent in its reserved slot and no value is fabricated.
- Whole-Favorites states: `جاري تجهيز المفضلة` (initial unresolved loading, never a false empty),
  a compact observed refresh state over cached cards, `لم تضف اي محتوى الى المفضلة بعد`,
  `لا توجد افلام في المفضلة` / type-specific filtered-empty wording,
  `لا يوجد اتصال بالانترنت ، تحقق من اتصالك وحاول مرة اخرى` for confirmed offline, and
  `تعذر تحميل المفضلة ، حاول مرة اخرى` for a service/catalog failure; cached cards stay usable
  behind one bounded notice with the existing Retry owner. Connectivity classification uses the
  existing authoritative usable-network binding; a failed request alone is never labeled offline.
- Global app-authored naming supersession: every Favorites caption previously `قائمتي` is now
  `المفضلة` and `في قائمتي` is now `في المفضلة` — TV rail/table, mobile bottom navigation,
  smart-search destinations, the Details drawer, Home hero favorite action, Movie/Series/Kids
  Details actions and Favorites-context loading/empty/refresh wording. This supersedes only the
  literal caption strings quoted in section 12.1; the accepted Home hero geometry, measured width
  reservation, icon placement, compact action atoms and callbacks remain authoritative and
  unchanged. No server content name, enum/destination identity, persistence key/schema or stored
  favorite is renamed.
- Adaptive/input: actual usable constraints and the accepted catalog sizing expressions decide the
  column count (the mockup count is illustrative); compact phone portrait uses two columns when
  the accepted card geometry fits, otherwise one. One grid/scroll owner with stable `type:id`
  keys preserves details-return filter, item and scroll location. Removal focuses the next
  surviving stable key, then the previous, then the always-attached type selector; a removal
  long-press release cannot open the replacement card. Captures remain OFF; automated visual
  validation is NOT RUN — CAPTURE NOT AUTHORIZED until separately authorized.

### 14.2 R02 owner correction — no routine Favorites Refresh control (2026-10-11)

This supersedes only the conflicting Favorites wording in section 14.1 and the reference
requirement to display a permanent Favorites Refresh action:

- The Favorites page has NO routine Refresh control on TV or phone: the circular header Refresh
  action and its reserved header space are removed, and the whole-list empty state has no ordinary
  Refresh button. Other sections keep their existing controls.
- Reactive updates remain unchanged: Favorites still repaints from the existing state/catalog/
  favorite flows; no polling, timers, extra catalog requests or new state owner is introduced.
- Error-only recovery is preserved: the confirmed-offline / failure states and the cached-content
  error notice keep their existing Retry action, the only remaining refresh path on this page.
- With an empty projection the selected type filter and the navigation stay reachable; the
  last-removal focus fallback still returns focus to the always-attached type selector.

The R01 Favorites candidate review is **PENDING** and the R02 candidate
(`favorites-ui-alignment-20261011-r02`) supersedes it for all Favorites review scope. Captures
remain OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

## 15. Search Model 01 adoption and Home hero favorite caption correction (2026-10-12)

On 2026-10-12 01:48:18 Asia/Riyadh the owner selected Search Model 01 — Unified Grid and a
separate bounded Home hero correction. The accepted reference package is
`HULK-SEARCH-MODEL-01-20261012.zip` (SHA-256
`99de8ef20dd45200e054a1873a0a602a8961ca94e036ca076f5b593510f4105b`). This record documents
**design-reference acceptance**. The Android implementation
(`search-ui-alignment-20261012`, LOCAL_ROUND R01) is under owner review — **PENDING**; no Search
merge, signing, tag or release is authorized or implied. The active Search route is
`ProfileSmartSearchLayer.kt` (dispatched from `HulkApp.kt`); the unreachable legacy
`UnifiedSearchScreen` in `MainShellScreen.kt` is not the active owner.

### 15.1 Adopted Search composition

- One page owner (`ProfileSmartSearchLayer.kt`) with the compact real header title `البحث` and
  subtitle `ابحث في الافلام والمسلسلات والقنوات`, one compact editable input (hint
  `اكتب اسم فلم او مسلسل او قناة`, existing microphone entry and IME handling preserved, end
  action space reserved so text never runs under the microphone), compact type filters and one
  unified results grid. The existing TV rail and stable mobile navigation ownership are unchanged.
  See 15.4 for the owner's header/naming correction that supersedes the badge and the earlier
  `فيلم` wording.
- Physical RTL filter order is `الكل` / `الافلام` / `المسلسلات` / `القنوات`, using the accepted
  Live fixed-category `FocusButton` anatomy and `rememberLiveCategoryStripMetrics` height/text
  expressions, 7dp between chips, committed gold selection, a separate in-bounds focus edge and no
  focus scaling. The search filters reorder only this selector; they never touch the rail
  destination list order.
- Results heading `نتائج البحث`; any count shown is the real current filtered result count.
  Movies and Series reuse `MoviesCatalogBoxedCard` / `SeriesCatalogBoxedCard` (square artwork, two
  reserved title lines, truthful reserved footers); channels use `LiveChannelHomeCard` (contained
  16:9 logo, real name and `بث مباشر`, no VOD metadata). Card activation keeps the existing
  open/route callback and long-press keeps the observed favorite behavior.
- One grid/scroll owner with stable `type:id` keys. TV columns derive from
  `tvCatalogMetrics(boxedCards = true)` and `movieCatalogMinCellWidthDp`; compact phone portrait is
  capped at two accepted columns when both fit, otherwise one; short windows keep the scroll owner
  and the keyboard/IME reachability path.

### 15.2 History and subordinate states

- Blank query keeps the existing profile-scoped recent CONTENT history (same store, dedup,
  ordering, open/delete/clear callbacks). History cards adopt the accepted square-artwork/title/
  footer family with real stored title/type/year only, compact natural-width `فتح` / `حذف` and a
  compact `مسح الكل` shown only when history exists; no fake ContentItem or new persistence owner.
- The oversized empty rectangle is removed. Applicable states use one compact centered dark/gold
  notice family (`SmartSearchStateNotice`, surface `#11120D`, gold border/ glyph): no history
  `ابدا البحث` / `اكتب اسم فلم او مسلسل او قناة`; minimum length `اكتب حرفين على الاقل` /
  `تظهر النتائج مباشرة بعد كتابة حرفين`; pending `جاري البحث`; catalog resolving
  `جاري تحميل المحتوى`; no match `لا توجد نتائج مطابقة` / `جرب اسما اخر او غير نوع المحتوى`;
  filter-specific no match stays truthful to the selected type.
- Catalog failure/retry reuses `MoviesErrorNotice` / `MoviesOfflineEmptyState` with the existing
  authoritative usable-network binding and the existing refresh owner, and cached local results
  stay usable behind one bounded notice. A failed request alone is never labeled offline.
- Preserved intact: ranking, normalization, phonetic cross-script matching, the two-character
  threshold, debounce, cancellation, stale-result protection, profile/Kids isolation, history
  storage and voice callbacks. The activity-level voice status messages (listening/permission/
  unavailable/error) remain their existing transient system messages; converting them into the
  in-composition notice family would change activity-level voice ownership and is not part of
  R01. TV reaches input, microphone, filters, cards/history controls and the rail; Back and
  details-return restore the existing context.

### 15.3 Bounded Home hero correction

Source-confirmed cause: `HomeHeroActions` resolved
`favoriteCaption = if (isFavorite) "في المفضلة" else "المفضلة"`. For BOTH Movie and Series Home
hero on TV and non-TV the displayed caption is now the constant `المفضلة`; only the observed
`Favorite` / `FavoriteBorder` glyph changes with `isFavorite`. The accepted fixed action-width
reservation (the historical longest wording), height, spacing, physical placement, gold icon tint,
once-only callback, primary action, hero facts/artwork/rotation, focus edge and measured
narrow-layout fallback are preserved, so the action group never shrinks or reflows. Other
Details/player/card favorite captions are untouched.

### 15.4 R01 owner corrections — naming, header and catalog card sizing (2026-10-12)

The owner reviewed the R01 candidate and requested a bounded correction in the same LOCAL_ROUND.
This supersedes only the conflicting wording in 15.1/15.2 and the reference wording:

- Movie wording: app-authored Search copy uses the approved singular `فلم` everywhere (input
  hint, empty-state instruction, `ContentType.smartLabel()` movie branch, recent-content labels,
  counts and notices), matching `catalogCountUnit` / `favoritesCountUnit`. Exact input and
  empty-state instruction: `اكتب اسم فلم او مسلسل او قناة`. The reference board's `فيلم` wording
  is superseded; server titles and stored content are untouched.
- Header: the decorative circular magnifying-glass badge and its reserved spacing are removed. The
  Search header is the accepted text-only section header of `FavoritesScreen`
  (`MainShellScreen.kt`): title `البحث` at 27sp TV / `MOBILE_SECTION_TITLE_SIZE` phone, bold, with
  the muted subtitle at 11sp TV / `MOBILE_SECTION_COUNT_SIZE` phone, physical right alignment, the
  `TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP` start inset plus `tvPageSafeInsets` top inset on TV and
  the accepted phone section insets. Functional microphone and navigation Search icons stay.
- Filters: `SmartSearchFilterBar` adopts the accepted `FavoritesTypeFilterBar` anatomy — the same
  `rememberLiveCategoryStripMetrics` text/height expressions, `rememberCategorySidebarUnderlap`
  viewport/padding expressions, 7dp spacing, committed gold fill, separate in-bounds focus edge
  and stable dimensions — while keeping the Search-specific D-pad wiring.
- Catalog card sizing: the results grid and the recent-content cards use the exact accepted
  catalog expressions (`tvCatalogMetrics(boxedCards = true)`,
  `movieCatalogMinCellWidthDp`, `movieCatalogColumnCount`, the internal
  `FAVORITES_MOBILE_*` phone policy) through one shared Search layout. The previous extra parent
  horizontal padding around the grid was removed so the TV cell matches the Movies/Series catalog
  cell, and the previous Search-only miniature recent-card widths were replaced by the same
  computed catalog cell width. Single items keep the normal card size; TV short windows use the
  accepted `movieCompactArtworkHeightPx` artwork fallback with grid scrolling. Channels keep the
  approved `LiveChannelHomeCard` variant. No focus scaling, clipped footer or fabricated metadata.
- The Home hero correction in 15.3 is preserved unchanged.

Implementation status: LOCAL_ROUND R01 candidate (corrected) was reviewed by the owner and is
**REJECTED for the reported recent-content viewport/focus scope** (clipped recent section, card
sliding behind the heading, bottom actions hidden and TV focus trapped). R01's other corrections
remain valid. The R02 candidate (`search-ui-alignment-20261012-r02`, same LOCAL_ROUND) supersedes
it for that scope. Captures remain OFF.

### 15.5 R02 owner corrections — recent viewport and TV focus transfer (2026-10-12)

- Measured viewport: the TV safe insets are applied exactly once per region — the header/content
  block keeps the accepted top/start insets and now also the physical-left safe inset, the recent
  section applies the accepted bottom safe inset, and the results grid keeps its own accepted
  catalog bottom/end padding. The input border, history controls, "مسح الكل" and card focus edges
  stay inside the usable screen.
- One vertical owner: the complete recent body (heading, `مسح الكل` and cards) scrolls inside a
  single vertical scroll container instead of a LazyRow below a fixed heading. Automatic
  framework relocation is disabled for that body (`moviesNoBringIntoViewSpec`) and the accepted
  measured reveal (`focusedCardScrollCorrection`) reveals the complete card (artwork, title, type,
  buttons, padding, focus edge) whenever it fits; the existing approved
  `movieCompactArtworkHeightPx` short-window fallback shrinks only the artwork when the whole card
  cannot fit the viewport. Card width, typography and normal square artwork are unchanged — no
  miniature recent cards.
- TV focus transfer: from both `فتح` and `حذف`, one UP press reaches the attached selected type
  filter and the next UP reaches the search field. Directional events are consumed only when the
  requested focus transfer actually succeeded or the boundary is intentionally handled
  (`moveFocusTo` reports the real `requestFocus` result); LEFT/RIGHT stay stable. Obsolete reveal
  and navigation jobs (recent reveal, filter's bounded DOWN retry, results-grid navigation) are
  cancelled when focus leaves the content or the owner is disposed, so no automatic relocation
  can pull focus back to the bottom actions.
- All previous corrections are preserved: `فلم` naming, text-only section header, accepted filter
  styling, unified result grid, catalog card sizing, history/profile isolation and existing
  callbacks, and the Home hero constant `المفضلة` caption with heart-only state changes.

Implementation status: LOCAL_ROUND R02 candidate was reviewed by the owner and is **REJECTED**
for the reported Search defects (clipped/trapped recent section, missing/inoperative voice
search, and the last-card Delete LEFT fallback to Clear All). R02's accepted corrections remain
recorded. The R03 candidate (`search-ui-alignment-20261012-r03`, same LOCAL_ROUND) supersedes it.

### 15.6 R03 owner corrections — simplified page, working voice and exact D-pad boundaries (2026-10-12)

- Simplified page and raised cards: the recent-content heading `المحتوى الذي بحثت عنه مؤخرا`, its
  subtitle `المحتوى الذي تختاره يظهر هنا بدون تكرار`, the heading row, spacer and reserved height
  are removed completely and are not replaced by another heading. The type-filter toolbar is
  followed immediately by the catalog-sized history cards, so on initial entry, before any
  directional input, the complete first card (artwork, title, type and both actions) is visible.
  The compact `مسح الكل` control moves to the physical LEFT of the accepted filter toolbar whenever
  history exists, keeping its callback; its UP reaches the selected filter, DOWN the current
  content target, RIGHT the last filter chip and LEFT is a boundary.
- Working voice search: `currentVoiceSearchOwner()` bases voice ownership on the authenticated
  account/session/profile scope and the active Search destination; the notification UI readiness
  latch (which could remain false on a valid session) no longer disables voice. The microphone
  stays visible, focusable and clickable on TV and phone, TV OK activates it, and the existing
  permission, lifecycle, cancellation, request-gate and stale-owner protections are preserved.
  After activation, TV focus returns to the search field, so recognition/cancellation always
  leaves a valid focus target; transcripts still deliver through
  `updateSearchFromVoice`/`updateSearch` into the same query/results owners.
- Exact D-pad boundaries: the last history card's `حذف` no longer falls back to `مسح الكل`;
  RIGHT stays on the same card's `فتح`, LEFT moves only to the next card when it exists, and at
  the final card LEFT stays on `حذف`. From both card actions one UP reaches the selected type
  filter and the next UP reaches the search field. Moving between Open/Delete does not start
  competing reveal jobs (one reveal per focused card index); leaving the card cancels the obsolete
  relocation and keeps the single measured scroll/reveal owner with complete card visibility.
- Preserved: `فلم` naming, accepted text-only header and filter styling, catalog card sizing,
  history storage/profile isolation and callbacks, and the Home hero constant `المفضلة` caption
  with heart-only state changes.

Implementation status: LOCAL_ROUND R03 candidate was reviewed by the owner and is **REJECTED**
for the reported TV Search composition/reveal/navigation scope (full-width Search field in its own
row, oversized Open/Delete saved-content footers, incomplete second-row reveal and unreliable
upward navigation). The R04 candidate (`search-ui-alignment-20261012-r04`, same LOCAL_ROUND)
supersedes it; R03's working voice path and naming are preserved.

### 15.7 R04 owner corrections — TV Search as an accepted catalog section (2026-10-12)

- Top toolbar: Search adopts the accepted `CatalogHeader` hierarchy instead of a separate tall
  header. On TV the section title `البحث` and the truthful current count (results `نتيجة` when the
  query is eligible, saved-history `عنصر` otherwise) sit at the physical RIGHT in the accepted
  185dp title column with 27sp/10sp typography; the compact query field follows immediately beside
  it toward the physical LEFT using the accepted `Modifier.weight(1f).widthIn(max = 630.dp)`
  bounded field policy, with the existing functional microphone at the field's physical LEFT end.
  The large circular Search icon and the separate description row stay removed.
- Filters: the accepted Live fixed-category strip stays immediately below the toolbar in physical
  RTL order `الكل` / `الافلام` / `المسلسلات` / `القنوات`; the compact `مسح الكل` stays at its
  physical LEFT whenever the saved-history projection has removable entries and never deletes
  ordinary results. No permanent Refresh/Category Management controls are added; the existing
  error-only Retry is unchanged. The redundant full-width `نتائج البحث` grid heading is removed;
  the real result count now lives in the top header.
- One catalog body: both projections (saved history when the query is blank, ranked results when
  the existing eligibility/debounce contract permits) render in ONE vertical TV catalog grid on
  the accepted R10 single-scroll-owner policy — `tvCatalogMetrics(boxedCards = true)`,
  `movieCatalogMinCellWidthDp`, `movieCatalogColumnCount` producing a single `GridCells.Fixed`
  column count shared by layout and D-pad arithmetic, `moviesNoBringIntoViewSpec` scoped to the TV
  grid, and the measured `focusedCardScrollCorrection`/`revealFocusedGridItem` reveal including
  footer/actions, focus inset and TV bottom safe inset. The saved-content strip is no longer a
  horizontal `LazyRow` inside a scrolling Column. Search keeps its own memory row and never shares
  Movies/Series/Favorites navigation memory.
- Cards: results and saved history reuse `MoviesCatalogBoxedCard`/`SeriesCatalogBoxedCard` and the
  accepted contained-logo live variant, with the same square artwork, two reserved title lines,
  reserved footer slots and in-bounds focus edge. Saved history activates the card to open the
  content once and keeps its Delete action as a compact secondary control inside the uniformly
  reserved catalog footer (`footerAction`); the oversized separate Open/Delete footer row is
  removed. Deletion keeps its callback, confirmation behavior, storage ownership, select-release
  guard and surviving-item focus fallback; no new long-press meaning is introduced.
- D-pad and restoration: DOWN/LEFT/RIGHT use the RTL column order and full-card reveal; UP from
  the first row reaches the selected filter, then the query field. A partially composed card is
  never a completed reveal, movement is cancelled when direction reverses or the projection
  changes, and there are no settle sleeps or second scroll owners. The terminal Delete control
  keeps focus on LEFT (no Clear All fallback). Details return restores the same surviving
  item/filter/location through the existing per-profile navigation owner; deleting the last item
  falls back to the always-attached selected filter.
- Adaptive/state: when the toolbar genuinely cannot fit (very narrow non-TV windows) the compact
  stacked composition is used; phone-only card sizing never applies to TV. Loading, empty,
  short-query, results, saved-history, cached-error and Retry states keep their shared bounded
  notices within measured content space.
- Preserved: the working voice path and its authenticated-session/account/profile/context guards
  (`notificationUiReady` stays out of `currentVoiceSearchOwner`), `فلم` naming, query placeholder
  `اكتب اسم فلم او مسلسل او قناة`, filter naming, truthful offline/service classification, and the
  Home hero constant `المفضلة` caption with heart-only state changes.

Implementation status: LOCAL_ROUND R04 candidate under owner review — **PENDING**. Captures remain
OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

### 15.8 R05 owner corrections — exact Series field allocation and saved-card Delete reachability (2026-10-12)

- Supersession: the R04 TV toolbar policy of a `Modifier.weight(1f).widthIn(max = 630.dp)` field is
  superseded for TV. For the same window the Search field's outer geometry must equal the accepted
  `CatalogHeader` field slot on the Series/Movies catalogs; the visual comparison showed the
  weighted field did not preserve that equality.
- Exact TV allocation: the Search toolbar keeps the accepted hierarchy — 185dp title column,
  `11.dp - TV_PAGE_GUTTER` gap, then the field. The field is a fixed, measured width:
  row content width (`maxWidth - TV_PAGE_GUTTER`, with the accepted `padding(end = TV_PAGE_GUTTER)`
  row) minus title 185dp, minus the 3dp title gap, minus the real management slot (caption
  `ادارة الفئات` measured with `rememberTextMeasurer()` at 13sp bold plus the accepted compact
  `FocusButton` structure 6dp + 17dp + 24dp), minus 11dp, minus the accepted refresh touch size
  `homeHeaderActionTouchSizeDp()` (48dp), minus 11dp, minus the trailing `TV_PAGE_GUTTER` spacer —
  bounded by `120.dp` minimum and the accepted `630.dp` maximum. The management/refresh action
  space toward the physical LEFT stays unused; no hidden or fake controls, no weight or fill
  expansion on TV. The functional microphone stays inside the field at its physical LEFT end. The
  phone toolbar keeps the existing weight/stack policy.
- Measured equality (Mi Box 4, 1920x1080, density 2, verified by frame capture border analysis):
  Series field border columns x[385..1370], border rows y[48..146]; R05 Search field border
  columns x[385..1370], border rows y[48..146]; both text-field nodes share the same right edge
  (x=1342). Search renders no management or refresh controls.
- Saved-content Delete reachability: on TV the saved-history card body's DOWN moves focus to that
  card's own compact Delete (`حذف`); while a card's Delete owns focus the card's ancestor key
  handler returns false so it cannot steal the action's keys (`deleteFocusedIndex` guard). Delete
  UP returns to its own card body; Delete DOWN moves to the same-column next-row card body (no
  wrap when no next row); Delete LEFT/RIGHT move between neighboring Deletes in the accepted RTL
  column order and terminal directions stay on the Delete — never Clear All. Delete activation
  keeps its direct-removal behavior (no confirmation dialog exists), select-release guard and
  surviving-item focus fallback.
- Device verification: the complete graph above was verified with D-pad probes on the qualified
  Preview build (DOWN/UP/DOWN-next-row/LEFT/RIGHT/terminal-left/terminal-right/terminal-down
  focus dumps). Activation was not re-run in R05 to preserve real owner history; direct removal
  was verified in the R04 evidence. History count/order changed between probes while the owner was
  concurrently using the physical device; one probe accidentally sent a DPAD_CENTER on a focused
  Delete and the resulting state could not be fully attributed.
- Preserved: voice path and guards, `فلم` naming, query placeholder, filter naming, one-grid R10
  body, complete-card reveal, Clear All behavior, offline classification, and the Home hero
  `المفضلة` caption.

Implementation status: LOCAL_ROUND R05 candidate under owner review — **PENDING**. Captures remain
OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

### 15.9 RESUME correction — TV query editing keeps the keyboard (2026-10-12)

- Owner observation: on TV, typing one or two characters closed the system keyboard as results
  appeared; Backspace and further input also closed it.
- Source-confirmed cause: `results` is intentionally empty while the query/debounce/snapshot state
  settles; the `previouslyHadRows` effect requested the selected filter whenever the TV projection
  emptied, with no editing ownership. The field's focus loss then ended the local `tvEditing` state
  and hid the keyboard. Projection key changes could also trigger the grid removal/restoration
  paths to request card focus during typing.
- Correction: one authoritative TV editing owner hoisted to `SmartSearchContent` (the previous
  local flag moved, not duplicated). While editing, projection transitions request no
  filter/card/restored focus; the previouslyHadRows effect rechecks ownership after its frame
  suspension; the grid removal path no longer treats query/ranking key changes as deletions; the
  grid restore path is skipped while editing and rechecks ownership after every suspension; queued
  grid focus jobs are cancelled when editing begins; `readOnly` remains editing-driven only.
  Transient platform/IME window blur is not treated as navigation. One Back owner: the first Back
  ends editing and keeps the query/page (consumed with its release while the system keyboard is
  still visible; the later Back follows existing navigation once the keyboard closed itself). The
  explicit IME Search/Done action ends editing once and hands focus over without activating a
  result/filter/Delete.
- No keyboard re-show loops, forced focus/recomposition, arbitrary delays, disabled live results
  or changed query thresholds are used.
- Erratum: the R05 export labeled this work NEW although it was a correction inside the same
  section task; the RESUME record supersedes that label. The publication candidate exports the
  complete tracked/untracked patch with `--- /dev/null` headers for new files and binds its actual
  hash in the candidate metadata.
- Evidence corrections: the R05 runtime dumps represent different projections (6 → 5 → 4 saved
  items) and are not one uninterrupted sequence; unsupported sequence claims are NOT PROVEN. The
  R05 PNG frames were device-side screenshots taken despite Capture OFF and are recorded as such.
  The R05 `testDebugUnitTest` invocation was UP-TO-DATE; source-string compatibility assertions do
  not prove keyboard/D-pad behavior. Phone/voice re-verification remains NOT RUN. The disclosed
  accidental CENTER press and the saved-history count change remain recorded without attributing
  every change to the probe.
- Verified: TV IME regression exercised with the actual system keyboard on the qualified Preview
  candidate; see the publication evidence archive for the bounded input/focus records.

Implementation status: SECTION_PUBLISH candidate for the Search section — owner review PENDING.
Captures remain OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

## 16. Downloads Model 01 adoption record (2026-10-13)

On 2026-10-13 01:50:10 Asia/Riyadh the owner accepted Downloads Model 01 («ممتاز اعتمد هذا»).
The accepted reference package is `HULK-DOWNLOADS-MODEL-01-20261013.zip` (SHA-256
`803ca4ee06fa28c45704729ae238798ffc1ddc0996867b9cc3a4c27b7ea78957`). This record documents
**design-reference acceptance**. The Android implementation
(`downloads-ui-alignment-20261013`, LOCAL_ROUND R01) is under owner review — **PENDING**; no
Downloads merge, signing, tag or release is authorized or implied.

### 16.1 Adopted TV composition

- TV-only header: the accepted text-only section heading `التنزيلات` with the real item count
  (27sp/11sp, the Favorites header family) at physical RIGHT; a compact inline summary at
  physical LEFT with the real active count (existing QUEUED/CHECKING/DOWNLOADING/PAUSED/
  WAITING_* predicate), the real item count and the measured available storage. A failed storage
  read stays unknown (`المساحة غير متاحة`) instead of becoming a fabricated `0 MB`. The three
  oversized boxed summary widgets stay phone-only.
- TV settings toolbar at physical RIGHT keeps the existing `كل الشبكات` / `WiFi فقط`,
  `الجدولة الان` / real scheduled value and `متزامنة` + real value controls, callbacks,
  supported choices and persisted state; WiFi-only uses the real check glyph (no textual `✓`
  decoration), and the controls use the shared compact button family with the accepted semantic
  glyphs. No Search, Refresh, Category Management or new filter is added.
- TV body: one vertically scrolling full-width list, one row per stable `downloadId`. Each row's
  physical RIGHT-to-LEFT anatomy is landscape artwork (16:9, real record artwork with the
  existing brand fallback) → title with the reserved two-line slot and real film/season/episode
  metadata → status/telemetry column → action cluster. Fixed artwork/status/action columns and a
  weighted title column keep the columns aligned across rows; rows use the scoped dark surface
  and a restrained separator. No poster-card columns, hero or second selected-item panel.
- Actions keep the existing authoritative routing: COMPLETED `تشغيل`, FAILED `اعادة التحميل`,
  PAUSED/eligible WAITING_* `استئناف`, QUEUED/CHECKING/DOWNLOADING `ايقاف`, through the existing
  `onPlayDownload` / `onDownloadPrimaryAction` owners; the Tune priority control keeps its real selected
  state and the Delete/Cancel control keeps distinct `حذف التنزيل` / `الغاء التنزيل` semantics.
  The primary action is the accepted gold fill with the dark caption and one glyph at physical
  LEFT immediately beside the physically-RIGHT caption, one 6dp gap.
- Truthful telemetry: a known total on DOWNLOADING/PAUSED shows the real percent with the thin
  gold track and the real byte pair; an unknown total shows no percent, track, total or ETA; a
  completed row shows its real size with no decorative track; real errors and the real schedule
  line stay visible. `WAITING_NETWORK` keeps its waiting wording and is never presented as a
  proven outage.
- Focus: the existing `DownloadTvFocusGraph`, `DownloadFocusMoveTransaction`,
  `DownloadFocusHistory` and downloadId focus registry are reused with a single TV column;
  LEFT/RIGHT traverse PRIMARY → PRIORITY → CANCEL and back, the right boundary reaches the
  navigation rail, terminal LEFT and last-row DOWN stay bounded, UP/DOWN preserve the eligible
  action slot, and first-row UP reaches the matching toolbar control. Offscreen rows are revealed
  completely before focus is granted using real layout signals; the focused actionable node
  alone receives the in-bounds `goldFocusEdge`, with no scale or simultaneous row border.
- Wording: app-authored copy uses `فلم` and normalized `ا` (for example `ايقاف`, `اعادة`,
  `اولوية`, `الغاء`) while `استئناف`, `ئ`, `ؤ` and `ء` stay correct; no terminal full stop or
  ellipsis and numeric runs stay LTR. Server titles and stored content are untouched.

### 16.2 Preservation boundary

Phone/touch keeps its existing adaptive grid and `DownloadCard` composition. Home download cards,
Details download controls, rail icons/order, download engine/queue/scheduler/foreground
lifecycle/pause durability/file integrity, account/profile isolation, storage queries and
persistence are unchanged. This is a presentation/focus alignment; no migration, data reset or
new dependency is introduced.

Implementation status: LOCAL_ROUND R01 under owner review — **PENDING**. Captures remain OFF;
automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

### 16.3 Owner corrections — phone list, canonical names, Home card, download notices (2026-10-13)

Owner steering 2026-10-13 03:24 Asia/Riyadh (`HULK-DOWNLOADS-OWNER-CORRECTIONS-20261013.zip`,
SHA-256 `a581b0f4e36ad7fbea67efb2e97fd273c3d7a76812d47bad2fecf24204efd099`) supersedes only the
conflicting earlier wording; the accepted TV composition stays. The reference package's
`OWNER-MOBILE-ISSUE.png` records the phone rejection, `OWNER-HOME-NAME-DUPLICATION.jpeg` the
repeated name, `HOME-DOWNLOAD-CARD-MODEL.png` the Home card, and `ACCEPTED-APP-NOTICE.jpeg` the
accepted slim notice family. Android exact-candidate review remains **PENDING**.

- **Phone list**: the previous instruction to keep the phone poster grid is superseded. Phone
  Downloads now renders ONE full-content-width column in the same Model 01 family: portrait cards
  with compact real 16:9 artwork physically RIGHT, canonical title + independent metadata beside
  it, the real status/percent/track/bytes block below, and the compact gold primary + priority +
  Delete/Cancel action row below; one vertical scroll owner; a non-TV window uses the wide
  horizontal row only when the measured columns fit. The compact text-only heading + real
  count, inline summary (real active count, item count, measured storage; unknown stays unknown)
  and the existing settings controls (with the real WiFi-only check glyph) replace the three
  boxed summary widgets on phone as well.
- **Canonical name once**: one scoped display projection (`downloadDisplayIdentity`) is used by
  Home, Downloads and feedback. Series render the nonblank `seriesTitle` once with independent
  `الموسم N  •  الحلقة M`; movies render their canonical title once with `فلم`; the raw
  composite request title is never appended; fallback is the stored record title only when
  canonical fields are missing. Stored records, IDs, files, playback identity and owner scope
  are untouched; no duplicate-word stripping.
- **Home active-download card**: the compact model — canonical title + independent
  season/episode line, real state glyph/caption (`DOWNLOADING`, `PAUSED`, `WAITING_*`), real
  track and telemetry only for known totals, and one whole-card `onOpenDownloads` action whose
  `فتح التنزيلات` caption + physical-left chevron is an affordance, not a nested focusable.
  Up-to-four active entries, stable `downloadId` keys, horizontal browsing and the existing
  progress orientation are preserved; no Home Play/Pause/Delete controls.
- **Download notices**: download instructions/results/errors no longer use the system Toast.
  One scoped notice host above the destination layer renders the exact `ScopedHomeActionNotice`
  family (dark `0xF211120D`, `RoundedCornerShape(12.dp)`, 1dp gold `.45` border, 12/9dp padding,
  ivory 12sp/17sp text, 17dp gold glyph, 8dp gap, caption RIGHT / glyph LEFT, 560dp TV / 340dp
  phone max width, bottom content placement with phone navigation clearance). It is
  nonfocusable, transient (auto-clears), and cleared on owning screen/destination/profile/
  logout transitions. A typed `DownloadFeedback` result keeps the actual outcome semantics
  (preparing, queued, completed, pause, resume, retry, cancel, delete, WiFi, schedule,
  concurrency, priority, error) and never reports success for a button press or a previous
  owner's asynchronous result; unrelated `notify` Toast consumers are unchanged. The display
  layer strips terminal decoration and normalizes `أ/إ/آ → ا` without rewriting stored or
  server data. Android foreground-service notifications remain outside this scope.

Implementation status: SECTION_PUBLISH candidate under owner review — **PENDING**. Captures
remain OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

## 17. Remaining pages + unified action/error notices adoption record (2026-10-13)

The owner selected the remaining-pages bundle (`HULK-REMAINING-PAGES-DESIGNS-20261013-R02.zip`,
SHA-256 `1fa3317df8d7f1df4e32f9133db00d137a65675b3409fda9c472d571fd6dfd3a`) and directed its Android
implementation (`remaining-pages-ui-alignment-20261013`, LOCAL_ROUND R01). The accepted notice
reference is `reference/ACCEPTED-APP-NOTICE.jpeg` rendered by the canonical
`ScopedHomeActionNotice` in `MainShellScreen.kt`. This record documents **design-reference
acceptance and the adopted supersessions**; the Android candidate is under owner review —
**PENDING**; no merge, signing, tag or release is authorized or implied. Captures remain OFF.

### 17.1 Unified affected action/instruction/error presentation

- The affected Search/voice, Settings/preference/update, profile/security, notification and
  Growth/QR outcomes use the canonical compact notice atoms (`Color(0xF211120D)`,
  `RoundedCornerShape(12.dp)`, 1dp theme-gold border at .45 alpha, 12/9dp padding, ivory
  12sp/17sp text, one 8dp gap, 17dp gold semantic glyph, caption RIGHT/glyph LEFT, 560dp TV /
  340dp phone width cap). The duplicate `AppScopedNoticeCard` copy and its extra 2dp Spacer are
  removed; `ProfileAwareHulkApp` now renders the same canonical family.
- Notice events carry their own identity, so consecutive identical real outcomes remain distinct
  events and an obsolete timeout can never clear a newer notice. Ordinary transient notices
  remain nonfocusable and never steal focus, scroll or selection; status/empty/loading notices
  stay in their content slots; validation/PIN errors stay in context; genuinely blocking
  errors/destructive confirmations keep their bounded dark/gold dialogs with real owners.
- `VoiceSearchDelegate.showMessage` no longer uses Android Toast. Real voice outcomes route
  through a scoped feedback (owner + sequence) and are consumed only while the emitting
  account/session/profile/generation still owns the Search request; stale previous-owner results
  are dropped. Voice copy follows 05-MESSAGE-CONTRACT exactly and supersedes section 15.2's
  activity-level voice-status system-message exemption only — speech/permission/request/lifecycle
  ownership is unchanged.
- `SettingsProScreen` no longer uses raw Toasts; its affected results surface through the shared
  notice. App-authored Settings/voice/Growth/popup/update copy is normalized (`أ/إ/آ` → `ا`, no
  terminal periods/ellipses); stored/server content is never rewritten.

### 17.2 Search

- The merged Search layout/geometry, keyboard, voice callbacks and focus are preserved. Only the
  page background changes: `SmartSearchContent`'s vertical gradient is replaced by solid
  `LocalHulkColors.background`; unrelated theme tokens and legitimate gold control
  selection/focus are untouched. Board 08 remains illustrative.

### 17.3 Profile / entry / PIN arrangements

- The merged picker composition and management-row anatomy are preserved. The editor adopts the
  selected split: fields physical RIGHT, avatar/name preview physical LEFT with a separating
  line and a top Back action; narrow windows keep a condensed preview above the fields. Entry
  options adopt rows with the context pane at physical RIGHT and full-width option rows; PIN
  adopts keypad physical LEFT and profile context/masked slots physical RIGHT on TV
  (`PinPanel(splitTv)`), keeping every existing length/attempt/lockout/cancellation and
  `MAX_PROFILES`/primary/Kids/policy owner. A list-view profile deletion failure now surfaces its
  existing truthful message instead of being set but never shown.

### 17.4 Settings, notifications and QR

- Settings adopts the selected TV section-list/detail composition (list physical RIGHT beside
  the existing rail, one authoritative detail pane physical LEFT, selection separate from focus,
  deterministic list↔detail focus return and per-section scroll memory) and the phone
  list-then-detail page with Back restoration. All existing controls/values/callbacks/gating are
  mapped, not reinvented; toggles render a nonfocusable switch visual reflecting the persisted
  value, and cycle/open rows keep their real values.
- Notification Center TV rows replace the poster strip with the semantic gold bell circle and
  keep wide rows, unread state, actions LEFT and the untouched `NotificationTvFocusGraph`,
  keys/order/profile scope and open/read/delete/clear semantics.
- The new-episode alert adopts the bounded horizontal dark bar: gold bell glyph physical RIGHT,
  real title once with independent season/episode metadata, divider, and the existing
  primary/Later actions physical LEFT. Suppression/foreground precedence, presentation
  acknowledgement, once-only activation, popup focus/Back/trigger return and the summary
  Open Notifications route are unchanged; it remains an interactive foreground popup, not a
  passive notice.
- The existing Growth QR dialog adopts the selected horizontal TV family (copy physical RIGHT,
  actual QR with its white quiet zone physical LEFT, vertical divider, compact Back) and stacks
  vertically on narrow windows. Destination model, custom-QR validation/fallback, allowlists and
  real direct-link callbacks are unchanged; no endpoint, enum or phone number was invented.

Implementation status: LOCAL_ROUND R01 candidate under owner review — **PENDING**. Captures remain
OFF; automated visual validation is NOT RUN — CAPTURE NOT AUTHORIZED.

### 17.5 R02 owner rejection and scoped corrections (2026-10-13)

The owner reviewed the R01 Android candidate (`remaining-pages-ui-alignment-20261013-r01`) and
**REJECTED** it for the profile, PIN, Settings, Notification Center and Growth dialog surfaces
(`HULK-REMAINING-PAGES-OWNER-CORRECTIONS-20261013-R02.zip`, SHA-256
`3f9055fcd75826f920a3903f4ff39b730d2681ed729c6391c9c2f92b780a35d6`, independently reviewed
`FAIL`, coordinator review attributed separately on the VPS). The R02 candidate is under owner
review — **PENDING**. Captures remain OFF. This record supersedes only the conflicting 17.1–17.4
wording:

- **Profile pages**: the R01 statement that the merged picker composition stays unchanged is
  superseded. The picker adopts circular identity/Add targets with one equal measured footprint,
  identical avatar/Add bounds and reserved label/badge slots (focus, current or Kids state can
  never change item geometry). Every affected profile page drops its decorative gold radial
  overlay for the existing solid `LocalHulkColors.background`; the scoped dark surfaces and
  legitimate gold action/focus/selection remain. Every profile page Back is the compact control
  at physical RIGHT in the header, visibly separate from the title, caption RIGHT of one
  right-facing physical-LEFT glyph, with first-press Back/cancel and return to the originating
  control.
- **Switches**: the relative R01 `CenterStart` checked alignment is superseded. One shared narrow
  `EntrySwitchVisual` renders checked as theme-gold track with the light thumb physically LEFT
  and unchecked as the accepted muted track with the thumb physically RIGHT, independent of the
  ambient layout direction; the persisted Boolean is never negated and the row owns the single
  activation.
- **PIN**: the R01 compact stacked TV fallback is superseded. TV always uses the board-05 split
  (profile/context/masked slots RIGHT, one keypad LEFT, Back in the RIGHT header) fitted to the
  real usable window; the keypad owns focus only after a real placement signal and has a
  deterministic path from its bottom keys to Back. The confirmation-input regression is addressed
  by the production `PinEntryBuffer` (one buffer per stage, single completion, reset on stage
  change) plus numeric-remote digit delivery; attempt/lockout/cancellation policy is unchanged.
- **Settings**: first entry focuses the selected section row in the RIGHT section column; OK/LEFT
  opens the section and transfers to its first eligible detail action, RIGHT/Back returns to the
  selected section row, and modal closure restores the actual trigger. The separate 4dp selected
  marker and its reserved gap are removed while the accepted selected-row treatment and in-bounds
  focus edge remain. Row glyphs render physically LEFT beside their caption (Logout keeps its
  single glyph and confirmation). SERVICES contains only the real enabled website/subscription and
  support rows; ABOUT owns the app/device/version information and app update, and the Services
  focus chain no longer targets the uncomposed update action. The board-13 combined About
  visualization is superseded by this split.
- **Notification Center**: TV rows adopt board 06's wide row with horizontal actions at physical
  LEFT (left-to-right `مشاهدة الان`, `تعليم كمقروء`, `حذف`, only eligible actions) and one solid
  page background. `NotificationTvFocusGraph` follows the new physical geometry: LEFT/RIGHT
  traverse the action row, UP/DOWN change rows through the same eligible slot with an
  index-clamped fallback, and the existing stable-ID/eligibility/fallback/bulk-header behavior is
  preserved. The new-episode alert stays the accepted interactive bounded horizontal popup.
- **Growth dialogs**: boards 15–17 share one measured horizontal family; copy and the LTR
  domain/phone display are centered inside the RIGHT copy column, the actual QR with its white
  quiet zone is in the LEFT column behind a restrained divider, and the compact Back owns the
  centered bottom footer. The QR budget is derived after header/footer/insets so it can never
  exceed the available height; destination configs, allowlists, custom-QR fallback and direct
  routes are unchanged.

R01 remains recorded as rejected history; this record does not rewrite earlier acceptance
records and does not claim any new visual acceptance.

### 17.6 R03 owner rejection and four scoped corrections (2026-10-13)

The owner reviewed the R02 Android candidate and **REJECTED** four visual scopes: the Notification
Center row composition/icons, the Who-is-Watching logo/group/name-badge spacing, the HULK Services
icon placement, and the subscription/support QR modal composition
(`HULK-REMAINING-PAGES-OWNER-CORRECTIONS-20261013-R03.zip`, SHA-256
`2bc810e657f4b65b9d130306c86def1b41a18ae790bc8fd28091b8b1b45dc2f7`; coordinator review attributed
separately on the VPS). The R03 candidate is under owner review — **PENDING**. Captures remain
OFF. This record supersedes only the conflicting 17.5 wording for these four scopes:

- **Notification Center** (board 06): TV rows are flat full-width list rows with one restrained
  gold separator and content-measured height; the old 14dp rounded outer card, card
  background/border and poster-derived 132dp floor are removed. Bell/unread/title/season-episode/
  time remain grouped at physical RIGHT, horizontal eligible actions remain at physical LEFT
  (`مشاهدة الان` / `تعليم كمقروء` / `حذف`) and now carry their repository vectors (Play,
  MarkEmailRead, DeleteOutline) with the accepted EntryActionButton anatomy (caption RIGHT, 17dp
  glyph LEFT, one 6dp gap); Watch keeps the warm-gold primary treatment. Header Mark-all-read/
  Clear-all gain MarkEmailRead/ClearAll vectors and the approved Back glyph. The R02 horizontal
  focus graph, stable IDs, eligibility fallback, row/slot UP/DOWN navigation and callbacks are
  preserved; popup/other consumers keep shared defaults.
- **Who is Watching** (board 01, solid-black background): TV uses the existing `logoWidthDp`/
  `logoHeightDp` responsive source with usable-height/aspect bounds instead of the generic 68–88dp
  square cap. Item footprints are measured from the actual avatar/Add circles and the complete
  measured Arabic labels, with the adaptive `cardGapDp` between them (no invisible rectangular
  card width). The full name and `الحالي`/`اطفال` badge are separate measured blocks with an
  explicit 10dp/8dp gap and a reserved equal badge row for Add and non-current profiles, so the
  badge sits clearly below `الرئيسي` without clipping. Footer glyphs, callbacks, stable keys,
  MAX_PROFILES, current-profile semantics, safe Back and the phone grid are unchanged.
- **HULK Services** (owner direction): only these two rows use a narrow Services anatomy — the
  globe/support glyph begins at physical RIGHT beside the title/subtitle group, flexible space
  follows, and `اضغط OK` remains the last physical LEFT element. `SettingsMenuRow` defaults are
  unchanged; Logout keeps its physical-LEFT glyph, the separate ABOUT owner, corrected switch
  orientation and all other R02 Settings behavior.
- **Growth QR family** (boards 15–17): one bounded centered horizontal modal — compact QR pane at
  physical LEFT (budget derived after footer/insets, capped compact), narrow warm-gold divider,
  coherent copy pane at physical RIGHT with ALL heading/subtitle/instruction/destination centered
  in that pane; domain/phone keep explicit LTR; compact Back with the local gold caption sits
  centered in the bottom footer and restores its trigger on first press. Real encoder/configured
  destinations/allowlists/fallback and phone adaptive stacking are preserved; sample board QR/
  phone/domain are never reproduced.

R01/R02 remain recorded history; this record does not rewrite earlier decisions and does not claim
visual acceptance of the R03 candidate.

### 17.7 R04 corrections — picker logo, PIN confirmation input, review blockers (2026-10-13)

The owner added two defects to the pending correction packet (TV picker HS logo still too small;
Profile PIN confirmation accepts no digits after the first four) and the independent R03
publication review recorded two broken focus bindings plus two stale Compatibility guards
(`HULK-REMAINING-PAGES-R04-CORRECTIONS-20261013.zip`, SHA-256
`4a6824400b5a3b0f1d213900df78c771537daece4e31731ea0cac8d569cb600d`; attributed reviewer records
kept separately on the VPS). The R04 candidate is under owner review — **PENDING**. Captures
remain OFF. This record scopes only these corrections:

- **Picker TV logo**: both original logo resources have square canvases, so the R03 rectangular
  `logoWidthDp x logoHeightDp` slot height-limited the square drawable. This caller now uses the
  preferred SQUARE side from `logoWidthDp` (106/122/136dp) bounded to the real safe window and the
  space left after the unchanged title/subtitle/circles/footer neighbours. Original drawable,
  aspect, Fit scaling, colours, bytes and the phone caller are unchanged.
- **PIN confirmation input (on-device root cause)**: an isolated non-persistent Compose UI fixture
  reproduced the owner failure on the Mi Box: the confirmation stage rendered, owned keypad focus
  and clickable keys, but presses delivered to the previous stage's state, so the new stage's
  buffer/callback never received digits (and the mismatch error never appeared). The correction
  recreates the keypad subtree per stage (`key(title, resetToken)`), so each stage owns its own
  input and completion path; the buffer/stage/reset lifetime, attempt/lockout, cancellation,
  profile isolation and storage owners are unchanged.
- **Back focus bindings**: the split-TV `EntryBackAction` now binds the existing
  `cancelFocusRequester`, and `PinKey` no longer consumes a directional key when the focus request
  failed; the Growth QR `EntryBackAction` binds the existing `backRequester` in both wide and
  stacked branches. Layout/callbacks/QR centering/encoder/config/allowlists/fallback unchanged.
- **Compatibility guards**: the two stale assertions were updated to the adopted architecture
  (transient stage-scoped `PinEntryBuffer` transient ownership; Settings section-first entry with
  the eligible attached detail path) without deleting, skipping or weakening the security and
  navigation guarantees.

Reviewed on-device workflow coverage (isolated in-memory fixture, Mi Box 4): first four digits
advance once, confirmation begins empty and owns keypad focus, all four digits are accepted via
tap and supported numeric-remote keys, masked slots update, backspace removes exactly one digit,
mismatch stays editable for retry, matching confirmation saves once, cancel never saves, bottom
keypad row reaches the visible Back, direct PinPanel stage change completes both stages, and the
QR Back receives focus and dismisses once. R01–R03 records are preserved; this record supersedes
only the conflicting R03 logo-slot wording and adds the confirmed PIN stage-input cause.

## 18. Owner-directed icon-system R03 candidate (2026-10-16)

The owner authorized Codex to complete the icon package and in-app framed brand fallbacks
from the PR #351 merge, preserving R02 flat gold and increased TV banner spacing.
For this bounded brand scope, historical original-colour/immutable-byte wording is superseded:
HS/wordmark path identity remains; coloured brand fills use theme gold #E6C352, opaque brand
backdrops use #030402. System monochrome/notification masks remain system-tinted.
Adaptive icon padding is independent of in-app mark padding. Framed brand artwork is centered
and aspect-preserving, without launcher Crop, extra graphics scaling or dark Icon tint.
Actual media/channel images, outer frame geometry, semantic state colours, navigation and
PR #351 heart/focus corrections remain unchanged. R03 owner acceptance is PENDING; source
verification and static artwork inspection are not Android runtime or device visual acceptance.
## 19. Owner-adopted NEO 4K neutral-surface standard — Version 5 (2026-11-19)

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

### 19.1 Decision, precedence, and scope

On 2026-11-19 (Asia/Riyadh), the owner rejected the yellow/olive wash on football cards,
football windows and Category Management, identified the existing Home boxed cards as the
accepted visual reference, and approved the five revised NEO 4K design boards ("ممتاز اعتمد").
The owner then specifically extended the concern to other windows and backgrounds, including
the buttons reached through "تغيير المستخدم". V5 is therefore an app-wide **neutral-surface
design standard**, not a football-only color patch.

This section supersedes **only** conflicting ordinary neutral card, window, row, outline and
secondary-action paint in the named migrated scopes. Retain historical evidence and all
non-conflicting sections of this contract. The owner-adopted Movies/Series/Live geometry,
Home boxed-card presentation, navigation, player behavior, focus/input ownership and protected
product contracts are not reopened. Old accepted exceptions remain effective outside the
approved migration scope. V5 is binding for newly created ordinary neutral surfaces and for
confirmed affected existing neutral surface owners when their bounded implementation is
authorized. It is not permission to launch unrelated tasks, recolor the entire app through
a theme override, or change protected product fields.

The five boards in NEO4K-SHARED-UI-V5-APPROVED-DESIGNS.zip are the approved *design* reference:
01_HOME_MATCHES.png, 02_MATCH_CENTER.png, 03_FAVORITE_TEAMS.png, 04_MATCH_DETAILS.png,
05_CATEGORY_MANAGER.png. They establish composition only for the named target surfaces,
not unrelated background pages, real fixtures, names, logo artwork, broadcast rights,
source dimensions or installed runtime results. Example matches/results/channels are
illustrative; keep real assets, Arabic labels, true provider/local data and actual
source-owned geometry. In particular, artwork or copy differences outside the dialog
on board 04 are not an instruction to change the underlying destination.

Owner design-direction acceptance: **ACCEPTED**. Implementation and exact-candidate owner
visual acceptance: **PENDING**, until independently verified and actually reviewed.
Do not turn mockup approval into source, build, device, or release PASS.

### 19.2 One neutral family, one accent identity

Retain the original NEO 4K identity roles in section 2: gold #E6C352, pale focus #FFF0A8,
ivory #FFF9EB, muted copy #B8B3A4, danger #FF746C, onPrimary #100E04. Preserve original logo
resources, typeface, metrics, semantic glyphs and the already accepted primary/committed
controls. Existing Home BoxedCatalogCard and BoxedHistoryCard retain their actual
#10110C body, #12130E footer, idle white 10% border and accepted focus mechanism.

The following are newly specified V5 design targets, chosen explicitly for the approved
matte charcoal direction (not values sampled from camera photos or generated pixels).
Declare these four opaque colors once in the shared theme/component layer, using semantic
names rather than replacing every occurrence of a legacy token.

| V5 role | Exact ARGB / RGB | Use |
| --- | --- | --- |
| card | 0xFF151719 / #151719 | Ordinary content card, football crest backplate/fallback, team tile and match row |
| modal | 0xFF17191C / #17191C | Opaque ordinary dialog/panel body, not the separate dimming scrim |
| control | 0xFF202225 / #202225 | Secondary button, neutral modal row, field/raised control surface |
| stroke | 0xFF383A3D / #383A3D | Quiet ordinary border/divider, not semantic warnings or committed accent |

A single shared source owner for these roles is required. Legacy HulkColors.surface
(#111108), surfaceRaised (#1B1A0E), line (ARGB 0x47E6C352), background and the Material
color scheme retain their old declarations/defaults for protected and non-migrated callers.
Do not globally substitute those tokens, alter gold/color branding, introduce opaque
overlays above content, or tint the shell/Hero with the new palette. Existing shared
helpers such as FocusButton and EntryActionButton use an explicit opt-in with their
unaffected callers unchanged. A new ordinary neutral component must use the V5 roles,
rather than introducing another warm hardcoded near-black or gold-alpha backing.

| State / role | Required V5 treatment |
| --- | --- |
| Normal card/row/modal | Use its role above; opaque neutral fill; subtle 1dp stroke where framed |
| Focused neutral item | Same neutral role fill, one accepted in-bounds pale edge (2dp goldBright or the existing equivalent focus edge); no yellow/olive backing, no size jump |
| Selected/favorite item | Neutral body with persistent existing check/heart/selection marker in gold; separate from transient focus |
| Primary action and committed date/category/filter chip | Preserve existing gold-filled primary/committed controls and their dark caption; do not promote a secondary action or a legacy outlined confirmation to a new full-gold role |
| Secondary button / outline | V5 control fill and neutral stroke where framed; preserve explicitly transparent/semantic accent variants; pale focus edge |
| Disabled/loading | Preserve ineligible input and existing disabled/loading logic; use V5 neutral paint, retaining appropriate alpha/contrast |
| Hidden category | Neutral row, muted name, VisibilityOff; remains reorderable/manageable |
| Moving category | Neutral row with clear gold drag/active indication separate from focus and visibility; no whole-row gold backing |
| Live match | Small red live dot and truthful current status; scores remain governed by hideScores |
| Warning/danger | Preserve real semantic warning/danger glyph, text, action and required prominence; a semantic marker is not the ordinary panel body |

Apply the neutral palette to normal/focused/selected/disabled branches, not only one idle
state. Remove legacy gold-alpha focus/selection wash from neutral rows in the migrated
window while keeping their persistent selected markers, original primary fills and
actual callbacks. Ordinary focus uses the existing adaptive focus visibility policy
and stays inside the same bounds; no new focus stops, extra scaling/translation,
navigation behavior or focus timing. Preserve the actual separate modal scrim and input
exclusion. Preserve existing genuinely semantic red/error/alert treatments.
When an ordinary confirmation's existing action uses only a warm translucent backing,
apply the neutral control body and preserve its real emphasis/semantic accent and role;
do not change that action's meaning or safety.

### 19.3 Football and common Category Management — approved composition

> **Scoped V6 supersession pointer:** migrated V6 catalogs use vertical full-name category lists/drawers and V6 management chrome per section 21; selection-only semantics and manager-only mutation remain.

- FootballHomeCard, FootballHomeTeam and FootballCompetitionMark / FootballCrest:
  maintain the current horizontal adaptive Home rail, stable card identities, widths,
  safe gutters and rail ownership. Read the live width/height expressions (published
  reference at adoption was 302dp TV / 274dp narrow and min height 142dp); do not derive
  dp from the rendered boards. The board authorizes only the card's internal visual
  hierarchy change: a small competition mark and centered real Arabic competition name,
  two larger legible real club crests with Arabic names underneath, central bold score
  or Riyadh kickoff time, and a modest separated footer for the truthful match status
  and verified broadcaster when available. Home team is physical RIGHT and away team
  physical LEFT; preserve score association and LTR digits. Keep the existing adaptive
  text policies; fit the content uniformly within available window constraints, do not
  shrink type or silently truncate names to force a screenshot proportion. Use existing
  measured slots/typography and real assets; any newly necessary card-internal size
  must be explicitly recorded, justified by measured source constraints and reviewed.
  No gradients with gold/green/club colors across the whole card, no stadium artwork.
  A restrained neutral tone difference/section divider is sufficient. If a followed
  team highlight is rendered, use a small persistent gold heart/marker rather than
  a gold-tinted card or persistent focus-looking border.
- HomeFootballSection, FootballEmptyDayCard, FootballFeedStatusCard: preserve current
  Home placement and controls "ادارة فرقي" and "عرض الكل", rail focus/restoration,
  no-data/loading/stale/error distinctions and actual retry/action. Replace the wide
  olive status/empty panel with the same quiet neutral card family. Keep real copy,
  usable compact control slots and current adaptive constraints.
- FootballCenterScreen, FootballCenterRow, FootballDaySelector, FootballFilterSelector:
  preserve the existing shell and match center route, date controls, committed filters,
  league grouping, scoring/clock/state, single row focus and details return. Adopt board 02
  with neutral rows, subtle separators, original colored league/team marks, reliable centered
  score/time and existing left chevron. Only the focused row carries the pale edge.
- FootballTeamManagerDialog, FootballTeamTile: adopt board 03 within the existing adaptive
  modal, search, region filters, "الكل"/"المختارة (n)", lazy grid, fixed action area, actual
  names and selections. Use V5 modal, card tiles and controls. A gold check is the selection
  marker; it survives focus elsewhere. Preserve account/profile ownership, cancel draft,
  save, scroll and back/return focus, with all content and actions reachable.
- FootballMatchDetailsDialog, FootballAlertToggle: adopt board 04 for the existing modal.
  Preserve real league/time/score/status, club crests, "تنبيهات المباراة", "عند بداية المباراة",
  "قبل المباراة بـ 15 دقيقة", actual "حفظ"/"رجوع" callbacks, focus and preferences. Distinguish
  selected checkbox from focus. When the current authorized R04 source has verified broadcaster
  metadata, display the actual name under match info ("القناة الناقلة") and optionally in
  the Home footer; otherwise omit it. Never invent a channel, score, time, logo or mock data,
  and do not change provider/network/offline/notification contracts to obtain it.
- CategoryManagerDialog and LiveCategoryManagerRow: apply board 05 to their shared modal/body/
  row/secondary-control paint for Live, Movies and Series **once** at the real shared owner.
  Preserve section 4.2 header/scope wording, row anatomy, real full names, one focus target,
  independent section/account/profile order and hidden sets, fixed centered "تم", scrolling,
  TV short/long OK and cancel/commit, phone drag/drop/cancel, no selector reorder and
  trigger restoration. Physical names RIGHT; visibility/drag glyphs LEFT. No layout,
  category-order or storage redesign.

### 19.4 Other affected ordinary windows and neutral actions — migration boundary

The owner's further direction includes "تغيير المستخدم", not only football and category
management. Inspect the current *active route*, not an obsolete screen. At the verified
published reference both Activities enter ProfileAwareHulkApp; the rail and Settings
profile-switch action reach ProfilePickerScreen and its ProfilePickerFooter. The actual
"ادارة الملفات" and "خيارات الدخول" buttons use EntryActionButton's warm hardcoded outlined
base. ProfileEntryOptionsPanel uses the legacy surface and control rows use raised/gold
wash. Therefore these are included in V5, even though changing surface globally would not
fix all their hardcoded colors.

Apply V5 palette-only migration to confirmed affected active ordinary modal/panel and secondary
control owners, including the following families. Resolve live local caller/paint first and
record before/after source evidence; naming a family is not permission to change its layout,
business behavior or accepted identity.

- ProfilePickerScreen: ProfilePickerFooter, ProfileEntryOptionsPanel, EntryToggleRow,
  EntryPreferenceRow and old neutral picker/avatar backplates where actually rendered.
  Preserve actual avatars, active badge, "ادارة الملفات", "خيارات الدخول", selection, direct
  entry and profile-switch logic. Neutralize legacy focus backing on the existing
  "تغيير المستخدم" Settings action only where applicable; do not restyle the Settings page.
- Active AdaptiveProfileManagementScreen: AdaptiveProfileEditor, ProfileKindChoice,
  ManagementProfileCard and their ordinary neutral panel/actions. ProfilePinSecurityScreen:
  SecurityActionPanel, PinPanel, PinKey, SecurityButton and the actual parental-code/PIN
  entry callers. Preserve authentication/security, Kids fail-closed, profile isolation,
  state, keypad geometry, digits, focus and all credential/attempt behavior. The old
  ProfileManagementScreen is not a target unless active ownership is separately proven.
- SettingsConfirmationDialog / SettingsDialogAction (actual settings confirmations);
  ordinary GrowthQrDialog / PairingLoginDialog panels and their neutral buttons;
  MovieDownloadPanel / MovieDownloadPanelAction for the ordinary quality/download modal.
  Preserve full copy, actual targets, danger semantics, QR bytes/white quiet zone,
  data/permission actions, preview and adaptive sizes.
- OperationsBlockingCard, OptionalUpdateOverlay, OperationsAnnouncementOverlay and their
  ordinary neutral OperationsActionButton; NewEpisodeAlertOverlay, ordinary
  NotificationActionButton and neutral notice/empty shells where the old paint is
  demonstrably used. Preserve the notification/announcement/update severity and routing,
  dismissal/eligibility/persistence/delivery logic and real content. No backend/config change.
- Other active app-owned ordinary dialogs, confirmation/error/empty panels, and secondary
  buttons on these windows: audit their effective rendered body/row/outline source, including
  explicit old hexadecimal colors and gold-alpha backing (not only colors.surface).
  Migrate matching neutral roles only. Record every audited candidate as MIGRATE,
  ALREADY_NEUTRAL/PRESERVE, INACTIVE or BLOCKED with reason. Unknown/new independently owned
  sections or protected accepted surfaces require explicit further scoping, not a blanket edit.

This is a common paint family, not permission to replace every page's component library.
Do not change the full Login page, the accepted catalog/Continue Watching cards or content
artwork, section navigation/rail/Hero, ordinary category selection strip, notification data
and unread semantics, downloads or Kids content-card composition, player transport or
accepted player-specific More/Resume/Next Episode/time/error/video overlay bodies
and their translucent video treatments. Such surfaces may be inventoried, but no silent
migration of an accepted separately specified appearance follows from V5. If the owner
identifies an affected protected window, scope a later color-only correction to that window.
Keep current section/account/profile state and the entire existing football data/notification
implementation, including the current round's real league/fixture/channel source work.

### 19.5 Acceptance, implementation, and future use

This revision must be integrated into this same canonical file. Do not maintain a competing
old/new design contract, copy a historic full file over newer local decisions, or globally
change theme defaults. Re-check current V4/V5 and local task state; merge the scoped documented
supersession preserving every newer valid owner decision. Reference the approved boards with
their exact hash identities in the task/evidence record.

Use a verified active-source surface inventory before code changes and retain the minimum scoped
diff. Verify normal, focused, selected, disabled, loading/content/empty/error, long Arabic names,
single focus ownership, actual existing callbacks, screen return and adaptive TV/phone/tablet/foldable
constraints where applicable. Shared button opt-in must preserve all unopted caller behavior
and paint. Require no old olive/gold-alpha body fill in migrated *neutral* roles, and no
gold normal border masquerading as focus. Check that the original Home reference-card,
Hero, nav, brand and protected player source expressions remain unchanged.

Use relevant focused/regression tests, complete candidate/source and applicable build evidence
under the live execution/evidence contracts. No new capture, signing, deployment, publishing or
device action follows from this visual approval. Record exact-candidate owner visual review
separately; captures remain OFF unless authorized. For future ordinary neutral windows,
cards, grids and secondary buttons, use section 19 by default and record any explicitly
approved exception; do not reintroduce the old warm surface family.

Status at adoption: design approved, repository implementation/migration, build, device
and exact-candidate visual acceptance pending.


## 20. Unified management dialogs (owner-approved 2026-11-25)

> **Scoped V6 supersession pointer:** for surfaces migrated to Horizon Gold V6, section 21 supersedes conflicting visual geometry/palette/typography/player-control limits below. Unported callers keep these accepted defaults until their own authorized phase. Historical decisions and evidence remain unchanged.

The owner approved the attached two-state management reference and adopted one window family for
Home section management and the Live/Movies/Series category managers. This supersedes only the
manager chrome requirements in section 4.2 for these four dialogs: the long instruction paragraphs
and the bottom `تم` footer are removed. Persistence, state ownership, toggling, ordering, hidden
states and focus semantics are unchanged.

### 20.1 Window composition

- Fixed centered header: management glyph `Icons.Rounded.Tune` **physically LEFT of** the title
  `ادارة الرئيسية` / `ادارة الفئات`; pin the inner glyph/title order to LTR so inherited RTL
  cannot mirror it; close X at the physical LEFT (`AbsoluteAlignment.CenterLeft`).
  **No** window carries a scope/subtitle line (owner R03): the section-name line is dropped from the
  Home manager and from the Live/Movies/Series category managers, not blanked, and the freed space
  moves into the header's bottom gap so the title block stays intentional.
- One independently scrolling list between the fixed header and the fixed hint bar. The user never
  has to scroll to a final row to save or exit; the header/footer stay reachable within safe window
  bounds at TV, phone, tablet and foldable constraints.
- No bottom `تم`; no long instructional paragraphs. The X closes in normal mode. During an
  unfinished draft move the X cancels the draft and keeps the window open; it never commits or
  bypasses cancellation. BACK in normal mode closes immediately, retaining committed changes.
- Use `NeoNeutralSurfaces.modal` for the window, `.card` for rows, `.control` for moving rows and
  keycaps, `.stroke` for ordinary borders. Preserve the accepted typography, gold identity and
  in-bounds focus edge. Do not reproduce mockup glow, gradients or olive/yellow row backing.

### 20.2 Row anatomy and icons

Physical RTL row: section icon at the far RIGHT (Home rows only), section/category name immediately
to its left, visibility eye on the LEFT, reorder handle at the far LEFT. Do not mirror these
positions. Hidden rows keep muted name/icon and VisibilityOff; they remain manageable and
reorderable. Visibility and reorder icons keep their established state colors; the section icon
uses the existing sidebar foreground role (muted when hidden). Complete provider category names may
wrap; do not silently truncate them. Live/Movies/Series rows use no invented provider-category
icons.

Home section icons are matched by stable registry key, never by row index or label:

| Key | Icon |
| --- | --- |
| `continue` | `Icons.Rounded.PlayArrow` |
| `favorite-live` | `Icons.Rounded.LiveTv` |
| `favorite-vod` | `Icons.Rounded.Favorite` |
| `new-episodes` | `Icons.Rounded.Tv` |
| `recent-movies` | `Icons.Rounded.Movie` |
| `recent-series` | `Icons.Rounded.Tv` |
| `because-watched` | `Icons.Rounded.Schedule` |
| `recommended` | `Icons.Rounded.VideoLibrary` |
| `popular-live` | `Icons.Rounded.LiveTv` |
| `top-movies` | `Icons.Rounded.Star` |
| `top-series` | `Icons.Rounded.Star` |
| `downloads` | `Icons.Rounded.Download` |

### 20.3 Fixed remote and touch hints

TV, physical RIGHT→LEFT, normal mode: `اظهار / اخفاء : [OK]`; `ترتيب : مطولا [OK]`;
`حفظ وخروج : [BACK]`. Reorder mode: `حفظ : [OK]`; `تحريك : [↑ ↓]`; `الغاء : [BACK]`. Square
brackets denote outlined keycaps, not literal characters.

Physical order inside a group, left to right: the outlined keycap, the optional `مطولا` qualifier,
the colon, then the Arabic action label — pin that inner order to LTR so the inherited RTL direction
cannot move the keycap to the right of its label. Reading right-to-left therefore gives
`label : qualifier [KEY]`.

`OK`, `BACK` and the arrows key share one outlined keycap treatment: `RoundedCornerShape(5.dp)`,
1dp `NeoNeutralSurfaces.stroke` border on a `NeoNeutralSurfaces.control` fill, 10sp bold
`goldBright` caption, 5dp horizontal padding, content-driven width. Keycaps are passive indicators:
they are never clickable and never take focus. **The R04 back-arrow treatment is superseded — do not
draw an arrow for BACK.**

The strip is one shared component (`RemoteHintStrip`) used by the four management dialogs **and**
the Live channel browser: one integrated line of 10sp / 14sp Medium labels under a 1dp
`NeoNeutralSurfaces.stroke` rule, groups separated by a 12dp hairline with 8dp padding, label tokens
in `textMuted`. The single-row layout is chosen only when the **measured** groups and separators fit
the available width; a fixed dp breakpoint is not valid because the required width depends on the
active font scale and on each window's wording (management measures 308dp and the browser 357dp at
font scale 1.0). When the row does not fit, the groups stack into centred lines; never silently
truncate, shrink or clip the hints.

Browser content, physically right to left: `اختيار القناة : [OK]`,
`اضافة او ازالة من المفضلة : مطولا [OK]`, `اغلاق : [BACK]`. Short OK toggles
once; long OK enters the draft without toggling; BACK while moving cancels only that draft and
returns to normal; OK commits once. Consume complete key sequences to prevent duplicate actions.
The moving row keeps its stable identity, focus, neutral body, gold movement edge and gold
directional indicators where movement is available, without changing row geometry or clipping
adjacent rows.

Phone/tablet: ordinary tap toggles, long press starts the drag, edge auto-scroll follows laid-out
rows, an unconsumed drop commits once, and cancellation/disposal discards the draft. Replace the
remote key hints with touch-specific hints; the X closes/cancels as above.

Status at adoption: design ACCEPTED; R02 physical-order and hint-typography corrections applied;
R03 subtitle removal in all four headers and shared hint strip applied; R04 extended the strip to the Live channel browser; R05 replaced the plain key text and back arrow with outlined OK/BACK keycaps; implementation, build, device and
exact-candidate owner visual acceptance PENDING.


## 21. Horizon Gold V6 adoption (owner-approved 2026-12-23)

### 21.1 Identity, binding and precedence

For every in-scope V6 UI task, identify the [screen states](astra-v6/states.md) and device
mode in the task packet. Open the [offline Astra prototype](astra-v6/Astra-V6-layout.html)
at those states before implementation and review. Record the state IDs, observed differences
and explicit owner overrides. If the reference cannot be rendered, report that limitation.
Builds and test counts alone cannot establish visual parity. Existing capture and acceptance
authority still applies.

The [public layout edition](astra-v6/README.md) replaces only five demonstration images
with neutral surfaces. Use the original freeze for artwork and crop decisions. The digest
below identifies the original archive, not the public HTML.

This section records scoped adoption of the owner-approved Horizon Gold V6 design freeze:

- Freeze archive: `NEO4K-HORIZON-GOLD-V6-FINAL.zip` (29,173,569 bytes), SHA-256
  `b200e17b389d6a6d889122e597db189ee5802a6d6a1feb2849a539771cc3ef36`.
- Pinned source baseline: `azoozrm/-HULK-SA-Android` branch
  `phase-3-v0.9.3.0-adaptive-foundation`, HEAD
  `148fc98f988817968b0ca35d8e16b2ce32bcb782`.
- Contract binding hashes (SHA-256): `DESIGN-CONTRACT-V6.md`
  `84edac91a74ce64305d8edb23cc96bbdc9acaaa91cb4971ecbbdac34635c9581`;
  `ADAPTIVE.md` `47e7769276094afc86201e9c306d7a18f05ab8dffe0c2dfbe758b9164f003776`;
  `COMPONENTS.md` `05883f4963095c3758668917f49f62973abe15f38ed47e0e0be44feb3da6eb9d`;
  `PLAYBACK.md` `426bf72c06c46a33a9a6e7d02f2773c6a6067f65c3ada97f3957a040e7f632b0`;
  `SCREENS.md` `6c74a57ae9c57a660effe1cff166e627fc9cbd960bcdfb5df6fe019d868ad697`;
  `design/tokens.json` `3be449d12f821320e203d872c7d47b0d919930dc5f95befee6eb2eb9df99e42d`.

Binding order for migrated visual implementation: explicit owner decisions, the V6 contract and
its annexes, approved layout references, then compatible V5 details. Live governance, execution,
evidence and physical contracts are unchanged. Sections 1–20 remain historical accepted records;
this section supersedes only conflicting visual/interaction provisions on surfaces explicitly
migrated in an authorized V6 phase. Unported screens and shared callers keep accepted defaults
through opt-in parameters until their own phase.

### 21.2 Owner decisions

1. Horizon Gold black-and-gold identity with matte near-black environment and one gold action accent;
   NEO 4K brand, official application ID/signing/data/endpoints untouched.
2. Vertical categories: Movies, Series and Live use vertical full-name category lists/drawers; no
   horizontal category strip in V6 presentation; only managers mutate order or visibility.
3. Dedicated adaptive device layouts driven by actual window constraints, safe insets, posture and
   input modality (44 named windows × 4 native text scales baseline), not diagonal/model heuristics.
4. Movies keep five transport controls: More, rewind, pause/play, fast, favorites.
5. Series uses seven direct controls: More, Previous Episode, rewind 10 s, pause/play, fast 10 s,
   Next Episode, Favorites (exact physical left→right order); this supersedes every legacy
   five-control Series limit, helper and test assumption.
6. Live uses seven dedicated controls: More, last channel, next channel, pause/play, previous
   channel, favorites, channel list; distinct from Series; scheduler/generation ownership preserved.
7. Matches is excluded from V6 presentation: omit entry points and routes; no authority to delete
   underlying code, data, football infrastructure or ordinary provider channel categories.
8. Existing functional and persistence ownership is preserved: ViewModel, repositories, stores,
   profile isolation/Kids/PIN/security, downloads/scheduler/storage/service, notifications/operations,
   login classification, player request/session/resume/error ownership and protected behavior remain
   with existing source owners.

### 21.3 Tokens and typography

Exact V6 token roles (immutable semantic roles; legacy `HulkColors` defaults remain for unported
callers): canvas `#0E0E0E`; underlay `#0B0B0B`; sheet `#1D1D1C`; raised `#222220`; end `#1B1B1A`;
rule `#FFFFFF17`; utility `#FFFFFF0E`; action/persistent/progress `#E6C352`; onAction `#161307`;
remote focus `#FFF0A8`; inner keyline `#130F09BA` (ARGB `0xBA130F09`); text `#FAF5E7`; label
`#DFDACE`; secondary `#C0BAAE`; hint `#A09D92`; negative `#FF837E`; tint `#E6C35219`; focus fill
`#FFFFFF0D`; selected+focus fill `#E6C3522B`; video `#050505`; toast `#242423`. Sheet gradient uses
140° `#222220` → `#1B1B1A` at 74% with flat `#1D1D1C` fallback on constrained hardware.

Typography binds Manrope (Latin) + Alexandria (Arabic) static 400/500/600/700/800 and Aref Ruqaa
700 only for short Arabic display titles; longer, mixed-script or missing-art titles use the
legible sans family and remaining scripts fall back to the system family. Round intermediate weights
to nearest supplied weight, ties upward. Android applies platform font scaling once (never multiply
sp by F again); preserve Arabic marks and metrics; no negative tracking or transforms on user text.
LTR numbers, provider runs and terminal HD/4K suffixes are wrapped in bidi isolates while the
immutable canonical provider name survives unchanged. Existing IBM Plex fonts remain for unported
callers until their phase.

### 21.4 Focus, selection and motion

V6 focus is drawn inside existing control bounds: outer pale edge `#FFF0A8` width `0.195 U`
(snapped to physical px, minimum 3 physical px and minimum 2 dp on Android TV), immediately
followed inward by the dark separator `#130F09BA` at 1.5 dp, then content/fill. The pale edge is
never directly adjacent to `#E6C352` (contrast 1.49:1 is insufficient). Shape follows pill/circle/
rounded rect; no scale, layout growth or clipping. Persistent selection remains distinct and
persists after focus leaves: selected+focused keeps the selection marker and `#E6C3522B` fill plus
the inset edge; normal focus fill is `#FFFFFF0D` (category focus tint `#252525`); primary actions
stay solid gold `#E6C352` with `#161307` content. Pressed ink compresses to 0.978 for the press
interval without changing hit bounds; disabled content opacity is 38% with geometry retained.
Motion: route 270 ms, dialog 230 ms, side sheet 210 ms, compact sheet 190 ms, cover 300 ms, ease-out
`(0, 0, 0.58, 1)`; reduced motion/disabled animations collapse to instantaneous (0 ms). Legacy
`goldFocusEdge`/`FocusButton` defaults stay unchanged for unported callers; V6 behavior is opt-in.

### 21.5 Adaptive and window/posture contract

Measure usable W/H from current Activity window constraints in dp after consuming safeDrawing,
caption bars, cutouts, waterfall and gesture margins once, unioning IME bottom with system bottom by
taking the larger inset. Decorative/video surfaces may draw edge to edge; interactive content stays
safe. Design unit `U`: compact touch `clamp(min(W,H)/26, 12.9, 15.2)`; larger touch
`clamp(W/73, 13.3, 17)`; TV `clamp(min(W/90,H/47), 11, 46)`. Role `X U` is `X×U dp` geometry or
`X×U sp` before platform scaling. Preserve 600/840 width classes, height rules (H<500 short, 500–539
medium-compressed, H≤360 split), 320–359/360–375/376–459/460–599/600–719/720–839/840–1059/≥1060
breakpoints, grid formulas with column decrement before art resize, 1440 dp editorial cap for ordinary
touch sections, TV policy (TV stays TV even with mouse), and state retention across fold/rotation/
resize/IME/process recreation by stable IDs. Split only on actual separating or occluding display
features, translate bounds locally, remove actual feature bounds plus 12 dp clearance each side and
measure panes independently; never split control glyphs or focus rings; missing posture metadata
uses the continuous safe viewport. The isolated `androidx.window:window:1.5.1` adapter supplies real
WindowLayoutInfo features; failure/absence falls back safely.

#### 21.5.1 Adaptive acceptance

For each screen and its dialogs, map the applicable Astra state and owner exceptions to
the layout and input path expected for the **usable window**. Preserve §21.8, protected
callers and approved type sizes. Adapt columns, panes, drawers and scrolling at the
existing thresholds. Never shrink the entire UI or copy a TV column count onto touch.

At section review, cover each supported family for every screen in scope. Exercise every
distinct layout branch with representative production UI cases. Include the applicable
states that could change the result, including loading, empty, error and populated content.

| Family | What to exercise |
| --- | --- |
| Phone | Narrow portrait and short landscape, rotation, cutouts and keyboard. Reach each action by touch, including after a multiline error. |
| Tablet | Portrait, landscape and a resized or split window. Check pane and grid transitions, readable widths and access to actions. |
| Foldable | Cover, open, book and tabletop. Check unequal usable panes, hinge clearance and continuity of selection across posture changes. |
| TV | Compact logical window and relevant 720p, 1080p and 4K layouts. Check safe edges, full focus bounds, D-pad, OK and BACK without touch. Distinguish logical size, render pixels and physical output. |

Probe immediately below, at and above affected breakpoints in the policy tests. Exercise
both resulting layouts in Compose. Include RTL, long mixed text and applicable native
font scales (100%, 125%, 150%, 200%). Check the complete text, action and focus outline
against safe bounds. Reject unintended clipping, overlap, truncation and unreachable actions.
Record initial visibility separately from visibility after intended scrolling. On return,
check stable identity and the required viewport at unchanged geometry. After a resize,
check continuity and safe reflow under the new constraints.

Use [prompt §2.4](../../android-engineering-lab/DEEPSEEK-PROMPT-CONTRACT.md#24-adaptive-ui-scope)
to bound routine checks and [evidence §2.1](../../android-engineering-lab/DEEPSEEK-EVIDENCE-CONTRACT.md#21-adaptive-ui-coverage)
to reconcile the section. The original §21.1 archive defines the wider release matrix in
`engineering/windows.csv`, `engineering/android-matrix.csv` and `engineering/ANDROID-GATES.md`.
Its 319 states × 44 window profiles × four font scales describe baseline cases. Preserve
all applicable release requirements and separately authorized physical qualification.
A design reference or a representative section check cannot certify release coverage.

### 21.6 Components, shell and section bindings

C01 header/utility group, C02 four-target bottom bar/menu, C03 primary/secondary actions, C04 feature,
C05 poster card, C06 rails, C07 category/browser/manager, C08 channel/preview, C09 detail/episode,
C10 sheet/dialog, C11 form/search, C12 profile/PIN, C13 downloads, C14 settings/notifications, C15
notice, C16 loading/empty/recovery, C17 player follow `COMPONENTS.md` and `SCREENS.md`.

r04 owner addenda (recorded 2026-12-24): (1) The earlier TV-only batch scope is superseded; the
Astra V6 direction applies to TV, Phone, Tablet and Foldable across Home, Movies, Series and affected
shared components/overlays, with Home's hero full usable width and Continue Watching as an independent
rail below on every family; separating folds use safe content pane(s), captures use the actual Android
implementation via Compose UI snapshots or authorized isolated emulator, fixtures live only in test
code, and capture/test packages stay off owner devices. (2) Home's provider genre line is replaced by
the measured selection label (Movie `— مختارات NEO 4K · فيلم`, Series `— مختارات NEO 4K · مسلسل`, gold
on `مختارات NEO 4K`, secondary on type, LTR isolate `NEO 4K`); one shared display-only title formatter
strips complete leading provider tags in Home hero, VOD cards and Continue Watching while preserving
internal/unknown/empty fallback and canonical titles/IDs/search/history/favorites; one clean quality
badge stays in the info row when metadata supplies it.

Persistent shell: header physically right-anchored in Arabic with fitted mark; primary destinations
in reading order الرئيسية، البث المباشر، الأفلام، المسلسلات with active gold ink + separate underline
(focus never navigates/clears selection) and rightmost target returning Home; stable source-gated
utilities for Search, Favorites, Downloads, notifications, settings and profiles. Phone portrait uses
a four-target bottom bar ordered from physical right; short landscape relocates navigation into the
compact header; never duplicate the old rail alongside new navigation. Existing route keys, callbacks,
selection intent, navigation memory and focus ownership remain authoritative.

Cards reserve exactly two title lines (`minLines = maxLines = 2`, line height 1.62, 3.24 em block,
ellipsis only after line two), metadata slot ≥1.59 em aligned per row, missing metadata stays blank,
and merged card semantics expose the complete canonical name. One shared display-only title formatter
is used by the Home hero, VOD cards and Continue Watching: it strips only complete leading provider
tags (`4K-AR:`, `4K-EN:`, `8K-AR:`, `8K:`, `AR:`, `HD:`, `FHD:`, `UHD:`, `4K:`, and the frozen list)
while preserving internal punctuation/colons, unknown prefixes, case-only differences and terminal
quality tokens such as `… 4K`; if stripping would leave an empty title the original string is shown.
Canonical titles, IDs, search, history and favorites are never rewritten. When VOD metadata supplies
a quality value, exactly one clean quality badge stays in the card info row and never duplicates on
the artwork. On TV, the C05 footer title, metadata and quality badge are inset on both physical
edges and at the lower corners by the measured focus stroke plus dark inner keyline (including
measured rounded-corner clearance), with identical footer geometry in normal and focused states,
69:100 artwork and the same two-line title contract. Categories and manager rows use natural
multi-line full names with fixed
indicator/visibility columns; no artificial maxLines or ellipsis. V6 category/manager dialogs are
right-anchored V6 sheets: width `31 U` (full available width with gutter on phone), title right,
circular close left, row order grip → two-digit position → full name → visibility/eye; TV hints
`BACK خروج`, `OK مطولا ترتيب`, `OK إخفاء أو إظهار` and touch hint
`لمسة للإخفاء أو الإظهار · اضغط مطولًا واسحب لتغيير الترتيب`.

Home (P04, r04 owner decisions recorded 2026-12-24): the feature hero uses the full usable content
width with grouped CTA/heart/info on TV, Phone, Tablet and Foldable; Continue Watching is an independent
rail below the hero on every family instead of the earlier 2.27:1 TV/wide side lane. The old provider
genre line is replaced by one measured selection label: Movie `— مختارات NEO 4K · فيلم`, Series
`— مختارات NEO 4K · مسلسل` (gold on `مختارات NEO 4K`, secondary on the type, with `NEO 4K` in an LTR
isolate). Every layout fallback keeps the fixed visual order label, title, facts, then actions:
the measured editorial label stays above the hero title, facts follow the title and actions stay
last, while the hero remains full safe width and Continue Watching stays its own row below it.
No synopsis; preserve HomeContentSnapshot settling, fetch, removal/focus, favorites and
progress ownership; missing feature/history/partial load/offline/renewal states keep unrelated focus
stable. Management and refresh actions live outside the artwork. On a separating fold, Home renders
the primary safe pane (feature + rails) with a quiet contextual companion surface in the other pane;
tabletop renders contextual art/mark above and interactive content below.

Catalogues (P03a Movies, P03b Series): vertical full-name categories/drawer, no horizontal strip;
category selection changes the result set once; TV Left enters the grid, Right/Back restores exact
category; manager-only mutation (short OK toggle, long OK draft move, arrows move, OK commit once,
Back cancels draft leaving manager open, next Back closes; touch hold-drag/drop/cancel semantics) with
existing per-section/per-profile persistence stores preserved.

Player transport (later P11 implementation; recorded here for adoption): physical left→right always;
Movie five, Series seven direct incl. Previous/Next Episode, Live seven distinct; touch targets
48×48 dp, 2 dp gaps, 6/5 dp tray padding, Movie 260 dp single-row, Series/Live 376 dp single-row
else 4+3, `<224 dp` vertical 3+2 / 3+2+2 fallback, Movie 224–259 dp remains D-01 pending decision.
Preserve R25–R28, physical LTR timeline, modal ownership and player policies. P01 delivers only shared
edge/layout primitives; P11 behavior is unchanged in Batch 1.

r04g owner physical-review corrections (recorded 2026-12-25; LOCAL_ROUND owner stage 2, PR #393
MERGE HOLD, signed owner-test 74 / 1.0.4 installation PASS on MIBOX4, owner visual/behavior
acceptance PENDING): exactly eight owner decisions are recorded and supersede only conflicting
earlier provisions:

1. TV hero scroll-back clipping: on D-pad focus returning from lower Home content into the hero
   or the persistent Home header, the actual Home LazyColumn state is restored to absolute top
   (`firstVisibleItemIndex = 0`, offset `0`) via a coordinated non-animated `scrollToItem(0, 0)`
   with ownership checks, no scroll/focus loops, preserved focused hero action, preserved
   horizontal row positions and details/playback restoration, no effect on other screens or
   ordinary touch scroll, and safe handling of an absent hero.
2. Hero pagination indicator: the production `home-hero-pagination` component keeps its
   established per-family placement (bottom-left on TV/Tablet/Fold/phone-landscape, bottom-center
   on phone portrait), clears the rounded hero corner-clipping region with measured horizontal and
   vertical safe insets, replaces harsh dots/outlines with evenly spaced calm translucent neutral
   circular dots and one short rounded gold active pill, animates width, colour and alpha
   smoothly with a fixed-height, constant-total-width group, and adds no continuous animation.
3. Numeric notification badge: the production shell-header bell replaces its small dot with the
   actual `unreadNotificationCount` numeric badge rendered in the unclipped outer button layer at
   the physical upper-right of the bell while the circular surface stays independently clipped;
   zero hides the badge, positive counts show readable digits (`999+` compact fallback above 999),
   sizing adapts to the design unit and platform font scale and stays inside the outer button/header
   bounds; accessibility state and the single coherent bell focus/click target remain intact.
4. Home actions in the shell header: the two bottom Home buttons (`تخصيص الرئيسية`,
   `تحديث المحتويات`) are removed and their existing actions move into the Home-context header
   utility group as circular icon-only controls using the existing arrange/tune and repeat/refresh
   header resources and styling; wide layouts keep both inline beside existing utility icons,
   compact layouts use the measured adaptive overflow, and the old unconditional overflow
   `تحديث المحتويات` duplicate is removed so refresh has one command/callback. Existing
   `openHomeSectionManager`, `onRefresh`, loading/availability/duplicate guards, dialog ownership,
   focus restoration to the new header trigger and accessibility labels are preserved.
5. Continue Watching original cards: the permanent original-card exception is extended to
   Continue Watching. Home Continue Watching reuses the exact pre-V6 `BoxedHistoryCard`
   implementation, adaptive width, square artwork/crop, background/borders/radii, spacing,
   original typography/metadata and progress/time presentation from the pinned reference, with
   display-only title cleaning, no visible `×` control, no invisible removal focus target,
   preserved remote long-OK/touch long-press removal, confirmation/focus handoff, history/resume
   behaviour and the independent horizontal row beneath the full-width hero. This supersedes
   conflicting earlier V6 Continue Watching card statements; Movie, Series and Live channel cards
   stay as already restored.
6. Home row navigation arrows: the visible circular previous/next arrow controls are removed from
   all Home section heading rows (Favorites, Continue Watching, recommended channels and every
   other Home shelf), together with their reserved spacing, focus targets and obsolete navigation
   references; native horizontal D-pad navigation, touch scrolling, focus restoration and row
   state remain.
7. Continue Watching tune icon: the circular sliders/tune action beside `متابعة المشاهدة` is
   removed with its reserved spacing and focus target; the section title and its decorative clock
   icon remain, and customization stays available only through the new header action in item 4.
8. Display-only title cleaning expansion: the centralized presentation formatter uses an explicit
   provider-token grammar/controlled allowlist containing `AR-KH`, `IN-PI`, `AR-TR-S`, `AR-DUB`,
   `AR-EG`, `SH`, `4K-AR`, `AR`, `8K`, `HD`, `4K` and all previously supported valid technical
   tags (`4K-EN`, `4K-FR`, `4K-TR`, `4K-ES`, `8K-AR`, `8K-EN`, `EN`, `FR`, `TR`, `FHD`, `UHD`),
   tolerating reasonable surrounding horizontal whitespace and repeated recognized leading tags.
   It never strips unknown uppercase words/arbitrary text before a colon, preserves internal
   punctuation/colons and natural titles, retains the original display fallback when cleaning
   leaves an empty title, preserves separate quality badges, and applies consistently to hero, VOD
   cards, Recent and Continue Watching without mutating raw provider data, stored titles, IDs,
   search, sorting, database records, category names, stream URLs or playback identity.

r04g implementation and behavioral/visual evidence is recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04g/`; owner visual acceptance remains PENDING.

r04h owner physical-review corrections (recorded 2026-12-26; LOCAL_ROUND owner stage 3, PR #393
MERGE HOLD, signed owner-test 75 / 1.0.4 tested on MIBOX4, all eight accepted r04g decisions
preserved): exactly five additional mandatory corrections are recorded, superseding only
conflicting provisions:

1. Notification badge visual refinement: the production header numeric badge keeps the actual
   unread count, 0 hidden, 999+ compact fallback, upper-right anchor as an unclipped sibling of
   the circular bell surface, adaptive design-unit/font-scale sizing, accessibility state and
   notification actions, while using background `#DC2626`, text `#FFFFFF` and Bold weight. Its
   clean 1.5dp separating cutout is painted from the actual surrounding header background
   (`v6.underlay`; the overflow sheet uses `v6.sheet`) and is reserved in the badge metrics so it
   never consumes the digit area or clips multi-digit/999+ labels. Shared bell/button geometry
   and all notification behavior are unchanged.
2. Eliminate TV hero vertical bounce: the causal sequence is the leanback Compose
   `PivotBringIntoViewSpec` pivoting every newly focused hero action toward 30% of the vertical
   viewport combined with the published per-focus upper-region revision reset. Home focus now
   uses region-entry ownership (`HomeFocusRegion`: header and hero share the upper region);
   `markHomeFeedUpperFocused` requests the 0/0 top restoration only on entry into the
   upper region from lower/outside content, never on hero-action-to-hero-action or
   header-neighbor-to-neighbor focus changes. The Home vertical feed provides a scoped minimal
   reveal `HomeFeedBringIntoViewSpec` so an already-visible focused hero action receives zero
   vertical scroll while offscreen/partially visible content still reveals normally. Lower Home
   content → hero or header still restores `firstVisibleItemIndex = 0` and
   `firstVisibleItemScrollOffset = 0` through the actual LazyListState; BringIntoView is not
   globally disabled, no arbitrary delay or per-frame scroll forcing is added, and ordinary
   scrolling/focus restoration is preserved.
3. Full-width Home horizontal rows: the Home LazyColumn no longer applies its horizontal gutter
   as a clipping parent padding; it spans the full safe usable pane width and applies the
   measured gutter independently to hero, headings, messages, notices, management and all
   non-row content. Every Home horizontal shelf (Favorites/Live favorites, Continue Watching,
   Movies, Series, Episodes, recommendations, featured Live and active Downloads) renders its
   LazyRow at full pane width and transfers the gutter into row `contentPadding` as
   `homeRowContentPaddingDp(gutter) = gutter + 5dp`, preserving the existing 14dp TV / 10dp touch
   card spacing, vertical 7dp/5dp breathing room and the original accepted card dimensions and
   aspect ratios. First and last cards align at the measured gutter when their ends are reached,
   middle cards scroll to the physical viewport edges without artificial internal cut boundaries,
   and each row uses a scoped minimal-reveal `HomeRowBringIntoViewSpec` with the measured gutter
   as safe overscan margin so focused cards and complete focus rings reveal without pivot jumps,
   oscillation or resets. RTL physical left/right direction, row memory, return focus, touch
   scrolling and foldable safe-pane bounds remain preserved.
4. Compact TV Home Section Manager: the TV-only Home manager panel replaces the previous
   `preferredWidth = (v6Metrics.unitDp * 31f).dp` and
   `dialogHeight = maxHeight.coerceAtLeast(200.dp)` with an adaptive width
   `(usableWidthDp * 0.28f).coerceIn(unitDp * 18f, unitDp * 26f)` capped by the available safe
   width (always smaller than 31 U), a measured top/bottom clearance equal to the actual TV
   shell header height (mark height plus twice the max of design/safe vertical header padding)
   plus 0.5 U breathing gap, and a panel height bounded by `heightIn(max = remainingSafeHeight)`
   that wraps its measured header, row list and footer and uses a scrollable
   `weight(1f, fill = false).wrapContentHeight()` LazyColumn for long lists/enlarged text. The
   panel remains CenterRight/vertically balanced below the header, preserves title/close/footer
   accessibility, focused-row reveal, long-OK reorder, arrows, OK commit, BACK cancellation,
   order/visibility persistence and focus return to the header trigger. Phone, tablet and
   foldable dialog dimensions/layouts remain unchanged, and no other management dialog or shared
   default is modified.
5. Unified outlined header icon system: the eight Home header utilities
   (search, favorites, downloads, notifications, settings, account, Home customization and
   content refresh) use dedicated header-only outlined vectors
   `v6_header_ic_{search,favorites,downloads,notes,settings,profiles,arrange,repeat}` carrying
   only the legitimate outline geometry; all seven decorative `fillAlpha="0.2"` interior fill
   paths are removed while original shared `v6_ic_*` resources stay untouched for unrelated
   hero/catalog/category/player surfaces. Optical sizing, 24dp/256 viewport, stroke weight and
   circular button geometry are preserved; normal inactive header border is substantially
   softened from the shared `v6.rule` gray to a restrained white 3.5% hairline while remaining
   visible over the dark canvas; selected state uses the clean Horizon Gold outline with a
   subtle gold hairline; focused state keeps the approved inner pale focus edge and dark
   separating keyline with no competing double ring. Utility order, callbacks, accessibility,
   touch targets, numeric badge and adaptive overflow/phone-specific compact header remain
   intact.

r04h implementation, causal per-frame evidence, four-device visual coverage and regression tests
are recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04h/`; owner visual acceptance
remains PENDING.

r04i owner physical-review corrections (recorded 2026-12-26; LOCAL_ROUND owner stage 4, PR #393
MERGE HOLD, all accepted r04g/r04h behavior preserved; final Batch 1 acceptance remains PENDING).
These clauses supersede only conflicting provisions:

1. Lower TV Home vertical focus reveal: on every settled UP/DOWN D-pad focus transition in a lower
   Home row, the focused row's own heading, heading gap and complete painted card/focus bounds stay
   fully visible between the fixed header and the safe bottom viewport with measured above/below
   clearance, and the last row retains sufficient end-of-list clearance. The reveal distance is
   computed from the measured row item (heading + gap + complete row/card bounds), the real
   `LazyListState` viewport bounds, the measured inset pale focus edge plus dark keyline and a
   bounded design-unit breathing gap (`homeTvRowRevealMarginDp`, `homeTvRowRevealCorrection`,
   `homeTvEndOfListClearanceDp`). Already-safe content receives zero correction; shorter cards,
   forced row centering, global margins, arbitrary delays and scroll/focus loops are not used.
   The existing hero/header upper-region same-region ownership, 0/0 return restoration, hero
   horizontal 0.0px vertical drift, full-width rows, `HomeRowBringIntoViewSpec`, section manager
   geometry/behavior and row focus memory/return ownership remain intact.
2. Header utility physical order: from primary tabs (right) toward far physical left the Home
   utilities are exactly: Search `بحث`, Favorites `المفضلة`, Downloads `التنزيلات` (source-gated
   by `downloadsEnabled`), Notifications `تنبيهات` (numeric badge intact), Refresh
   `تحديث المحتويات`, Customize Home `تخصيص الرئيسية`, Settings `الاعدادات`, Account `حساب`.
   Refresh and Customize remain Home-only; non-Home screens retain exactly the six utilities with
   Account at far physical left. Portrait phone keeps Search, Notifications and More; narrow/short
   windows keep Search and More; relative utility order inside overflow sheets matches the same
   physical order. Focus alone never activates an action; disabled downloads is omitted; callbacks
   and focus restoration after closing customization or overflow remain preserved.
3. Compact Continue Watching reflow: compact phone/foldable-cover `BoxedHistoryCard` and shared
   `RecentTimeRow` reflow instead of clipping: complete elapsed and total LTR values
   (`21:30 /` + `2:08:00` line split when required, never `21:30 / 2`), physical-left clock,
   complete season/episode identity (`الموسم 2 • الحلقة 5` wrapping instead of losing the episode
   number) and progress remain visible without reducing typography or inventing data. Single-line
   widths retain the accepted composition. Original card chrome, long-press removal, resume
   behavior, absent visible × and unrelated episode callers are unchanged.
4. Home hero and button polish: group artwork prefers a suitable available landscape source over a
   portrait fallback; landscape uses balanced centered Crop alignment and portrait-only fallback is
   shown complete with Fit on the physical left over the dark underlay (superseding earlier
   "never a contained poster" wording only for this portrait-only fallback) so artwork is not
   distorted or unnecessarily face-cropped; missing artwork keeps the brand fallback. The hero
   frame uses the subtle V6 rule border and a smoother multi-stop text-side and vertical gradient;
   the editorial eyebrow gap closes to 2dp while retaining the fixed two-line title slot, facts and
   action anchors. `عرض الحلقات` and `شاهد الان` share one pill corner treatment, the gold primary
   action uses darkened `#0A0803` content for stronger contrast, inactive info/favorite circular
   outlines soften to 12% white, and the gold remote focus edge remains distinct. Full-width hero,
   independent Continue Watching below, `مختارات NEO 4K` selection label, metadata, quality badge,
   pagination dots, original IBM Plex Sans Arabic typography and sizes remain.
5. Catalog card parity: the accepted original Home movie/series `MoviesCatalogBoxedCard` and
   `SeriesCatalogBoxedCard` sizing and expressions are reused by both catalog grids. Movie/Series
   TV column counts are derived from the accepted `homeBoxedCardWidth` and the measured available
   grid width after the category pane, padding, gaps and focus safety through
   `v6TvCatalogColumnCountForPreferredCardWidth`; 1280×720 resolves four columns (~220dp cells vs
   ~199dp Home) instead of six small ~141dp cells, with adaptive counts at other windows, no
   forced six columns and no Home card shrink. Original aspect ratios, typography, artwork,
   favorite state, complete metadata, phone/tablet/fold rules (including compact 320dp at 200%
   single-column), incomplete final rows, grid edges, category transitions and exact focus return
   remain.
6. Movies/Series categories: category icons are kept only for `كل الافلام`/`كل المسلسلات`,
   `المفضلة` and `المشاهدة مؤخرًا`; rotating provider icons and their reserved spacing are removed
   from selectors and drawers. Full category names stay physically right, counts physically left,
   and persistent selection remains distinct from focus. Results-header and `الفئات` pane-header
   rows share the measured `v6CatalogHeaderMinHeightDp` alignment; the vertical divider softens to
   `V6_CATALOG_DIVIDER_ALPHA` (50%). Search, refresh, management controls, ordering, hiding,
   account/profile state and Live categories remain.
7. Content presentation: `v6DisplayTitle` also strips verified leading provider codes `IN:`,
   `AR-DE:`, `AR-SUBS:`, `4K-FR-HDR:`, `WIT:` and `AR-PTV:` while retaining all prior codes,
   natural internal colons, mixed Arabic/Latin titles, years, edition distinctions, unknown
   prefixes and empty-cleaning fallback. Ratings are validation-formatted in documented Xtream
   units (0–10; `rating_5based` 0–5 subset) with out-of-unit values such as `608.0` omitted rather
   than rescaled or replaced. Duration text parsing respects explicit hour/minute/second unit
   markers (`60 mins`/`120 mins`/`1h 54m`/`90 sec`) instead of stripping markers and misreading as
   seconds; bare `runtime` remains minutes, bare `duration` remains seconds, and legitimate short
   content is preserved without fabricated values. Home channel rows (`قنواتك المفضلة`,
   `قنوات مقترحة لك`) display-only strip confirmed leading `AR:`/`SS:` prefixes while preserving
   channel numbers and `4K`/`HD`/`RAW`/`25FPS`/`EVENT ONLY` cues, render logos contained (Fit,
   never stretched/cropped) on the consistent charcoal `v6.end` surface with missing-artwork
   fallback, and never mutate stored names, IDs, provider data, search, sorting or playback.
8. Verification and evidence: local build/unit/lint/Python/static checks, focused interaction
   regressions and real local production-Compose snapshots/comparisons across TV 960×540,
   1280×720, 1920×1080; phone 320/390 portrait and short landscape; tablet portrait/landscape;
   fold cover (344), open, Book and Tabletop; 100/125/150/200% applicable scales; explicit 344 and
   390 compact-duration 150% cases; long mixed titles, five-digit category counts, missing artwork,
   normal/focused/selected states, header ordering and real sequential D-pad transitions are
   recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04i/`. Owner acceptance remains
   PENDING.

r04j owner visual-correction round (recorded 2026-12-26; LOCAL_ROUND owner stage 5 on
published signed owner-test 77, PR #393 MERGE HOLD; all accepted r04f–r04i decisions preserved):
the owner rejected remaining visual inconsistencies on the physical MIBOX4 build and required
this complete bounded correction:

1. Movies/Series catalog typography and header: television catalog results headings and the
   «الفئات» pane heading use IBM Plex Sans Arabic 17sp Bold; result count/unit, non-selected
   category labels and category counts use 13sp Medium (selected category label 13sp SemiBold)
   with the existing 16sp category line height. The results header right-aligns the heading to
   the rightmost poster's physical right edge, places the dynamic English thousands-separated
   count/unit immediately to its physical left on the same baseline with a `0.85 U` gap, isolates
   bidi, reserves tool and count widths before title allocation, removes competing weighted
   spacers, and reflows the complete title or moves count+unit together to a second line without
   truncation or font reduction at enlarged scales/constrained widths. The results heading and
   «الفئات» heading share vertical alignment and the first poster row aligns with the first
   category row through the shared `0.70 U` content-start gap.
2. Movies/Series categories and controls: physical-right vertical category browser keeps names
   right-aligned, uses a measured consistent physical-left count column, formats counts with
   English thousands separators, keeps icons only for All (`كل الافلام` / `كل المسلسلات`),
   `المفضلة` and `متابعة المشاهدة` (provider categories have no icon or reserved icon slot),
   wraps complete provider names, applies the subtle dark-gold selection tint, thin physical-right
   gold stripe and restrained gold text with focus distinct from selection, softens the
   permanent divider (`V6_CATALOG_DIVIDER_ALPHA = 0.35f`), and uses tight `0.55 U` horizontal
   row padding / `0.42 U` internal gaps where space is tight while preserving minimum row
   height. Search/Close, Refresh and Category Management share the circular outlined control
   treatment at `(2.2 U).coerceIn(30, 46)dp`, softened inactive background/border tokens, clean
   gold focus, reserved touch targets, Search/Close far physical left, Refresh immediately to
   its right and Management beside the category heading on one vertical axis; catalog surfaces
   use `v6.canvas` `#0E0E0E`.
3. Poster/grid bounded polish: catalog-only opt-in `catalogPresentation` lowers inactive border
   prominence to 6% white, keeps clean rounded corners and square poster geometry, uses a fixed
   two-line title slot with bottom anchoring and aligned metadata slots (removing excessive blank
   space beneath short titles while preserving two-line capacity), preserves clean gold focus
   transitions and edge clearance, and never changes the accepted default Home cards.
4. Continue Watching in Movies/Series: all display labels use «متابعة المشاهدة» (selector,
   drawer, results heading, empty states, notices); `BoxedHistoryGrid` uses the shared
   `v6CatalogGridColumns`/`v6CatalogGridHorizontalSpacingDp`/`v6CatalogGridVerticalSpacingDp`
   geometry and matching D-pad arithmetic instead of divergent movie/adaptive policies, never
   enlarges cards for one/two-item sets, and uses `BoxedHistoryCard` catalog shell parity
   (border, title slot, spacing, focus) while preserving progress, LTR elapsed/total, season/
   episode identity, exact resume, independent episode entries, long-press removal, focus
   restoration, empty states and no visible × control.
5. Centered shared TV management dialogs: Home, Movies and Series TV managers use the shared
   `managementDialogSharedTvWidthDp` midpoint between the current Home TV width and `31 U`
   clamped to safe space, symmetric `homeSectionManagerTvVerticalMarginDp`, horizontal/vertical
   safe centering, consistent charcoal panel/corner/border/padding, fixed header/close control,
   fixed interaction hints and an internally scrollable list. Movies/Series opt in explicitly
   (`centeredTvPanel = isTv`) while the Live manager and normal right-side category browsers
   remain unchanged; account/profile isolation, ordering/hide/show and focus return persist.
6. Home favorite/recommended channel cards (`favorite-live`/`popular-live`): both production
   rows use one unified `v6.end` deep-charcoal card surface with no artwork/footer separation,
   centered `ContentScale.Fit` logos preserving original aspect ratio and balanced padding
   (transparent, white, square and wide logos; missing-artwork fallback preserved), cleaned
   primary channel name, restrained «بث مباشر» secondary copy, quality/channel-number metadata
   kept visually separate from the primary name, discreet source badges for stripped prefixes
   so otherwise identical channels remain distinguishable, physical upper-right favorite heart,
   subtle inactive border and clean gold focus; overall approved card dimensions are preserved.
7. One shared idempotent type-aware display-only formatter (`v6DisplayText(raw, V6DisplayTextType)`
   with `v6DisplayTitle`, `v6DisplayChannel`/`v6DisplayChannelName`): explicit case-insensitive
   allowlist covers `AR:`, `ar:`, `Ar:`, `AR-KH:`, `AR-TR:`, `AR-TR-S:`, `AR-TR-D:`, `AR-DUB:`,
   `AR-EG:`, `AR-CAM:`, `AR-DOC-S:`, `AR-AS-S:`, `AR-DE:`, `AR-SUBS:`, `AR-PTV:`, `IN:`,
   `IN-PI:`, `DE:`, `SH:`, `WIT:`, `SS:`, `SA:`, `NM:`, `4K-AR:`, `4K-FR-HDR:`, `8K:`, `4K:`,
   `FHD:`, `HD:` and every previously approved tag, tolerating stacked prefixes, whitespace and
   direction marks; natural titles/colons/editions (`Mission: Impossible`, `IT: Chapter Two`,
   `Flat: 4K`, `ARGO`, `نبض: الجزء الاول`) remain, empty-cleaning fallback returns the original,
   and cleaning is applied before BiDi isolation/measurement/wrapping/truncation across all active
   title renderers (Home/hero, Movies, Series, Favorites, Continue Watching, recommendations, Live
   channels, Search, details, seasons/episodes, Kids, Downloads, player titles/overlays, foldable
   companion panes, notifications and accessibility descriptions) without mutating raw provider
   data, stored titles, IDs, categories, DB records, search input/index/matching, sorting, URLs,
   playback or callbacks. Channel results additionally separate recognized source tags,
   quality cues and channel numbers for the card hierarchy without inventing metadata. Display
   isolation keeps complete parenthesized LTR phrases such as `Live In This Moment (2026) (CN)`,
   `A Different World (2026)` and `(EVENT ONLY)` as one LRI/PDI run so RTL paragraphs never
   reverse their token order; Arabic and digit runs stay independently isolated.
8. Permanent Arabic UI writing rule for newly created or modified app-authored Arabic UI text:
   bare alef `ا` without hamza on alef, vowel marks or tanween; affected required labels are
   «الافلام», «كل الافلام»، «كل المسلسلات»، «متابعة المشاهدة»، «ادارة الفئات» and
   «ادارة الرئيسية». Legitimate provider titles, user text and stored metadata are never
   normalized.
9. Outstanding adaptive findings: `phone390-series-150` and `fold-book-series-150` reserve the
   Search/Refresh controls first, remove competing weighted space and reflow/show the complete
   Search control, complete «كل المسلسلات» title and count without reducing fonts;
   `fold-book-home-long-mixed` cleans the companion hero title consistently in both Book and
   Tabletop `V6PaneContextSurface` calls; phone landscape 844×390 at 150% adds measured clearance
   below the compact inline header so the active tab underline cannot touch the top of
   «متابعة المشاهدة» after scrolling settles while preserving the complete inline header, wrapped
   Continue Watching time information and accessible controls. Evidence is recorded in
   `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04j/`; owner visual acceptance remains PENDING.

r04j-fix1 owner correction (recorded 2026-12-26; LOCAL_ROUND correction on the r04j candidate):
restores the interactive compact category trigger in the shared Movies/Series `V6CatalogHeader`
whenever the layout uses a drawer (`persistentCategoryPane == false`): accepted `v6_ic_list` glyph,
full results label, button accessibility with open/closed state, focus edge/requester, touch
target and Back/close focus restoration are restored without reintroducing obsolete 27sp headings
or competing weighted spacers. Its measured icon/gap/padding width is reserved in every header
layout mode alongside the accepted r04j 17sp/13sp typography, grouped counts, measured
title/count layout and circular outlined local controls. Persistent category browsers, Live
management and all accepted r04j visual work remain unchanged. The r04j interaction/capture
evidence is corrected with assertive real-touch/D-pad interaction tests, genuine artwork variants,
multiple distinct series episodes in Continue Watching, same-item regular/history geometry and a
reconciled four-device coverage ledger; evidence is recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04j-fix1/`. Owner visual/behavior acceptance
remains PENDING.

r04k owner-approved corrections (recorded 2026-12-27; LOCAL_ROUND owner stage 7 on published
signed owner-test 78 / 1.0.4, PR #393 MERGE HOLD; all accepted r04f–r04j-fix1 work preserved):
seven scoped owner decisions supersede only conflicting earlier provisions:

1. TV management dialogs (Home «ادارة الرئيسية», Movies/Series «ادارة الفئات»): replace the
   narrow midpoint width for these three centered TV managers only with a measured shared width
   (half the actually available safe width at reference TV sizes, clamped to available safe
   width and expanded when the measured hint strip needs more). Width reserves the wider complete
   ordinary/reorder hint strip measured from actual text metrics plus separators, comfortable
   gaps and panel padding; dimensions stay stable when entering reorder mode; height continues
   to flow to the internal list between fixed header/close control and fixed hint footer. TV
   hints stay side-by-side on one centered horizontal line at reference TV sizes with RTL group
   order and keycaps physically left of their Arabic labels (normal `OK — اخفاء او اظهار`,
   `Long OK — ترتيب`, `BACK — خروج`; reorder `OK — حفظ`, arrows key — `تحريك`,
   `BACK — الغاء`), with no clipping, overlap, font reduction or truncation; extreme scales
   exhaust safe width before the existing accessible stacked fallback. Live manager and touch
   behavior remain unchanged.
2. Home channel card polish (`favorite-live` and `popular-live` rows only): visual-only unified
   deep charcoal `v6.end` surface with a subtle integrated softly-rounded logo well, balanced
   padding, centered `ContentScale.Fit` complete-logo visibility, restrained inactive outline,
   complete clean Horizon Gold focus frame and consistent logo/name/live-status spacing; preserve
   the upper-right favorite heart, upper-left source badge, «بث مباشر», outer card geometry and
   typography; no glow, blur, distortion or focus jump. Build-78 channel naming/metadata
   behavior is frozen throughout the application: no additional prefix removal, normalization,
   regrouping, relocation or renaming; AR/SA/NM/SS/RAW/HD/FHD/4K/3840p/FPS/EVENT ONLY and
   Unicode quality suffixes, stream identity, channel numbers, source distinction, favorites
   and callbacks remain intact; channels sharing a logo stay distinguishable.
3. Movies/Series TV category panels: reclaim unnecessary physical-right page padding down to
   the genuine TV safe inset and reduce wasted internal divider/column gaps into the pane while
   preserving results grid/card geometry and the four-column reference TV catalog; measure each
   actual grouped count per row instead of reserving the widest count for every row; align counts
   on a common physical-left edge with LTR thousands-separated numbers; measure selected and
   normal label weights; prevent layout movement on focus/selection. Built-in labels
   «كل الافلام», «كل المسلسلات», «المفضلة», «متابعة المشاهدة» must fit completely on one line
   at normal reference TV scale with their three existing functional icons; provider categories
   keep no decorative icon or empty icon slot and wrap naturally. Align «الفئات», results heading,
   count and local tools; results title stays aligned with the rightmost poster; Search stays
   physically left of Refresh; soften the vertical separator using the existing theme rule token
   (`V6_CATALOG_DIVIDER_ALPHA = 0.10f`); preserve subtle gold selection/right-edge marker and keep
   selection distinct from D-pad focus. Preserve IBM Plex Sans Arabic, TV heading 17sp, TV
   category label/count 13sp, existing weights, original card geometry, Continue Watching
   geometry/resume/episode/deletion behavior, compact `v6_ic_list` trigger/drawer focus return
   and adaptive grids.
4. Movies/Series display prefix correction: extend display-only title cleaning for verified
   movie and series content including episodes via a type-aware title grammar before matching;
   keep the channel grammar/output byte-identical to build 78; add `AR-IN-S:` and `KRD-S:` to the
   movie/series allowlist only, retaining all prior confirmed tags, stacked/case/whitespace/BiDi
   mark handling, natural colons, editions, years, Arabic spelling and empty-cleaning fallback;
   required `AR-IN-S: Tiger Zinda Hai (2017)` → `Tiger Zinda Hai (2017)` and
   `KRD-S: Demon Slayer: Kimetsu no Yaiba` → `Demon Slayer: Kimetsu no Yaiba`; `IT: Chapter Two`
   and `Mission: Impossible` stay unchanged. Apply consistently before BiDi isolation,
   measurement/wrapping and truncation across Home, hero, catalogues, favorites, history,
   recommendations, search, details, episodes, Kids, downloads, player titles, notifications,
   companion panes and accessibility, without mutating raw provider data, stored titles/IDs,
   categories, search matching/index/sort, URLs, playback or callbacks.
5. High-priority navigation performance: measure production UI paths on the attributable build-78
   baseline and frozen candidate under matched host conditions using sparse and large synthetic
   catalogues representative of 69,310 movies and 18,226 series (individual/repeated/held/rapid
   reversal keys, horizontal/vertical navigation, category switch, grid enter/leave, return,
   favorites/Continue Watching, cold/warm states), separate host UI processing from
   image/network waiting, raw samples/count/median/p95 and allocation/processing work; report
   host-side measurements honestly and never claim physical-device FPS from Robolectric clocks.
   Fix only evidence-supported bottlenecks (including bounded attached-only focus requesters and
   avoiding main-thread full-catalog rescans), without dropped input, arbitrary debounce/delay,
   disabled animations, reduced artwork quality, unbounded caching or permanent production
   instrumentation; preserve stable identity, focus restoration, one intended action per input
   and callbacks. Physical MIBOX4 performance acceptance remains PENDING.
6. Permanent Arabic UI writing rule: all new or edited app-authored Arabic interface copy uses
   plain alef without vowel marks or tanween (including the amended management hint/touch copy).
7. Evidence and boundary: local production-Compose renders/test-only fixtures, measured geometry,
   build-78 before/after comparisons, channel-format regression fixtures, interaction/performance
   evidence and one complete reviewer archive are recorded under
   `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k/`; owner visual/live acceptance remains
   PENDING and delivery stops for Sol independent review (Gemini removed from the active review
   workflow; historical records preserved).

r04k-fix1 Home channel-card correction (recorded 2026-12-28; LOCAL_ROUND owner stage 7 on
published build 78 / 1.0.4, PR #393 MERGE HOLD; all accepted r04k corrections preserved): the
owner supersedes only the upper-left source badge and detached quality/channel-number metadata
layout for Home `قنواتك المفضلة` (`favorite-live`) and `قنوات مقترحة لك` (`popular-live`) channel
cards. Those two rows use the supplied original channel name string once as the centered,
bidi-safe title, including its source prefix, punctuation, channel number and every provider
qualifier in original order (`AR:`, `SA:`, `NM:`, `SS:`, `4K`, `3840p`, `RAW`, `25FPS`,
`EVENT ONLY` etc. verbatim; `SA: beIN` and `NM: beIN` remain distinguishable even with identical
logos), preserve the full accessible name exactly once, and remove the source badge, metadata
parsing/reassembly/cleaning and duplicated metadata from these two rows only. Logo artwork stays
centered contained `ContentScale.Fit` in the existing charcoal surface/well with missing-artwork
fallback, upper-right favorite heart and complete Horizon Gold focus frame; below the title show
only «بث مباشر» with a small `v6_ic_broadcast` physically right in the existing player live red.
Long titles use original IBM Plex Sans Arabic type size in a measured reserved multi-line slot
without shrink, clipping or focus/layout shift; the broadcast waves pulse once briefly on focus
entry or touch activation, static under reduced motion and never looping or creating a focus
target. Formatter parity for every other caller remains frozen, raw data/search/IDs/playback and
favorites callbacks remain untouched, and no stream probe, pre-play, cache or inferred quality is
performed.

r04k-fix2 corrections (recorded 2026-12-28; LOCAL_ROUND correction on PR #393 MERGE HOLD; all
valid r04k/r04k-fix1 work preserved): only the two Home channel rows `favorite-live` and
`popular-live` supersede the fixed four-line title slot with a row-level measured title layout
computed from actual available inner width, real typography metrics and the current font scale
(no catalog-wide or per-key focus remeasurement). The measured `maxLines` fits the longest name
in that row at the original IBM Plex Sans Arabic sizes, long Arabic/English/mixed names wrap
fully without clipping, ellipsis or font reduction, short rows reserve no excessive empty space,
and all cards in the row keep equal outer geometry and stable focus bounds; the logo, name and
«بث مباشر» live indicator stay visually connected and balanced. The single short focus/touch
broadcast pulse keeps the 180ms rise / 220ms `FastOutSlowInEasing` fall envelope, static under
reduced motion, driven by a conditional effect only while active and written to draw-only state
(no layer, trigger-state recomposition or loop). Home channel rows keep the supplied raw name once, no source
badge/metadata/cleaning, charcoal surfaces, centered Fit logo/well/fallback, upper-right heart,
complete Horizon Gold focus and complete accessible names; no stream probe, pre-play, cache or
inferred quality. Navigation performance corrections must remain bounded (no per-focus row
reveal state churn when the focused row is already safely inside the measured reveal window,
while preserving the required reveal for not-yet-visible/offscreen rows and second focus events
during entry; asynchronous Home model/favorite-projection publication must keep the focused lower
row attached and inside the measured reveal window rather than leaving focus on an unplaced
zero-bounds row); details return must prove actual post-BACK settled stable key, complete focus
bounds and effective-viewport clearance without reset to the first item; and bounded featured
ranking must preserve exact build-78 recommendation identity and ordering, including category
exhaustion fallback, ties, shared category IDs, watched fallback and large catalogs, verified by
Kotlin differential tests. Evidence is recorded under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k-fix2/`; owner visual/live acceptance and Sol
independent review remain PENDING.

r04k-fix3 Sol-review corrections (recorded 2026-12-29; LOCAL_ROUND correction on PR #393 MERGE
HOLD; all valid r04k/r04k-fix1/r04k-fix2 work preserved): (1) Performance evidence separates key
dispatch to first correct focused item from key dispatch to stable focused key and bounds, with
matching CPU/allocation intervals, cold/warm paths, per-run medians and raw samples, plus
layout/recomposition/focus diagnostics without permanent production instrumentation; matched
alternating clean build-78/candidate runs use a predetermined run count, preserve every attempt and
report host contention honestly. Both the strict 1.25x classification and the existing sub-frame
host-wall exception classification are reported without weakening thresholds, and host-wall deltas
are never treated as physical frame-budget evidence; reproducible candidate-caused regressions are
resolved within approved Home/Movies/Series navigation scope without removing animations,
interactions, functionality, required reveal, artwork or focus behavior. (2) Home asynchronous
model/favorite-projection replacement probes prove replacement occurs after real user navigation,
assert the exact stable key and row when a surviving item remains focused, cover favorite
projection replacement, removed items with valid fallback, rapid navigation and movement to
another row or hero during updates; TV row reveal and deferred row-reveal effects revalidate focus
ownership after every suspension and before scrolling so obsolete suspended work cannot scroll
back after focus ownership changes. Hero horizontal stability at 0.0px, complete 0/0 return and
lower-row focus clearance remain preserved; the single conditional 180ms/220ms channel broadcast
pulse uses draw-only invalidation through its attached draw node without per-frame snapshot state
writes, triggered directly on focus entry/touch by one retained bounded Choreographer frame
callback that evaluates the exact 180ms rise / 220ms fall envelope and coalesces draw invalidation
to >=30ms intervals (~33Hz) to bound redraw cost (still no conditional-effect snapshot state, layer,
recomposition, loop or reduced-motion motion). (3) Channel-card captures and assertions require actual
card bounds and complete bottom edge, the full «بث مباشر» label with physically-right broadcast
icon, complete focus frame where applicable, and complete raw title without clipping or ellipsis;
200% title-fit and visual coverage covers both `favorite-live` and `popular-live` across applicable
approved TV, phone, tablet and foldable configurations, and natural scrolling with consecutive
captures demonstrates reachability if a complete card cannot physically fit. The approved channel
design, original supplied names/sources/quality strings and all no-badge/no-cleaning policies are
unchanged. (4) An attributable source freeze (source manifest, relevant production-file hashes,
harness hashes and exact baseline/candidate harness source reconciliation) is established before
verification; all affected checks, performance runs and visual captures are rerun contemporaneously
on the frozen final candidate, prior originals are preserved, and no records are backdated. Evidence
is recorded under `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k-fix3/`; owner visual/live
acceptance and Sol independent review remain PENDING.

r04l owner live corrections (recorded 2026-12-29; LOCAL_ROUND correction on published signed
owner-test 79 / 1.0.4, PR #393 MERGE HOLD; all valid r04k/r04k-fix1/r04k-fix2/r04k-fix3 work
preserved): the owner approved five bounded live corrections observed on MIBOX4:

1. TV Home Section Manager complete rows: at the reference MIBOX4 960x540 dp layout, opening
   «ادارة الرئيسية» shows six complete rows when available, reserving comfortable clearance before
   the fixed hint divider. The internal list viewport is calculated from the actual measured
   complete row height/spacing and the real remaining list area with a persistent clearance outside
   the scrolling viewport, while panel/row internal spacing is tuned without reducing typography,
   header, horizontal hint strip or controls. Focused rows and complete focus frames remain visible
   during scrolling and reordering by stable section key regardless of custom order or visibility;
   extreme text scales and constrained heights keep complete readable rows and accessible scrolling.
   Show/hide, long-OK reorder, arrows, OK commit, BACK draft cancellation and trigger focus
   restoration remain.
2. Home channel-card clean presentation (`favorite-live` and `popular-live` only): this supersedes
   the raw-title/no-cleaning and no-quality requirements of r04k-fix1/r04k-fix2/r04k-fix3 for these
   two Home rows only. Displayed titles strip recognized leading provider/country/language tags
   (including AR:, SA:, NM:, SS:, verified channel-source equivalents such as BE:, ES:, NL:, PL:,
   PT:, RO:, RS:, AZ:, UK: and the verified provider allowlist, handling stacked prefixes, case
   variants, whitespace, direction marks and Unicode superscripts) and hide standalone RAW/ᴿᴬᵂ
   markers. Actual names, channel numbers, distinguishing text, numbers, punctuation and source
   distinctions stay; never show source badges or detached source labels; never merge identical
   cleaned names; never mutate raw provider data, IDs, search, sorting, favorites, URLs or stream
   selection; Live TV source/category names stay exact and the shared channel formatter stays
   frozen. Explicit provider-supplied resolution quality tokens (SD, HD, FHD, UHD, 4K, 8K and
   explicit numeric/superscript equivalents) appear alongside «بث مباشر» separated by a restrained
   dot, with the red broadcast icon physically right of «بث مباشر» and quality physically left;
   duplicate equivalents collapse, conflicting resolution groups conservatively omit quality, and
   RAW, language codes, FPS and EVENT ONLY are not resolution labels; no quality supplied shows
   «بث مباشر» alone and no quality is inferred or probed. The unified charcoal card keeps a softened
   inner logo-well outline using the lighter V6 neutral utility opacity, centered ContentScale.Fit
   logo with fallback artwork, centered clean white name, physical upper-right favorite heart,
   single short draw-only focus/touch broadcast pulse with reduced-motion behavior and complete
   gold focus frame. `LiveChannelHomeCard` and `V6ChannelRowTitleLayout` measure the actual cleaned
   title and complete footer including icon, gap, dot and quality, preserving full wrapping,
   accessibility and original font sizes through 200% without clipping or ellipsis.
3. Movies/Series category header and scroll clearance: «الفئات» stays physically right while
   «ادارة الفئات» moves to the far physical left inside the category pane, aligned with the count
   column and safely inset from the divider; both stay vertically centered in one fixed header.
   Persistent clearance using V6_CATALOG_CONTENT_TOP_GAP_U sits outside the scrolling LazyColumn
   (not only in scroll-away contentPadding), with clipping so visible rows/focus frames never enter
   the protected header; complete focused rows remain visible through UP/DOWN navigation. Pane
   width, single-line built-in labels, real counts, provider names, typography, selection and
   separate D-pad focus remain; only «كل الافلام»/«كل المسلسلات», «المفضلة» and «متابعة المشاهدة»
   retain category icons.
4. Movies/Series final visual polish and search presentation: the vertical category/grid separator
   uses the existing lighter V6 neutral utility opacity (`v6.utility`) instead of
   `V6_CATALOG_DIVIDER_ALPHA = 0.10f`; headings, counts, controls and content gutters align
   consistently with approved typography. Display-only VOD title cleaning extends to AR-MA: and
   verified remaining provider prefixes AR-ANM-S:, AR-007:, AR-POD:, AR-SHAM: and NF: across
   applicable Movie/Series renderers, preserving genuine titles, punctuation, years, internal
   colons, unknown-prefix fallback, `Mission: Impossible`, `IT: Chapter Two`, `AR-IN-S:` and
   `KRD-S:`. The catalog search field keeps a restrained charcoal background with gold outline only
   when focused, increases expanded search-field-to-first-grid-row clearance using the existing
   catalog grid vertical spacing reference, adds an accessible opt-in inline clear-text action that
   retains editing focus and keyboard ownership, preserves the separate close-search action,
   displays the actual filtered result count while search never changes category totals, and keeps
   Search physically left of Refresh; unrelated shared-field callers stay unchanged. The accepted
   four-column reference TV grid, poster dimensions, original card families, adaptive layouts and
   Continue Watching geometry remain.
5. High-priority TV search editing ownership: `PosterCatalogScreen` owns one hoisted catalog search
   presentation/editing owner. Armed category handoff requests are consumed on actual grid focus
   and cleared/cancelled when editing begins; request arming and grid/history/content restoration
   revalidate editing ownership after every suspension, cancel obsolete focus jobs and never
   request automatic card/category focus during editing (including `focusedIndexRef` resets,
   empty-result repopulation, rapid typing, Backspace and clear-text). Live filtering remains
   enabled; the input field retains editing ownership, cursor and software keyboard. Explicit
   IME Search/Done ends editing once and safely hands focus to a composed result (or ends safely
   when none); BACK first ends editing while keeping query/page without activation, then follows
   existing close/navigation behavior; transient IME blur is distinguished from real app focus
   transfer. No arbitrary delays, forced keyboard-reopen loops, repeated forced focus or disabled
   live search are used; global Search, voice search and unaffected fields stay unchanged. Host
   focus assertions are distinguished from physical IME behavior.
6. Performance and evidence preservation: the candidate is compared with published owner-test 79
   (`c2abb5e9634b37dde0f2eb57ca1358f4bc1aed8b`) using the existing matched alternating host harness
   covering Home channel navigation and rapid repeated D-pad input, Movies category-to-grid entry,
   Series LEFT first-hit and stable latency, search typing/filtering/category transitions,
   favorite-channel removal with deterministic attached fallback, Details→BACK stable
   key/position/complete bounds, hero horizontal 0.0px stability and full 0/0 return, and large
   representative catalogs with cold/warm paths; raw samples, median/p95, CPU, allocation,
   first-hit/stable, strict thresholds and separate WATCH classifications are preserved. Host
   measurements are never physical FPS. Capture remains OFF; non-capture technical assertions cover
   applicable TV 720p/1080p/4K, phone, tablet, foldable, RTL, long text, 100/150/200% scaling and
   normal/focused/selected bounds. Evidence is recorded under
   `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l/`; owner visual/behavior/performance
   acceptance and Sol independent review remain PENDING; SECTION_PUBLISH requires separate
   authorization and PR #393 remains MERGE HOLD.

r04l-fix1 bounded Sol independent-review correction (recorded 2026-12-30; LOCAL_ROUND correction on
PR #393 MERGE HOLD; all valid r04l work, the five corrections and every protected product field
remain): TV catalog search editing ownership is narrowed without changing accepted presentation,
VOD formatting, category, Home or Live behavior. IME visibility dropping after being visible does
not by itself end editing: temporary IME/window transitions are distinguished from intentional
BACK/Done/close dismissal and genuine in-window focus transfer, so typing, rapid query changes,
projection replacement, empty results and repopulation keep editing ownership and cursor without
forced reopen loops, repeated focus requests or arbitrary delays. Explicit IME Search/Done binds
submission to the exact current query, category, destination and model input identity; focus moves
to the first attached matching result only after that exact projection is available (or completes
safely with no focus transfer when empty), cancelling obsolete requests on query/category/close/
renewed editing for Movies/Series All/provider categories and Continue Watching. A physical Back
KeyDown that ends editing owns its matching KeyUp so the latter cannot escape into close/navigation
ownership; first BACK ends editing while keeping the query/page with no activation, and subsequent
BACK follows the accepted close behavior. The Home manager geometry report counts only full
unclipped rows using row layout size: build-79 at tv960-100 has five full 40px rows plus a clipped
25px sixth row, while the r04l-fix1 candidate has six full 38px rows; original r04l measurements
remain preserved and corrected before/after counts are reported under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l-fix1/`. Host assertions remain separate from
physical IME qualification; capture remains OFF and owner/Sol acceptance remains PENDING.

r04l-fix2 bounded Sol independent-review correction (recorded 2026-12-30; LOCAL_ROUND correction on
PR #393 MERGE HOLD; all valid r04l-fix1 work, the five r04l owner corrections, the four permanent
original content-card families, original application typography and every protected product field
remain): TV catalog `V6CatalogHeader` binds both the explicit IME Search action
(`KeyboardActions.onSearch`) and the explicit IME Done action (`KeyboardActions.onDone`) to the same
existing exact-submission behavior (hide keyboard and call the existing `onSearchDone`), preserving
live filtering, cursor and editing ownership, physical BACK KeyDown/KeyUp handling, hardware
Enter/Center re-entry, cancellation and obsolete-request rejection. Submission synchronously captures
the current final query even when the IME action follows the final character before recomposition or
projection completion, guards duplicate submission, and binds focus handoff to the exact projection
identity without stale result focus or activation. Continue Watching regression evidence observes the
actual `v6-history-card` focus rather than `v6-catalog-card`, uses a query whose expected history
result differs from the previously displayed first history item, proves no stale history focus while
the projection is suspended and exact attached history-key focus after release with no activation for
both Movies and Series; production Continue Watching focus behavior requires no change. Evidence is
recorded under `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l-fix2/`. Host assertions remain
separate from physical IME qualification; capture remains OFF and owner/Sol acceptance remains
PENDING.

### 21.7 Preservation, assets and licensing

Preserve protected product fields and behavior: application ID/namespace `sa.hulksa.player`, version
and signing identity, endpoints, ABI policy, official brand assets/hashes, authentication/login
classification incl. ambiguous-auth fixes, profile isolation/Kids/PIN, navigation/deep links/focus/
scroll, downloads/notifications/operations and player ownership. Production uses only actual provider/
account/profile/library data and approved fallback art; never package prototype HTML/PDF/WebP sheets,
`design/`/`qa/`/`evidence/`/`contracts/`/`engineering/` review files, demo QR/PIN/accounts/timers or
synthetic fixtures. Approved static fonts (11 TTFs) and 149 Phosphor icons are integrated with OFL and
MIT notices in app assets/licenses; brand mark bytes remain unchanged.

r04c pre-sign corrections (recorded 2026-12-24): the measured phone hero metadata groups are
centered inside the full-width hero at 100% and 150% font scale; the right-anchored fact
rectangles are placed in a measured centered band rather than shifted outside the hero, while
complete facts remain visible. The phone bottom navigation dock and its reserved clearance are
sized from the measured icon and wrapped label at the active font scale, so `البث المباشر` stays
fully visible at 150% with the existing four destinations, order and typography preserved. TV
Continue Watching reserves the measured focus-edge, dark keyline and rounded-corner clearance in
both normal and focused states, keeping `تبقى 42 د` inside the focus edge at 150% while preserving
the thumbnail, progress fill, resume action and separate removal control. The reference capture
harness applies the actual V6 device, posture and font scale, asserts Book and Tabletop render
modes before capture, compares matching viewports including the existing P390R landscape cases,
and applies the owner's latest Home layout where it supersedes the frozen HTML (full-width hero,
independent Continue Watching rail below, measured selection label replacing the provider genre
line). Evidence is recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04c/`; the
pre-sign visual gate remains pending.

r04d pre-sign corrections (recorded 2026-12-24): compact landscape phone Home uses the accepted
content-driven hero floor `15.5 U` (`#screen.flat .premiere{aspect-ratio:auto;height:auto;
min-height:15.5rem}`) instead of the superseded `width / 1.85` aspect height, while longer titles,
mixed-direction copy and enlarged text grow the measured hero and scroll rather than clipping or
reducing type; at the reference 844x390 viewport the initial screen shows the complete editorial
label, complete normal-length title, facts/quality badge, primary and secondary actions, hero
pagination and the beginning of `متابعة المشاهدة`. The shell header restores the approved Astra
utility presentation across TV, Phone, Tablet and Foldable: compact landscape at `>= 810 dp`
keeps Search, Favorites, Downloads, notifications, settings and profile inline with a
flexible/scrollable tab row and the accepted zero-padding label-width tab geometry; narrow compact
landscape below `810 dp` and lite non-compact windows
use Search + menu; portrait phones keep their compact header; legitimate measured overflow and
all callbacks remain. Compact/short windows (`W < 600` or `H < 500 && W < 1000`) use the compact
touch design unit while tablets and foldables use the larger-touch unit, matching the accepted
Astra geometry and keeping fold-table utilities inline. Evidence is recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04d/`; the pre-sign visual gate remains pending.

r04e pre-sign correction (recorded 2026-12-24): the compact-landscape shell header now fits its
measured available header width from actual tab label widths and real touch-target widths. At the
accepted default scale all utilities stay inline while every tab is complete; when text growth
means the tabs would be clipped (844x390 at 150%), secondary utilities collapse into the existing
overflow menu so `الرئيسية`, `البث المباشر`, `الافلام` and `المسلسلات` all remain complete without
smaller fonts, ellipsis, clipping or hidden actions; the existing overflow sheet scrolls
vertically so every collapsed action remains reachable when enlarged text makes it taller than
the viewport. When even the collapsed header cannot fit all tabs (for example tablet 800x1280 at
200%), the tab row scrolls from the actual measured tab widths and the selected or focused tab is
kept fully visible while preserving focus ownership, RTL order and every callback.
Evidence is recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04e/`; owner visual
acceptance awaits the official owner-test candidate.

### 21.8 Permanent owner exceptions — original content cards and typography (recorded 2026-12-25)

Owner decision following physical testing of r04e (versionCode 73 / 1.0.4 on MIBOX4): continue
implementing the complete Horizon Gold V6 design with two permanent visual exceptions that apply
to B01 and every remaining Horizon Gold V6 batch, including future Live work. Future
implementations must reuse the original content card designs and original application typography
without silently replacing them with V6 alternatives. These exceptions supersede conflicting V6
typography and content-card provisions in §§21.3 and 21.6; all other approved V6 architecture,
layouts, ordering, colours, focus treatment, navigation, icons and components remain intact.

1. Original Movies, Series and Channels card designs — permanent exception. The exact pre-V6
   visual implementations pinned at `phase-3-v0.9.3.0-adaptive-foundation`
   `148fc98f988817968b0ca35d8e16b2ce32bcb782` are restored for these three content card families
   only: movie poster cards, series poster cards and live channel cards. The original components
   and expressions are reused wherever these same content card families appear — Home shelves,
   Movies/Series catalogs, Favorites, Search, Recent and every other existing surface — restoring
   their original dimensions, artwork aspect ratios and presentation, adaptive sizing,
   backgrounds, borders, corner radii, padding, badges, metadata, typography, focus appearance and
   card animations. Data bindings, callbacks, display-only server-prefix title cleaning, canonical
   titles/IDs, favorites behavior and navigation are preserved. The V6 69:100 C05 poster variant
   (`AstraPosterCard`) is not used for these families. Unrelated card families are not reverted;
   the V6 designs for the hero, Continue Watching resume cards, episode cards, category
   selectors/management, settings/account cards and dialogs remain protected and unchanged.

2. Original application typography and text sizes — permanent rule. The original IBM Plex Sans
   Arabic font family and original pre-V6 sizes, weights, line heights and typography metrics from
   `148fc98f988817968b0ca35d8e16b2ce32bcb782` are restored wherever V6 changed them across every
   affected screen and component, including the hero, header, cards, titles, categories, buttons,
   metadata, dialogs and navigation. V6 Manrope/Alexandria/Aref Ruqaa display fonts are not
   applied in production UI, and no new fonts or arbitrary type resizing are introduced.
   Genuinely new elements without direct predecessors reuse original semantic typography roles
   (for example the hero selection eyebrow uses the original 12sp/18sp regular genre role; touch
   bottom-navigation labels use the original 8sp/8sp semibold/medium role; TV header labels use
   the original rail-label size role; category rows use the original 13sp/16sp bold selector
   role; Continue Watching uses the original recent-card title/metadata roles; new position/count
   metadata uses the original 10sp metadata/count role). Platform font scaling remains applied
   once, and RTL, Arabic marks, bidi isolates and text readability remain preserved.

r04f owner correction (recorded 2026-12-25): the visible × control beside Continue Watching cards
and its reserved spacing/focus target are removed while existing history, resume data and
long-press removal logic are preserved and the new V6 Continue Watching card design and
independent row beneath the full-width hero remain. The full-width horizontal separator below the
top navigation header is removed while the gold active-tab underline, focus indicators, header
dimensions, logo, icons and positioning remain. Original cards and typography are inventoried and
verified with side-by-side evidence against the pinned pre-V6 source, published r04e and corrected
r04f in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04f/`.

r04g owner correction (recorded 2026-12-25): the permanent original-card exception now includes
four content card families: (1) movie poster cards, (2) series poster cards, (3) live channel
cards and (4) Continue Watching cards. Continue Watching is restored to the exact original
pre-V6 `BoxedHistoryCard` design and baseline `HomeContinueWatchingSection` dimensions/call-site
geometry from pinned reference `148fc98f988817968b0ca35d8e16b2ce32bcb782`, while retaining
display-only title cleaning, keeping no visible × control and no invisible removal focus target,
preserving remote long-OK and touch long-press removal, confirmation/focus handoff, history,
playback position/resume behaviour and the independent horizontal row beneath the full-width
hero. This supersedes the r04f sentence stating that the new V6 Continue Watching card design
remains, and supersedes only conflicting earlier V6 Continue Watching card/row binding text;
Articles 1–3 and the original application typography and text-size rule remain unchanged.
All eight r04g owner decisions (TV hero scroll-back top restoration, refined animated Hero
pagination indicator, numeric notification badge, Home customization/refresh actions moved into
the Home-context shell header utility group with duplicate overflow refresh removed, original
Continue Watching cards, removal of all Home row navigation arrows, removal of the Continue
Watching tune icon, and explicit expanded display-only provider-prefix cleaning) are recorded in
§21.6 above with implementation/behavioral/visual evidence in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04g/`. Owner acceptance remains PENDING.

r04h owner correction (recorded 2026-12-26): all eight accepted r04g decisions, the four original
content-card families, original application typography and text-size rule, original card
dimensions/aspect ratios, and every protected behavior remain unchanged. The five r04h
corrections recorded in §21.6 refine the numeric notification badge palette/1.5dp header cutout,
make Home hero horizontal action navigation vertically stationary through upper-region entry
ownership and scoped minimal-reveal BringIntoView, widen all Home horizontal shelves to the full
safe usable pane with gutter transfer into row padding, compact the TV Home Section Manager with
measured header/safe margins and adaptive width/height, and unify the eight header utilities on
dedicated clean outlined Horizon Gold icon variants with softened inactive borders. Evidence is
recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04h/`; Owner acceptance remains
PENDING.

r04i owner correction (recorded 2026-12-26): the four original content-card families, original
application typography, text sizes/weights/metrics and original card dimensions/aspect ratios
remain protected. For the Continue Watching original-card exception only, compact-width
`BoxedHistoryCard`/`RecentTimeRow` text uses adaptive reflow (full elapsed/total LTR values with
physical-left clock, complete wrapped season/episode identity and progress) without typography
reduction, preserving original card chrome, callbacks, long-press removal, resume behavior and
absent visible ×. The r04i §21.6 hero/action refinements, catalog Home-parity sizing/adaptive
columns, category icon/alignment/divider corrections and content-presentation allowlist/rating/
duration/channel-display rules are owner-authorized bounded corrections; all accepted r04g/r04h
behavior, original card expressions, original fonts and every protected product field remain.
Evidence is recorded in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04i/`; Owner acceptance
remains PENDING.

r04j owner correction (recorded 2026-12-26): the four permanent original content-card families,
original application typography and every protected product field remain intact. Within that
exception the owner authorized the bounded r04j corrections recorded in §21.6: a shared
type-aware display-only title/channel formatter (case-insensitive explicit allowlist, stacked
prefixes, whitespace/direction marks, channel metadata split and empty fallback; raw data and
search untouched), the permanent Arabic bare-alef writing rule for newly created/modified
app-authored UI labels (including الافلام، كل الافلام، كل المسلسلات، متابعة المشاهدة، ادارة
الفئات، ادارة الرئيسية), catalog-only opt-in poster-card presentation polish (preserving Home's
accepted cards), TV catalog header/category typography and measured reflow, physical-right
category sidebar alignment/selection/divider refinement, unified local catalog controls,
Continue Watching grid/card parity in Movies/Series with matching D-pad geometry,
centered shared TV management dialogs with explicit Movies/Series opt-in, and the unified Home
favorite/recommended channel-card refinement (one deep-charcoal `v6.end` surface, centered Fit
logos, source badges, separated quality/channel-number metadata, clean gold focus). Original
font family and protected card identity remain applicable everywhere else; owner acceptance
remains PENDING.

r04j-fix1 owner correction (recorded 2026-12-26): all valid r04j work, the four permanent
original content-card families, original application typography and every protected product field
are preserved. The bounded correction restores the interactive compact Movies/Series category
trigger for drawer layouts (full label, accepted list glyph, button accessibility open/closed
state, touch target, focus edge/requester, drawer selection, close/Back and exact trigger focus
restoration) with its measured width/spacing reserved in every applicable header layout mode,
without changing persistent category browsers, Live management, r04j typography or measured
title/count/tool layout. Corrected interaction traces and evidence are recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04j-fix1/`; owner visual/behavior acceptance and
Sol/Gemini review remain PENDING.

r04k-fix1 owner correction (recorded 2026-12-28): the narrow Home channel-card amendment in
§21.6 supersedes only the conflicting source-badge and detached metadata wording for the two Home
rows `favorite-live` and `popular-live`; the original supplied name is rendered verbatim once as
the centered wrapped title with only «بث مباشر» and its live icon beneath, while formatter parity
for all other callers, permanent original-card/typography exceptions, charcoal/Fit-logo/well/heart/
focus-frame presentation and every protected product field remain intact. Evidence is recorded
under `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k-fix1/`; owner visual/behavior acceptance
and Sol independent review remain PENDING.

r04k-fix2 owner correction (recorded 2026-12-28): the r04k-fix2 amendment in §21.6 supersedes
the fixed four-line Home channel title slot for `favorite-live`/`popular-live` only with the
measured row-level title constraints/font scale, preserves all r04k/r04k-fix1 visual and
formatter work, documents exact featured-ranking parity and post-BACK restoration proof, and
records corrected performance/visual evidence under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k-fix2/`; owner visual/behavior acceptance and
Sol independent review remain PENDING.

r04k-fix3 owner correction (recorded 2026-12-29): the r04k-fix3 amendment in §21.6 preserves all
valid r04k/r04k-fix1/r04k-fix2 design, formatter, ranking and navigation work; it strengthens
first-hit/stable performance evidence and strict-plus-exception classification, proves asynchronous
Home focus preservation with ownership-revalidated row reveal, completes channel-card footer/edge/
title-fit assertions including 200% coverage across TV/phone/tablet/foldable with consecutive
captures where a card cannot physically fit, and records an attributable pre-verification source
freeze with contemporaneous rerun evidence under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k-fix3/`; owner visual/behavior/physical
acceptance and Sol independent review remain PENDING.

r04l owner live correction (recorded 2026-12-29): all valid r04k-fix3 work, the permanent
original content-card families, original application typography and every protected product field
remain; the r04l amendment in §21.6 applies the five owner-approved MIBOX4 live corrections:
measured six-row TV Home manager viewport and clearance, cleaned Home favorite/recommended channel
card titles with explicit provider resolution quality and visual polish superseding raw
no-cleaning for those two rows only, category-pane header management placement with persistent
scroll clearance, lighter V6 utility divider plus extended verified VOD prefixes AR-MA/AR-ANM-S/
AR-007/AR-POD/AR-SHAM/NF and catalog search presentation, and single-owner TV catalog search
editing focus protection with matched build-79 host performance evidence. Evidence is recorded
under `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l/`; owner visual/behavior/performance
acceptance and Sol independent review remain PENDING and SECTION_PUBLISH requires separate
authorization.

r04l-fix1 bounded Sol independent-review correction (recorded 2026-12-30): all valid r04l work,
the five owner corrections, the four permanent original content-card families, original application
typography and every protected product field remain. The r04l-fix1 amendment in §21.6 closes TV
search IME/focus ownership races, binds explicit search submission to exact current projection
identity, preserves physical Back KeyDown/KeyUp gesture ownership, and corrects Home manager
complete-row geometry counting while preserving original measurements. Evidence is recorded under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l-fix1/`; owner visual/behavior/physical
acceptance and Sol independent review remain PENDING.

r04l-fix2 bounded Sol independent-review correction (recorded 2026-12-30): all valid r04l-fix1
work, the five owner corrections, the four permanent original content-card families, original
application typography and every protected product field remain. The r04l-fix2 amendment in §21.6
binds both explicit IME Search (`KeyboardActions.onSearch`) and Done (`KeyboardActions.onDone`)
actions to the same exact submission handler, captures the immediate final query before
recomposition or projection completion, preserves editing/BACK/hardware re-entry/cancellation and
guards duplicate submission, and corrects Continue Watching regression evidence to observe actual
`v6-history-card` focus with a distinguishing query for both Movies and Series without stale focus
or activation. Evidence is recorded under
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04l-fix2/`; owner visual/behavior/physical
acceptance and Sol independent review remain PENDING.

Status: design direction owner-approved; repository V6 r04h owner physical-review correction candidate
(original content cards and original application typography restored as §21.8 permanent
exceptions) under owner review — **PENDING**. The r04 addenda supersede the earlier TV-only
batch scope: the same Astra V6 direction applies to TV, Phone, Tablet and Foldable across Home,
Movies, Series and the affected shared components/overlays, with actual Android Compose UI
snapshots captured locally from the frozen candidate source (test fixtures confined to test code;
capture and test packages stay off owner devices; unavailable windows marked BLOCKED rather than
PASS). The r04b visual correction records the fixed hero label → title → facts → actions order and
the TV C05 footer clearance; `r04` visual evidence is recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04/`, `r04b` in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04b/`, and the r04d/r04e pre-sign corrections in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04d/`,
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04e/` and the r04f owner-amendment correction in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04f/`, and the r04g owner physical-review
correction in `reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04g/`. Batches 1–5 remain at the **pre-sign visual
gate**: PR publication, official signing and `MIBOX4` installation wait for the recorded owner
visual gate, and merge waits for owner acceptance. Android runtime/device qualification remains
separate and release-blocking; no signing, publication or release authority is implied by this
adoption.

r04k owner-approved corrections (recorded 2026-12-27): all valid r04f–r04j-fix1 work, the four
permanent original content-card families, original application typography and every protected
product field are preserved. The bounded corrections record the measured wider centered TV
management dialog width with complete horizontal ordinary/reorder hint strips (bare-alef copy),
visual-only Home favorite/recommended channel-card polish with build-78 channel naming/metadata
frozen, Movies/Series TV category-pane padding/gap reclamation with per-row measured counts and
single-line built-in labels at preserved grid/card geometry, the type-aware movie/series-only
`AR-IN-S:`/`KRD-S:` display-prefix extension with unchanged channel output, and host-measured
navigation-performance corrections for the production Home/Movies/Series paths. Local
production-Compose visual/interaction/performance evidence is recorded in
`reports/2026/neo4k-horizon-gold-v6-b01/rounds/r04k/`; owner visual/behavior acceptance remains
PENDING and Sol independent review remains PENDING.

## 22. Batch 02 implementation record (2026-12-30)

Scope: NEO 4K Horizon Gold V6 Batch 02 (`neo4k-horizon-gold-v6-b02`, LOCAL_ROUND) implements
P02 Launch and identity, P05 Live, P06 Details and P07 Search/Favorites on official base
`eb817e317b0a8c2012397135fa9f4d5f7d1e4675`. This record is an implementation and evidence
handoff note; it does not grant publication, signing, installation, release or owner visual
acceptance. Owner acceptance remains **PENDING** and independent Sol review remains **PENDING**.

Applied V6 contract:

- Shared approved tokens are exposed through `v6SurfaceColors()` and
  `HulkV6Colors.asLegacySurfacePalette()`; V6 matte canvas, raised/end sheet gradient at 140°
  held at 74%, neutral rule lines, gold action/gold-bright focus and danger roles are used by
  the affected P02/P05/P06/P07 surfaces. Legacy defaults stay intact for unported callers.
- Shared V6 helpers in `V6ScreenSurfaces.kt` own the opaque sheet surface, canvas surface,
  loading screen and centered empty/recovery state. `EntryActionButton`, `EntryNotice` and
  `EntrySwitchVisual` preserve callbacks and semantics with V6 pills, sheets and focus edges.
- Permanent §21.8 exceptions remain in force: original Movie/Series/Channel/Continue Watching
  content-card families and original IBM Plex Sans Arabic typography, sizes and weights are
  not replaced by V6 display fonts or `AstraPosterCard`. V6 applies to surrounding surfaces,
  focus edges, headers, dialogs, metadata, tabs, buttons and empty/loading states.

P02 Launch and identity:

- Boot/profile loading and switching surfaces use the V6 matte canvas and fitted NEO 4K mark.
- Login uses the approved V6 environment, artwork scrim, physically right-anchored login sheet
  on TV/wide windows, V6 fields/options/notices and focus edges; authentication classification,
  field targeting, validation, pairing, subscription QR and input preservation remain in their
  existing owners.
- Pairing and growth QR dialogs use V6 sheet gradients, neutral rules, focus edges and clear
  creating/claimed/consuming/expired/error states; no secret or live payload is added to logs
  or fixtures.
- Profile picker, entry options, profile management/editor, create/edit/delete confirmation,
  profile-limit notice and both PIN/parental owners use V6 sheets, cards, rows, notices and
  focus edges while preserving fail-closed profile/Kids/parental ownership, protected-profile
  rules, cancellation and keypad behavior. Deletion never targets the primary or final
  profile; long profile names wrap instead of truncating required identity.

P05 Live:

- Wide/TV Live uses a persistent vertical category pane with full category names, counts,
  favorites/recent/server rows, management trigger and focus restoration beside the channel
  list and preview; touch/short windows use the existing category drawer. The approval test
  helper `v6LiveCategoryCounts` counts stable identities without rewriting provider category
  names. Category manager, empty/loading/error/offline states, channel rows, preview stage and
  `LiveChannelBrowser` use V6 surfaces while preserving current-versus-focused preview
  identity, stale-preview suppression and favorites/focus handoff ownership.

P06 Details and P07 Search/Favorites:

- Movie/Series polished TV details use the approved landscape composition: artwork physically
  left and reading/action column physically right with compact facts, resume, tabs, related and
  episode trajectories. Touch, Kids, download panel/dialog and related drill-down keep their
  existing models, canonical IDs, callbacks, resume and return behavior while adopting V6
  surfaces, focus edges, headers and states. Series episode download panels use the same V6
  download sheet as movies.
- Global Search composes the shared V6 shell header (including notification entry) with V6
  query field, filters, history/results and loading/empty/cache/offline/error states; cursor,
  first-character/debounce behavior, IME/Back, voice denial feedback, stable result identity
  and route restoration remain in their existing owners. Favorites and its type filters/empty/
  recovery states use V6 surfaces/header while retaining the original card families and
  deterministic removal focus transfer.

Shared shell header performance: the primary tab-label widths are cached deterministically and the
TV/wide header avoids unnecessary subcomposition and width-listener state updates while preserving
the same V6 header, tab underline/focus edge, overflow menu and utility glyph buttons. Header tab
rendering keeps the approved FocusButton visual/semantics contract; the existing source-level
compatibility assertions that named the old header internals were updated to the equivalent
optimized owners in the same Batch 02 scope.

Adaptive and qualification:

- The implementation honors the approved adaptive contract across TV, Phone, Tablet and
  Foldable including window breakpoints, compact/short layouts, safe/IME insets, RTL order,
  long mixed text, font-scale pressure and physical pane order. Qualification evidence records
  the 44 window profiles × 4 font scales matrix, focused behavior tests, production Compose
  visual capture from isolated test fixtures, before/after comparison, and matched baseline
  performance under `reports/2026/neo4k-horizon-gold-v6-b02/rounds/r01/`.
- Capture is authorized only for isolated local lab/test surfaces with synthetic fixtures;
  no owner-device capture, install, signing, release, commit, push, PR or Batch 03/04/05 work
  is performed by this round. Physical-device qualification remains separate and release
  blocking; owner review of the exact candidate remains PENDING.

### r01-fix1 correction amendment (2026-12-30)

Scope: LOCAL_ROUND correction of the Batch 02 r01 candidate on the same official base
`eb817e317b0a8c2012397135fa9f4d5f7d1e4675`; no commit, push, PR, CI, signing, install, merge,
release, version bump or Batch 03/04/05 work. Owner acceptance and independent review remain
**PENDING**; physical qualification remains **NOT RUN (Mode B, release-blocking)**.

- **Frozen content cards (owner clarification):** all existing content cards are frozen:
  Movie, Series, Channel and Continue Watching cards, including dimensions, typography, artwork,
  borders, colors, focus, animations, titles, metadata, quality cues, favorites, interaction,
  formatting and internal spacing. Accepted card implementations were restored byte-for-byte to
  official base `eb817e31` where r01 had modified them (`ChannelListItem`, `BrowserChannelRow`
  and the affected episode/hero poster card internals); the resulting candidate has no card
  function diff against the official base, and `HulkComponents.kt` differs from HEAD only in the
  shared `FocusButton` optimization. Search/Favorites layout consistency is page/container level
  only. Evidence: `evidence/CARD-FREEZE-PROOF.md/.json` and `card-freeze.diff`.
- **Live category management (owner r01-fix1 correction):** Live category management is
  unified with the existing Movies/Series category management panel and centered in the
  viewport on TV/wide surfaces (`CategoryManagerDialog`, `centeredTvPanel = isTv`), preserving
  full provider names, visibility toggles, reorder/commit behavior and focus restoration.
- **Login (owner override):** complete TV login panel is centered horizontally and vertically in
  the usable viewport (tolerance 2.5dp, verified at 960x540, 1280x720 and 1920x1080 including
  150%/200% text and constrained 200% reachability). Cinematic background, logo, typography,
  field dimensions and authentication behavior are preserved. C11 password eye control exposes
  `اظهار كلمة المرور`/`اخفاء كلمة المرور` with state descriptions and preserves masking, cursor,
  focus, field value and submission behavior; compact phones keep their approved layout.
- **Live counts/empty/adaptive:** category counts derive from canonical eligible membership, so
  Recent and the affected 4K category remain stable across repeated switching, overlapping
  categories, favorites/history changes and profile isolation. Empty provider, empty favorites,
  empty recent, zero search matches and failure are distinct states while categories, category
  manager and truthful preview/empty-preview surfaces remain reachable and stale previews are
  suppressed. Expanded touch 840–1059dp landscape uses physical-right channels / physical-left
  preview; wide touch >=1060dp uses three-column Live; book posture splits safe panes around the
  hinge; selection, preview, scroll, focus and playback requests survive resize/rotation.
- **Search keyboard/focus:** the temporary IME-visible editing effect was removed; BACK KeyDown/
  KeyUp is consumed once per sequence; explicit Search/Done IME actions share synchronous latest
  query capture and a duplicate-submit guard; DirectionUp reaches the shell-header route only
  when valid; obsolete rail focus requesters were removed. Production Compose tests exercise the
  actual InputConnection Search/Done actions, rapid Arabic/English typing, immediate submit,
  duplicate actions, cancelled/stale projections, clear/BACK and focus journeys including
  header/mic/filter/results/history/return-from-details.
- **Voice search presentation:** the production `VoiceSearchDelegate`/platform boundary drives a
  V6 in-composition modal overlay (not an injected notice) with listening/progress/cancel/retry,
  permission/denial, unavailable/service/no-match/error and stale-callback rejection states.
  Recognition/permission ownership remains unchanged and tests/captures use only a controlled
  fake platform (no real microphone or private data).
- **Details:** TV Movie/Series title 4-line caps were removed so long Arabic/English/mixed titles
  wrap naturally inside safe scrolling bounds; metadata, actions, tabs, seasons and episodes stay
  reachable at 150%/200%. Season-to-episode playback requests and BACK restoration preserve the
  selected/scrolled episodes context; related/resume/favorites/downloads/Kids owners are intact.
- **Profiles/PIN:** profile deletion confirmation is a true in-composition modal (background
  pointer/scrim consumption, focus group/trap, default cancel, exact origin focus restoration on
  dismiss, duplicate/stale-target rejection) while protected/primary/last/Kids/PIN/lockout/
  isolation rules remain unchanged. The management limit notice
  `وصلت إلى الحد الأقصى لعدد الملفات الشخصية` stays visible at constrained heights and 200%.
- **Visual/traceability/performance:** traceability anchors now resolve to actual functions and
  line numbers in the frozen candidate (fixing HG-014/HG-017 and all rows); identical pairs
  HG-017/HG-293 and HG-083/HG-164 are audited as coverage aliases with distinguishing evidence.
  Matched performance uses fixed actual-interaction workloads (Live category switching, held
  D-pad, channel focus/preview, rapid Search typing/projection, Favorites filter/removal, Details
  tabs/seasons/episodes/BACK) with warmups, alternating matched pairs, median/p95/CPU/allocations
  and interaction quality counters; raw attempts are preserved and host contention is separated
  from reproducible regressions.

### r01-fix2 correction amendment (2026-12-31)

Scope: LOCAL_ROUND owner-directed refinement and Sol technical/visual review corrections on the
same official base `eb817e317b0a8c2012397135fa9f4d5f7d1e4675` and preserved prior candidate
`neo4k-horizon-gold-v6-b02-r01-fix1-94c3e61fe385a13b`; no commit, push, PR, CI, signing, install,
merge, release, version bump or Batch 03/04/05 work. Owner visual/behavior acceptance and Sol
independent review remain **PENDING**; physical qualification remains **NOT RUN (Mode B,
release-blocking)**.

- **Live category presentation (owner refinement):** persistent Live category output and the
  compact drawer both use the accepted Movies/Series `V6CategoryPane` presentation: server
  provider rows use the shared `V6CategoryRow` without any provider TV icon or icon gap; only
  built-in rows keep their existing icons (`كل القنوات`, `المفضلة`, `متابعة المشاهدة`; the
  owner-requested recent label now matches Movies/Series instead of `اخر مشاهدة`); labels are
  physically right, counts share the physical-left edge, `الفئات` is physically right and
  `ادارة الفئات` physically left; catalog adaptive safe/design margins, 1dp utility divider and
  `V6_CATALOG_PANE_GAP_U` on both sides, header/list padding, protected header clearance,
  adaptive `tightSpacing`, complete natural wrapping, focus/selected distinction and canonical
  counts are shared. Provider strings, source symbols, IDs, counts, category order/visibility,
  favorites, recent history, channel rows, preview geometry, playback browser and centered
  management dialog are unchanged.
- **Foldable Live/Details (FIX1 capture corrections):** the Live root uses the existing
  `AbsoluteAlignment.TopLeft` physical-coordinate pattern so book posture places channels in the
  physical-right safe pane, preview in the physical-left safe pane and keeps the category drawer
  reachable; tabletop Live renders the contextual visual surface in the actual upper safe pane
  and interactive content in the lower safe pane. Touch Movie/Series Details resolve actual safe
  pane bounds through `v6LocalPanePlan`: tabletop renders context above and interactive content
  below; book renders context/interactive in separate safe panes; favorite/download/play controls
  and tabs stay fully inside the active safe pane and never cross the simulated hinge.
  Focused details actions survive action-bar layout regrouping on posture resize. Evidence
  corrects the FIX1 mislabeled tabletop font-scale capture (150% vs 100%) and keeps prior
  captures preserved with accurate attribution.
- **Behavioral evidence:** production Compose tests now prove Search field UP reaches the actual
  persistent shell header target and DOWN returns to the exact field; a real scrolled Search
  result opens Details and dispatched BACK restores exact query, filter, item and saved
  viewport index/offset (`NavigationPosition` viewport fields); Favorites removal covers
  successor, previous, final-item filter fallback and failed-removal recovery without stale
  input guard; a non-first scrolled Series episode enters controlled playback and dispatched
  BACK restores exact episode card focus (saveable return target); TV Login at 960x540 @200%
  navigates by D-pad to the submit action and proves full button/label/focus bounds after the
  real scroll.
- **Performance review corrections:** held D-pad measurement records expected and actual stable
  channel IDs for every one of the 16 repeated-key events, boundary markers, exceptions and
  activation counts instead of a single changed boolean; equivalent successful journeys are
  required before any timing comparison, so the prior baseline 900-focus-failure `-74.58%`
  figure is not claimed as a speedup. Bounded matched Login/Search rechecks preserve raw runs
  and honest WATCH/tradeoff classifications; host JVM/Robolectric limits and physical
  performance NOT RUN remain explicit.
- **Card freeze:** the §21.8 permanent card exceptions and the 24-function/two-file byte-identity
  proof remain in force; Search/Favorites refinements remain page/container presentation only.
  Fresh production Compose evidence, side-by-side Movies/Series/Live category comparisons,
  Search/Favorites journeys, corrected fold layouts and the single verified reviewer ZIP live
  under `reports/2026/neo4k-horizon-gold-v6-b02/rounds/r01-fix2/`.

### r02 correction amendment (2027-01-01)

Scope: LOCAL_ROUND owner-approved R02 correction on top of published B02 owner-test HEAD
`0f0f3224f83b558aa390c70d3464c62581a42296` (branch `feature/neo4k-horizon-gold-v6-b02`,
PR #394 MERGE HOLD) reconciled against the official Astra reference merge commit
`f85757ceb6bc1e7dd7ac05a1336b3840f4fb707a` (public `Astra-V6-layout.html` verified byte-identical
outside the five replaced artwork sheets against the original frozen archive
`b200e17b389d6a6d889122e597db189ee5802a6d6a1feb2849a539771cc3ef36`). No commit, push, PR mutation,
CI, signing, install, physical device access, merge, release, version bump or Batch 03/04/05
work. Owner acceptance and Sol independent review remain **PENDING**; physical qualification
remains **NOT RUN (Mode B, release-blocking)**.

- **Protected cards and authorized exceptions:** §21.8 remains in force for Home cards and Home
  channel cards, Movies/Series catalog cards, Continue Watching cards, existing channel-card
  internals, `UniversalPosterCard.kt`, `SeriesPosterCard.kt`, shared `EpisodeBoxedCard` /
  `EpisodeArtworkBadge`, shared `BrowserChannelRow` and all existing content-card typography and
  artwork behavior. R02 changes only the explicitly approved TV episode presentation —
  `DetailsTvEpisodeUnit` (vertical full-width episode rows with `DetailsTvCircleAction`) in
  `DetailsProTvPolishScreens.kt`; shared phone/tablet `EpisodeBoxedCard` stays frozen.
- **Official Astra reference reconciliation:** rendered references (`HG-014`, `HG-028`, `HG-033`,
  `HG-040..047`, `HG-074..083`, `HG-105`, `HG-111`, `HG-192`, `HG-303`) are compared three ways
  (A official Astra HTML render, B published HEAD 0f0f3224 Compose baseline, C corrected production
  Compose) at 960×540 and 1280×720 with phone/tablet/fold checks and recorded in
  `ASTRA-FIDELITY-MATRIX.md`.
- **TV Movie/Series details layout:** artwork physical left 54% / reading column physical right
  49% (`V6_DETAILS_ARTWORK_FRACTION=0.54`, `V6_DETAILS_READING_FRACTION=0.49`) over the near-black
  `#0F0F0F` landscape with the Astra art edge/bottom gradients; story padding 6.8/3.25/3 rem;
  circular arrow-only Back top physical right (2.95 rem); the previous genre/kind eyebrow above
  the title is removed (owner R02 refinement) so the prominent 3.7 rem title starts the reading
  column directly with `detailsTvLongTitle` 2.43 rem/1.6 long-title rule; single
  compact metadata line (rating·year·duration/season count + quality chip); gold pill primary
  «ابدا المشاهدة»/«اكمل المشاهدة» (3.38 rem, 1.08 rem text) with circular Favorite plus circular
  Download (movie) or accessible bell (series); lightweight saved-progress bar + «توقفت عند»
  timestamp (series adds season/episode); lightweight right-aligned tabs with 3dp gold underline;
  Astra synopsis (1.16 rem/1.95) and two-column facts grid (`.87/.41 rem`, separators) whose
  truthful fields are restored to the prior information set (movie: اسم الفلم، التصنيف، المدة،
  الجودة، التقييم، سنة العرض، الاخراج، البطولة; series also adds المواسم and الحلقات alongside
  الجودة and تاريخ العرض); related
  tab uses a 3-column vertical grid preserving frozen card internals/callbacks; no boxed/extra
  logo, no auto-scroll on tab selection.
- **Episode presentation:** vertical full-width horizontal rows (cancelling the R02 two-column
  grid): physical right 8.7 rem 16:9 thumbnail with centered play circle and bottom progress,
  middle episode number + cleaned title (`detailsTvUsefulEpisodeTitle`) + Arabic-minute duration
  and watch state, physical left 2.95 rem circular download/state action with accessible
  state+percentage caption; subtle 1px separators; season selector pills use Arabic ordinal labels
  (`detailsTvSeasonTitle`, 2.32 rem tall); no repeated «الحلقات» heading or episode-count clutter.
  Download/cancel/retry/delete remain reachable through the existing actions/panel; D-pad season/
  row/action handoffs, lazy reveal, returning-playback focus restoration and target-episode scroll
  remain. Phone/tablet keep shared `EpisodeBoxedCard`.
- **Duration correctness:** `VodDurationText.kt` remains the shared unit-aware parser/formatter
  (bare numeric duration/runtime = provider minutes, explicit seconds fields/units and colon
  formats unit-correct; `133` -> `2h 13m`); episode-row durations use Astra compact Arabic-minute
  labels (`٤٢ د`).
- **Live/Movies/Series catalogues:** keep 24/36/40 TV Live widths (`liveTvPaneWidthsDp`), snap rows,
  40dp centered preview actions, frozen cards; provider category rows remain without icons while
  the three application categories keep their icons; a subtle 1dp horizontal separator now sits
  between application and provider categories in Live, Movies and Series panes.
- **Search:** TV composition follows Astra: right-aligned 1.72 rem «البحث» title, centered 53 rem
  search bar with dense 3.45 rem field, neutral leading search glyph at physical right with
  breathing gap, clear X at physical left, and external 2.95 rem microphone circle at physical
  left; idle history is a centered 47 rem list of rows (clock+title right, independent «ازالة» X
  left, subtle separators) under
  «عمليات البحث الاخيرة» with compact «مسح السجل» button, not cards; query results use
  `AstraTvCountedTextTabs` (الكل/افلام/مسلسلات/قنوات with real counts, gold underline) and a
  7-column frozen-card grid (`10.6 rem` cells, 1.1 rem column / 1.5 rem row gaps); empty/loading
  states are plain centered gold glyph + copy. Mobile/tablet paths retain their accepted compact
  projections and shared focus/reveal ownership.
- **Favorites:** item count stays beside «المفضلة» (existing owner override), subtitle removed;
  filters become `FavoritesTypeFilterBar` counted text tabs (الكل/افلام/مسلسلات/قنوات) with
  3dp gold underline and selected semantics; compact 960×540 TV keeps four balanced columns
  (`favoritesTvMinCellWidthDp=200dp`) with Astra outer margins (`tvSectionOuterMarginDp` =
  3.25 rem = 35.75dp at 960 / 46.22dp at 1280) and a plain centered gold-heart empty state.
- **Profile picker:** near-black `#0F0F0F` TV background, centered 8 rem gold NEO logo, heading
  exactly «من يشاهد الان؟» (2.35 rem, no subtitle), centered horizontal `FlowRow` of 10.6 rem
  items with 36%-radius rounded-square 8.5 rem avatars/add tile, bold 1.19 rem names and muted
  0.86 rem statuses (kids/PIN protected/primary) preserving real identity, Kids/PIN/primary and
  active-profile focus; no oversized inactive rings; compact dark pill buttons «ادارة الملفات»
  (edit icon) and «خيارات الدخول» (sliders icon); complete centered vertical fit/scroll at
  accessibility scales; optional circular Back arrow appears only when existing app navigation
  passes `onBack` (profile-switch dismissal route), not on initial profile selection. Phone keeps
  the accepted grid column policy with rounded-square avatars and centered fit; PIN/Kids/
  management/entry-options behavior unchanged.
- **Premium cinematic TV Login (appended owner direction, latest owner clarification):** the
  existing R02 cinematic poster-wall background, balanced scrim, translucent charcoal panel with
  subtle gold border, compact field geometry, single-row secondary actions with «اشتراك جديد»
  right / «الدخول السريع» left, Remember on physical right, semantic notice tones and two-line
  reserved wrapping are preserved; the login box is centered in the usable viewport, the title
  «تسجيل الدخول» and subtitle «ادخل بيانات اشتراكك للمتابعة» are both shown and centered, and the
  background is not changed. Quick Login/pairing and all focus/error/validation/persistence
  ownership remain intact; errors never clip controls or strand focus.
- **Evidence boundary:** R02 uses local production-Compose synthetic-fixture captures only
  (960×540/1280×720 TV, 150%/200%, Phone/Tablet/Fold, before/after originals, panels/closeups,
  offline gallery, `ASTRA-FIDELITY-MATRIX.md`) and bounded matched performance checks; physical
  device captures remain OFF/NOT RUN and acceptance stays PENDING.

### r02-fix2 amendment — search performance, fair evidence and app-wide display-name cleanup (2027-01-01)

- **Search uniqueness and projections:** `buildSmartSearchIndex` owns unique stable `${type}:${id}`
  entries (same-type duplicates collapse; shared IDs across types stay distinct). Query projection
  scans that unique index without a second per-query `HashSet`/string-key pass while preserving
  cancellation, deterministic ranking/order, independent ALL/MOVIE/SERIES/LIVE projections,
  48-per-rank and 120-overall caps, counts and unfiltered active-profile history.
- **Shared display-only name cleanup:** `HulkTheme.kt` owns one lightweight idempotent policy used
  by `v6DisplayText`/`v6DisplayTitle`/`v6DisplayChannelName`/new `v6DisplayCategoryName` and the
  Home channel-card presentation. It removes verified provider/country/language/code metadata tags
  at leading/trailing/stacked positions (colon, pipe, slash, brackets, spacing and direction-mark
  variations), confirmed Arabic/English language-name prefixes, decorative geometric provider
  noise and orphan separators/empty brackets before bidi isolation/measurement; it preserves
  meaningful emoji/grapheme sequences, natural titles/punctuation, years, numbers, quality
  presentation and raw data/search/sort/identity. Provider categories use the same policy in Live,
  Movies, Series, drawers and management dialogs; no new provider-category icons are introduced.
- **Evidence correction:** the FIX2 reviewer evidence reports protected Voice Search listening copy
  exactly as authored (`أستمع إليك…`) and captures the true eighth Search result «دراما 06» through
  actual D-pad navigation at both TV sizes. The synthetic two-line Login error is exercised inside
  the complete production Login form through an internal test-only notice seam (production default
  unchanged) across 960×540/1280×720 and 100%/150%/200%.
- **Fair performance and metadata:** FIX1-vs-FIX2 five alternating pairs measure projection, index,
  large display cleanup, Search UI and Login 1280 separately; historical PR HEAD comparison is
  retained separately. Official Astra reference merge `f85757ce…` is recorded distinctly from PR
  #394 HEAD `0f0f3224…`, including corrected `remote_official_head` metadata.

### r02-fix3 amendment — display cleanup correction and owner Live TV Astra fidelity (2027-01-01)

- **Shared display formatter correction (display-only):** the unified formatter in `HulkTheme.kt`
  replaces the FIX2 multi-regex greedy pipeline with one context-aware manual scanner and a safe
  fast path for ordinary clean names (no metadata delimiters/decorations/whitespace anomalies
  return the raw string with zero regex work). Verified provider/country/language tags are removed
  only in metadata context (leading/stacked tags around emoji/decoration, trailing separator/pipe
  stacks, bracketed metadata and delimited internal source tags) so quality tokens
  (`HD/FHD/UHD/4K/8K`), bracketed quality (`[4K]`, `(FHD)`), channel numbers, years, natural words
  and punctuation are preserved; trailing metadata after quality (`⚽ BEIN SPORTS 8K |AR`,
  `TNT SPORTS 3 HD |AR`, `BBC Arabic |AR`, `⚽ BEIN SPORTS SA |AR`) and internal natural colons
  (`All In: The Fight for Democracy`) plus quality pairs (`SPORTS HD/4K`) are handled correctly.
  Bracketed quality is never stripped as metadata. Decoration removal runs before metadata parsing
  so `⚽ AR ▼ | BEIN` resolves to `⚽ BEIN`; confirmed redundant decorative bullets adjacent to
  meaningful emoji (`⚽• BEIN SPORTS |AR`) are removed without disturbing meaningful content.
  Meaningful emoji/flags/ZWJ/variation selectors remain intact, cleaning precedes bidi/measurement,
  and `clean(clean(x)) == clean(x)` is enforced. Raw values, IDs, URLs, playback, search indexing,
  sorting/ranking/filtering, favorites/history and item identity are never mutated or merged.
  `MainShellScreen` provider category rows pass raw `category.name` to `V6CategoryRow`, which owns
  the single display binding (no double cleaning). Regression coverage preserves all 18 owner
  examples and adds Sol's 10 required cases plus the 60-case cross-product
  `HD/FHD/UHD/4K/8K × AR/UK/SA/EN` across leading, trailing-after-quality and bracketed-quality
  forms for title/channel/category and Home quality presentation. Formatter performance is checked
  in bounded matched FIX2-vs-FIX3 formatter workloads (large prefixed catalog, clean fast path and
  corrected-case corpus) with raw elapsed/CPU/alloc samples.
- **Owner Live TV Astra amendment (explicitly supersedes conflicting TV Live 24/36/40 geometry,
  preview action buttons and no-layout-change restrictions ONLY for the main TV Live catalogue):**
  the TV Live page follows the owner-approved `NEO4K-ASTRA-LIVE-TV.html` amendments and official
  Astra `Astra-V6-layout.html` (HG-014/015/016): physical right category pane `17U` with the
  accepted application categories (كل القنوات / المفضلة / متابعة المشاهدة), icons, real counts and
  one subtle separator before provider categories (no generated provider icons); outer gap
  `2.35U`; centre lightweight channel rows with physical right-to-left anatomy (two-digit position
  number, real channel logo tile, cleaned display name with preserved quality, gold waveform
  indicator only for the actually playing channel, favorite heart at the physical left) using
  subtle separators and a focused gold-tinted row treatment. The display header shows the actual
  selected category title and associated channel count with Search and Refresh aligned to the
  reference and retaining existing functionality. The physical-left preview is **image only**:
  large responsive 16:9 artwork with Astra rounded corners (`1.6U`) and a red «مباشر» pill with
  the existing `v6_ic_livecircle` icon at the physical top-right; no channel name, number/logo,
  secondary text, «بث مباشر», play/watch/favorite/last-channel controls or floating play, and no
  focusable/clickable preview target or obsolete play/favorite requester. Channel artwork keeps
  aspect ratio with a contained fallback; no inline video/autoplay/streaming is introduced.
  Remote: UP/DOWN moves channel focus and updates the artwork preview only; the first short
  OK/ENTER opens the exact focused channel once through the existing `onOpen` path; long OK
  preserves favorite toggle/removal without accidental KeyUp playback; BACK uses existing
  navigation ownership to restore originating category, channel focus and scroll position. The
  waveform (`v6_ic_wave`) is driven only by actual playback-session identity (controlled synthetic
  playback state in verification; never inferred from focus, preview selection, favorites,
  remembered channel, history or last played), animates its tiny draw layer gently without
  per-frame list recomposition, and respects reduced-motion. Phone/tablet/foldable Live behavior,
  Home/Movies/Series/Search/Favorites/Login/Profiles/Details/Episodes and all protected card
  functions remain unchanged/frozen; the in-player channel browser remains explicitly deferred to
  the Player phase with only its shared display cleanup preserved.

### r02-fix4 amendment — Sol independent review corrections (2027-01-02)

Bounded LOCAL_ROUND correction on PR #394 HEAD `0f0f3224f83b558aa390c70d3464c62581a42296`
preserving frozen FIX3 (`neo4k-horizon-gold-v6-b02-r02-fix3-c8afc2683f9ab3af`, manifest
`c8afc2683f9ab3af94c169a8560dfd58ec8cc520af882fd8e3d4d4961b652b14`), approved Live TV Astra
geometry/rows/badge/remote ownership, protected cards and the `DetailsTvEpisodeUnit` exception.
No commit, push, PR mutation, CI, signing, install, physical capture/device access, version bump,
merge, release or Batch 03 work.

- **Display-name contextual parsing (display-only):** `HulkTheme.kt` preserves natural title words
  regardless of title capitalization (`All In`, `Let It Be`, `ALL IN: THE FIGHT FOR DEMOCRACY`) by
  requiring explicit metadata context for natural-word/prefix tags and excluding natural title
  words from unpreceded trailing stacks and embedded colon tags; strips metadata adjacent to
  trailing meaningful emoji (`BEIN SPORTS 8K |AR ⚽` → `BEIN SPORTS 8K ⚽`) while preserving emoji
  clusters; preserves legitimate compound quality expressions (`HD/4K SPORTS |AR` →
  `HD/4K SPORTS`, `SPORTS HD/4K`) instead of treating the leading quality slash as a prefix
  separator; and preserves intervening legitimate content between multiple embedded tags
  (`HD amz UK: TNT SPORTS 3 AR: 4K` → `HD amz TNT SPORTS 3 4K`). Authorized leading provider-prefix
  grammar, all FIX3/owner/Sol examples including `⚽ BEIN SPORTS SA |AR` → `⚽ BEIN SPORTS`, raw
  data/IDs/search/playback/identity, quality/numbers/years/punctuation/meaningful emoji and
  idempotence across shared display entry points remain intact.
- **Main TV Live preview artwork:** `LiveTvPreviewPane` uses legitimate `item.backdropUrl` artwork
  first (contained, 16:9, existing Astra radius/background), falls back to contained `item.posterUrl`
  on absence/failure, then the existing local fallback. The channel row keeps its existing
  `item.posterUrl` logo tile. Image requests are keyed by channel + active artwork URL so rapid
  channel changes dispose the prior painter/request and cannot paint stale artwork. Preview stays
  image-only, non-focusable and buttonless; no metadata service, inline playback, autoplay,
  decoder warm-up or stream connection is added.
- **TV Favorites empty state:** TV uses one accurate remote instruction
  «اضغط مطولا على OK لحفظ القناة في المفضلة» in the channel pane; the preview empty pane does not
  duplicate it. Touch/phone copy «اضغط على القلب في اي قناة لحفظها هنا» and existing remote gesture
  ownership remain unchanged.
- **Remote/focus warning correction:** the FIX3 `FocusRequester is not initialized` warning during
  Favorites row removal was traced to a production handoff racing the post-removal layout: focus
  was requested before the surviving row's `channelRequester` was attached. TV Live now waits on
  the real `LazyColumn` layout signal for the exact post-update item count/key/visible target row
  before requesting channel focus, in both removal handoff and category/entry focus paths; no
  warning is suppressed. Verification covers short OK/ENTER once, full held long-press
  DOWN/repeats/UP toggle once without playback, Favorites next/previous focus handoff and final
  item removal, genuine held D-pad repeat expected/actual IDs, non-default category scrolled
  channel open/BACK through navigation ownership with restored category/focus/visible scroll,
  no false waveform from focus/history, controlled playback waveform and reduced motion.
- **Evidence:** focused production-Compose before/after captures (frozen FIX3 B vs FIX4 C) for wide
  backdrop versus row logo, poster/local/artwork-failure fallback, rapid changes, empty Favorites
  and affected display-name surfaces; bounded matched FIX3-vs-FIX4 formatter and Live
  navigation/preview performance samples; raw logs, hashes, manifest/VERIFY, and bounded hulkapp
  access proof live under `reports/2026/neo4k-horizon-gold-v6-b02/rounds/r02-fix4/`.
  Physical-device qualification remains **NOT RUN (Mode B, release-blocking)**, owner visual
  acceptance **PENDING**, and Sol independent review **PENDING — STOP for Sol**.

### r02-fix5 amendment — TV Live exact viewport restoration (2027-01-02)

Bounded LOCAL_ROUND F2 production correction on PR #394 HEAD
`0f0f3224f83b558aa390c70d3464c62581a42296`, preserving frozen FIX4
(`neo4k-horizon-gold-v6-b02-r02-fix4-c96697f362d30a27`, manifest
`c96697f362d30a2742c9e6b851ae615dfde3c2960f61df7ec85d89f905c77956`), all FIX4 corrections
(display cleanup, TV Live preview artwork/fallback/rapid changes, empty Favorites copy,
focus-warning fix, long-OK favorite-only), the owner-amended TV Live Astra layout and all
protected cards/fonts/colors/RTL/touch behavior. No player redesign, in-player browser,
dependencies, versions, signing, merge, release or Batch 03 work.

- **TV Live viewport memory:** `NavigationPosition` retains the focused channel identity
  (`itemKey`/`itemIndex`) separately from an optional exact first-visible snapshot
  (`viewportItemKey`, `viewportItemIndex`, `viewportItemScrollOffset`, `viewportContextKey`,
  `viewportLayoutKey`). TV Live captures the actual `LazyListState` first-visible stable key/index
  and pixel offset only at departure (short OK open path and composition departure); it never
  writes viewport state per frame and never overwrites the focused channel identity.
- **Restoration and invalidation:** on TV Live entry, after the exact projection is available and
  laid out, an existing snapshot restores the saved first-visible index+offset (and focused row)
  only when profile/category/query context, layout viewport/font signature, saved index/key and
  focused item membership all match. An incompatible/stale snapshot is cleared and the existing
  safe focused-row fallback/reveal runs (changed category, unavailable saved item, favorite removal,
  list membership or layout change). Focus is requested only after the target row is laid out;
  a bounded restoration-only bring-into-view suppression prevents focus restoration from
  overriding the restored viewport and is reset in `finally`/cancellation. No arbitrary delays,
  hardcoded indices, permanent scroll locks or shared-default changes.
- **Owner amendment LIVE-01 — centered preview group (2027-01-02):** the TV Live catalogue keeps
  the approved three-column geometry/header positions and centers the complete physical-left
  preview group (artwork plus passive remote hints below it) vertically as one unit inside the
  available preview pane below the header, using measured constraints/adaptive sizing rather than
  fixed screenshot coordinates. Artwork width, 16:9 ratio, Astra corners, backdrop→contained
  poster→local fallback identity and the physical top-right red «مباشر» badge remain unchanged;
  the artwork node itself stays image-only.
- **Owner amendment LIVE-02 — TV Live remote hints (2027-01-02):** directly below the artwork,
  outside the image, a passive contextual strip reuses `RemoteHintStrip`/`RemoteHintItem` visual
  defaults and keycap placement with exactly two groups at a time: playback physically right
  `RemoteHintItem("OK", "تشغيل القناة")`, and favorite physically left derived from the actual
  focused channel and authoritative membership (`RemoteHintItem("OK", "اضافة الى المفضلة",
  qualifier = "مطولا")` when not favorited; `RemoteHintItem("OK", "ازالة من المفضلة",
  qualifier = "مطولا")` when favorited). It updates immediately after navigation/favorite
  mutation, hides for empty/unavailable/loading-without-content/non-channel focus (reserving the
  last/measured slot height so the centered artwork does not jump), adds no animation, clickable
  actions, buttons or D-pad focus stops, and supersedes only the earlier prohibition on passive
  instructional text below the artwork. First short OK opens once, long OK toggles favorite once
  without playback, favorite removal handoff, empty-state deduplication, F2 viewport restoration,
  waveform/session identity, RTL, card/font/display protections and touch surfaces are preserved.
- **Evidence:** focused production navigation regression (F2-A 960x540 production HulkApp/
  HulkViewModel round trip, F2-B independent actual-`LazyListState`/unclipped-geometry assertion
  including partial non-zero offset and 1280x720 another channel, F2-C changed category,
  unavailable saved item, favorite removal/long-OK, repeated navigation, user departure during
  restoration and layout-change invalidation), with the strengthened assertion demonstrated to
  reject frozen FIX4 and pass the corrected candidate; LIVE-01/02 production Compose evidence at
  960x540/1280x720 and 100/150/200% font scales with measured bounds, exact hint text/order,
  held-OK mutation, visibility states and zero new focus stops/warnings; raw logs/failures,
  compatibility/static gates and bounded hulkapp proof live under
  `reports/2026/neo4k-horizon-gold-v6-b02/rounds/r02-fix5/`.
  P2 remains verified on FIX4 by reused hash; G2 remains UNKNOWN. Physical-device qualification
  remains **NOT RUN (Mode B, release-blocking)**, owner acceptance **PENDING**, and Sol independent
  review **PENDING — STOP for Sol**.
