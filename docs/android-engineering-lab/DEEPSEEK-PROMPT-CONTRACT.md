# HULK SA Android — DeepSeek Task Prompt Contract

Revised 2027-01-02 · Source review, test design and acceptance before handoff.

This is the adopted task-packet method for ChatGPT / Sol coordination and the normal
OpenCode / DeepSeek executor. Read it explicitly before drafting or executing a substantive
Implementation/Correction packet. Referencing a filename does not load its contents.

Current owner instructions define scope and may narrow the standing implementation workflow
in root `AGENTS.md`. This method grants no additional authority. Read the live
`TASK-EXECUTION-CONTRACT.md` and `DEEPSEEK-EVIDENCE-CONTRACT.md`, applicable override, lab,
physical and subsystem contracts; for UI also read the shared design contract explicitly;
do not replace them with copied chat text, research, or template examples.

## 1. One bounded result

- Write the executor handoff in English in one copyable code block. Preserve Arabic labels exactly.
- State NEW or RESUME. NEW starts a genuinely new atomic task at the verified official HEAD.
  RESUME preserves the existing task/worktree/branch/PR, accepted changes and valid evidence.
- Lead with the owner's observed problem and exact requested result. Separate the symptom from
  the source-confirmed cause; do not infer dp values from a photograph.
- Identify the exact screen/element, property or inseparable behavior, and a verified target
  value/adaptive expression or exact accepted source reference for the executor to resolve.
- Preserve accepted neighbors, dimensions, text, assets, callbacks, state and focus ownership.
  Do not add unrequested resizing, truncation, font/color changes or a general redesign.
- Include relevant normal/focused/selected states. For ambiguous RTL, state physical left/right.
  Resolve incompatible requirements before execution; do not silently choose ellipsis or scaling.
- Supersede only conflicting old instructions. Do not restart completed work or replay old examples.

### 1.1 Sol reviews before writing the packet

1. Identify the source being judged. Distinguish the official reference, PR head, frozen
   candidate and any later local edits. Inspect the relevant live contracts and owner decisions.
   On RESUME, check the prior manifest, round delta, accumulated diff and actual changed source.
   Resolve any stale acceptance or conflict at the affected property only.
2. Trace the input through the authoritative owner to the user-visible effect. Read affected
   callers, shared defaults, state restoration and test helpers. Open the relevant original
   reports, including output, warnings and failed attempts. Inspect available authorized images
   at the claimed state. Identify exactly where prior proof stops.
3. Define each correction and its test together. Ask which incorrect implementation could still
   pass the proposed check. Change the setup or assertion until it separates those outcomes.
   Check common failure paths together within the approved scope. Retain working neighbors.
4. Put only actionable findings in the packet. Mark unavailable facts and give a precise
   read-only verification step to the executor. If causality is uncertain, diagnose first.
   Correct a proven in-scope cause in the same round when authorized. If evidence alone is weak,
   repair the test or record first. Never prescribe a speculative production edit.

For migrated V6 UI, use [shared UI §21](../design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md).
Name the [state ID](../design/shared-ui/astra-v6/states.md), mode and state data. Open the
[Astra prototype](../design/shared-ui/astra-v6/Astra-V6-layout.html) as specified before implementation
and review. Compare the app viewport. Record owner overrides, protected card/typography exceptions
and any rendering limit. The public edition uses neutral art. Use the approved original for crop
or image decisions. A reference never grants capture authority.

## 2. Live fields and authority

Include NEW/RESUME, LOCAL_ROUND or SECTION_PUBLISH, section/round/candidate identity, the target
repository/task/branch/PR when present, expected SHA when verified, approved source and
physical scope, acceptance conditions, checks, current deferrals and completion boundary.
Give the verified absolute task-worktree path, branch and relevant source/candidate identity.
Require OpenCode to start there, actual cwd/root/branch/HEAD/full-diff verification before writes
and after material steering, reuse for all corrections/new chats, one writer and a clean official
canonical anchor under the lab README section 3. If the path is not yet verified, make safe task
discovery the first action; do not invent a path, create a replacement task or edit from elsewhere.
The working-directory rule creates no new CI workflow, publication or destructive-cleanup authority.
Mark executor verification outstanding when a live fact is unavailable to the coordinator.
Resolve discoverable facts from GitHub, the task checkout or approved devices; never invent
identifiers, paths, device addresses, versions, signer identity or results.

No unresolved template placeholders may be sent. Ask the owner only for a missing decision or
materially different interpretation that safe inspection cannot resolve. An intent note in the
task record is not a new approval gate.

Use only relevant references. Outside the code block, identify the reference used and list exact
attachment filenames only when needed. Prefer already accessible GitHub/VPS evidence. Image
interpretation requires actual image access; a path string is not proof of image delivery.
Keep model/provider research dated and separate; it authorizes no configuration or tool changes.

### 2.1 OpenCode handoff

Lead with outcome and identity. Follow with source findings, permitted changes, protected
behavior, acceptance cases, execution limits and delivery. Read the applicable instructions.
Reference them concisely instead of copying their full history. On
steering or context loss, resume from the current task record and the last verified checkpoint.
Do not replace a packet already in progress simply because this method changed.

When the owner specifies a model, state it exactly. Verify the active session's non-secret
provider/model, OpenCode version and relevant mode or image route where accessible. Distinguish
a configured alias from a verified serving version. Report uncertainty or mismatch. Do not
substitute models, change settings, run `/init` or grant tools additional permissions.
Independent reads can be grouped. Keep one writer and serialize heavy work under the lab rules.

### 2.2 Specify tests and acceptance before dispatch

Give each material result a short ID. Use the same ID in the packet, actual check and result.
Use concise lines or a table in the existing records. This adds no separate file or approval step.

| Define before execution | Record at verification |
| --- | --- |
| Rule, source owner and observable defect or requested change | Actual affected source and reviewed change, or proof no edit was needed |
| Distinguishing initial state, fixture and exact event sequence | Actual input, exercised production path, surface and limits of any substitute |
| Independent expected value, count, key or bounds and forbidden side effect | Observed values, status, original report or trace path and candidate/run identity |

For a regression, prefer the same focused check on the broken input and the correction. If a
prior run is unsafe, unavailable or unnecessary, cite the existing failure or explain which
wrong outcome the check rejects. Derive expectations from the owner rule, accepted source or
independent fixture. Computing expected output with the function under test proves nothing.
Specify the smallest affected regression set and the approved surface for each claim.
Label required checks, diagnostics and explicit deferrals separately. When a surface is unavailable,
state which claim remains unverified. A lower-level substitute cannot close that claim.

Select relevant cases only. These examples illustrate test design, without adding product scope.

| Claim | Minimum distinguishing evidence |
| --- | --- |
| Held remote input | Initial DOWN, repeat events for the same press, final UP. Check expected vs actual IDs and action counts through release. Separate taps prove taps only. |
| Navigation return | Start away from defaults. Enter via the production route and send BACK. Check category, item, focus and viewport where required. A callback count proves dispatch. Remounting alone proves restoration only at that boundary. |
| Correct preview or async result | Use different sources for thumbnail and artwork, and different items. Complete the older request last. Assert the winning identity, error fallback and absence of stale output or unintended activation. |
| Layout or focus | Measure actual bounds, text and focus ring inside the usable viewport. Include the affected error, scroll or font-scale state. An existing node can still be clipped. |
| Display transformation | Pair removable metadata with natural words, punctuation, quality and emoji. Assert exact output, repeated application where required, unchanged raw identity and affected consumers. Exercise production code. |
| Performance | Predeclare the comparator, equivalent completed work, timing boundaries, samples, decision rule and applicable limits. Preserve raw runs and tails. Do not transfer a helper benchmark to UI or infer device speed from host timings. |

### 2.3 Token efficiency for Sol and DeepSeek

- Read required contracts and evidence. Target affected paths, symbols and test cases.
  Reuse verified reads within the same context while inputs are unchanged. Recheck live
  facts and reload affected sources after changes or context loss.
- Send one concise packet for related fixes. On RESUME, keep the current scope, protections,
  acceptance IDs and remaining work. Reference accessible records by path instead of
  replaying chat, logs or entire files. Supply essential context the recipient cannot access.
- Keep progress brief and flag blockers promptly. Preserve full original logs in task evidence.
  In chat, give the decisive excerpt, observed values and evidence paths. Keep all required
  final report fields, including failures, retries and unverified results.
- Resolve in-scope defects in the same round under §3.1. Reuse valid unaffected evidence
  with provenance. Repeat affected checks and run every required gate. Never trade away
  verification, independent review or evidence to save tokens. Claim savings only if measured.

### 2.4 Adaptive UI scope

For UI packets apply [shared UI §21.5.1](../design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md#2151-adaptive-acceptance)
to migrated surfaces. For other surfaces use the applicable accepted design. Before edits,
link each acceptance ID to the affected screen, state, window, input and expected behavior.
State which cases are mandatory now and which belong to section or release review. Group
identical cases by reference in the existing records. If the task branch lags, identify the
applicable official revision and state the current owner requirements without moving the branch.

- **Focused LOCAL_ROUND.** Trace shared callers. Exercise the changed path and affected
  regressions across the families it reaches. A TV-only fix can stay focused after verifying
  touch isolation. A shared change needs coverage on affected touch and TV paths.
- **Before requesting full section acceptance.** Reconcile all in-scope screens and supported
  families against the frozen candidate under [evidence §2.1](DEEPSEEK-EVIDENCE-CONTRACT.md#21-adaptive-ui-coverage).
  Reuse proven unchanged cases. Run the missing authorized checks and group related defects.
  Withhold full technical acceptance while any required section case fails, remains untested
  or lacks proof. A focused PASS applies only to the cases exercised.

These checks do not reopen an active packet, expand edit scope or authorize captures,
device access, publication or release. Keep all existing phase gates.

## 3. Complete the declared phase

LOCAL_ROUND is the default for iterative section work:
1. Verify live authority/task/worktree/remote state; preserve valid accumulated local work.
2. Trace the active source owner/cause, make the bounded correction and review both round and section diff.
3. Run relevant focused local checks and affected regressions; record current bounded deferrals.
4. Freeze the local candidate with base HEAD, dirty state, diff/source hashes; build and refresh only
   applicable approved surfaces under the physical contract, preserving data.
5. Perform bounded technical verification and prepare one complete self-contained reviewer ZIP
   under DEEPSEEK-EVIDENCE-CONTRACT, with full archive SHA-256 in the response, no sidecar.
6. Report local technical verdict and exact-candidate owner review status. Keep accepted local changes.
   No automatic commit/push/PR/CI for each correction and no clean-HEAD claim for dirty source.

SECTION_PUBLISH follows owner section acceptance/completion or an explicitly requested standalone
publication task:
1. Review accumulated accepted scope and run final applicable regression/documentation gates.
2. Bind final artifacts/evidence to immutable source; retain a proven matching dirty build without
   relabeling it, or rebuild affected inputs.
3. Make one coherent section commit, normal fast-forward push and one section PR; verify remote
   heads and honor existing Git/overlap/CI stop rules.
4. Follow triggered checks to final; diagnose first causal failures and fix only in-scope defects.
   Path-filtered CI is NOT RUN, not PASS. Documentation-only publication has no Android build/refresh.
5. Deliver one factual final report and complete evidence archive. Merge/signing/tag/release remain
   separate protected actions.

Read the execution contract for phase completion. Existing authority does not need another approval.
Persistence never overrides STOP, a real external dependency or protected-action limits.
A referenced skill's older commit/push language cannot expand LOCAL_ROUND into publication.

### 3.1 Close in-scope failures in this round

Run the most discriminating check first. Correct supported in-scope failures under the existing
authority, then check affected neighbors. Separate product, test, infrastructure and baseline
failures. Keep failed attempts. Do not retry an unchanged product assertion to obtain a pass,
weaken a threshold, suppress warnings or select favorable samples. Explain material warnings
against the affected criterion. Preserve unresolved uncertainty.

Freeze before final evidence. After edits, re-freeze and repeat affected checks. Reuse only
proven unaffected evidence with original attribution. Reconcile each mandatory ID against its
original evidence, including skipped cases and failures, before packaging. Report the precise
missing dependency if a required path cannot run. Continue independent authorized work. Follow
the execution contract's STOP rules and verdicts. This does not require full gates per small edit.

## 4. Capture and runtime boundary

Screenshots, recordings, frame extraction, montages, screenshot comparison and visual journeys
are OFF unless the owner explicitly authorizes them for the current task. Do not infer permission
from a UI edit, ADB availability, installation, a roadmap gate or a missing capture.

Perform only bounded runtime checks needed for the changed technical contract. Do not run the
capture/open/compare/rebuild loop or a full device/screen census for a routine correction.
Missing captures alone do not block routine technical completion. Record automated visual
validation as `NOT RUN — CAPTURE NOT AUTHORIZED`; owner review defaults to PENDING.
Record ACCEPTED or REJECTED only from an actual owner decision for the exact candidate/scope.
Full visual/release qualification remains unproven until its separately authorized evidence exists.

## 5. Packet and report checklist

A packet must explicitly require the single complete reviewer ZIP from its first delivery, not
only say "attach evidence". Include required source/input/diff identity, original focused/full check
reports supporting claimed totals, logs/failures/retries, applicable artifact/device evidence and
essential referenced files. Require CRC/hash/exact-coverage AND content-completeness validation,
bounded hulkapp access, and filename/absolute path/bytes/full ZIP SHA-256 in the response. No second
ZIP or checksum sidecar. Missing essential records must be explicit BLOCKED delivery, never complete.
Require packaged pre-finalization export-path access proof and a separate actual read/hash check
of the final immutable ZIP; report the latter without changing archive contents. Follow evidence
contract sections 5–6 rather than requesting a self-referential final-check record inside the ZIP.

If physical refresh is in scope, explicitly require the owner's existing final signed official app
`sa.hulksa.player`, same package/same installed signer, `adb install -r` and preserved data under
PHYSICAL-ENGINEERING-INSTANCES. No Preview/Benchmark/debug/test or other package installation;
no inferred signing/CI authority. A source-only task remains source-only.

A filled packet contains only relevant fields:

- title/type and NEW or RESUME;
- owner observation, exact target and requested result;
- verified live target and explicitly outstanding verification;
- allowed change, preserved work and superseded instructions;
- concrete acceptance criteria and relevant states;
- source/check/build/install/Git/CI scope, current deferrals and capture policy;
- stop conditions, durable evidence location and completion boundary.

The report records cause/uncertainty, changed files, exact candidate/commit/PR, actual checks,
build/APK and installation/launch outcomes, CI conclusion, NOT RUN/BLOCKED items, owner acceptance
and residual risk. Attribute each result to its actor. Builds and CI do not establish visual
acceptance, universal device coverage, decoded media or production readiness.

Sol independently checks the exported candidate, diff, actual test paths, reported values and
evidence against each required ID before recommending acceptance. Separate missing proof from
a demonstrated product defect. Consolidate confirmed related findings into one bounded RESUME
when needed. Preserve accepted results and do not issue another task solely to restate a PASS.
