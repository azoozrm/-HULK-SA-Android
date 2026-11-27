# HULK SA Android — Release Signing Qualification

تاريخ التحديث: 2026-11-27 UTC

## Current physical qualification (2026-11-27)

`MIBOX4` is the permanent official physical release-qualification device. Galaxy A06 is not
required and is not an approved release surface. The official signed-release workflow enforces
this sequence in one run:

1. Verify the exact Official SHA with the Canonical Build and Compatibility V2 Full Matrix
   evidence. The emulator Production Authenticated Smoke is no longer a signing prerequisite.
2. Build and sign the exact candidate, then verify its package, version, signer and ABIs.
3. Qualify the same signed bytes on MIBOX4. The tool installs only `sa.hulksa.player` with
   `adb install -r`, preserves data/session/subscription, and verifies Home, profile, settings and
   Live/Movies/Series playback. No debug, preview, benchmark or instrumentation package is
   installed on the owner's TV.
4. Write final eligibility only after the exact APK SHA-256, signer, version, source SHA, signed
   run ID, MIBOX4 PASS evidence and unchanged Official HEAD all match. A missing or failed step
   leaves the artifact ineligible.

Publication must use the exact signed bytes that passed MIBOX4 qualification. A rebuild or re-sign
creates a different candidate and requires renewed physical qualification. The standalone
`mibox4-release-qualification.yml` remains available for re-qualifying an already signed artifact;
it is not a substitute for the in-run eligibility gate.

Physical eligibility fails closed unless the installed baseline signature and non-downgrade version,
the candidate's exact signed bytes, and the before/after signed-in Home/profile/subscription observations
match the state-preserving update contract. Playback proof is bound to fresh device log checkpoints,
one application process, one playback generation and its current source attempt. Every required
checkpoint must retain crash/ANR coverage without clearing the shared logcat buffers; missing coverage
is not a PASS. The verifier retains only structured, credential-safe observations. The integrated and
standalone physical jobs share a non-canceling MIBOX4 qualification lock. The downstream release
stages read the verified signer fingerprint from the same immutable signed-artifact identity record,
not from a cross-job output that can be suppressed when it matches a protected value.

The signed-in-state and package metadata observations do not claim that every individual record was
inspected, and MIBOX4 continuity is not a successful fresh provider login.

The official `production-authenticated-smoke.yml` remains an emulator-only authentication,
catalog and playback diagnostic. It does not run on the owner's TV and cannot block signing or
replace MIBOX4 release qualification.

## النطاق

هذا المسار يجهز ويشغّل qualification آمنة لـv0.9.3.18. لا ينشئ أو يغير أو يستبدل signing key، ولا ينشر GitHub Release أو Play Store release.

هوية التوقيع الإنتاجية يجب أن تبقى نفس الهوية المستخدمة في التطبيق المستقر القابل للتثبيت. لا يجوز إنشاء مفتاح جديد لمجرد جعل CI أخضر، لأن Android سيرفض upgrade من شهادة مختلفة.

## الحالة الحالية

| المجال | الحالة | الدليل المطلوب |
|---|---|---|
| Canonical unsigned Release | مكتمل | Canonical Build Run #89 |
| Secret-gated Gradle signing | مكتمل كتنفيذ | signing preflight |
| رفض signing inputs الناقصة | مكتمل | fail-closed preflight |
| APK signature/certificate tooling | مكتمل كأداة | signed workflow run |
| AAB signature/certificate tooling | مكتمل كأداة | signed workflow run |
| Production signer identity | غير متحقق | approved keystore + expected SHA-256 |
| Signed APK/AAB لـv0.9.3.18 | غير متحقق | protected signed job |
| Clean signed installation | غير منفذ | signed APK + emulator/device evidence |
| Upgrade من stable APK | غير منفذ | real stable baseline APK بنفس الشهادة |

## GitHub environment وSecrets

Signed job يعمل داخل environment باسم `production-signing` ويقرأ فقط:

- `HULK_RELEASE_KEYSTORE_BASE64`.
- `HULK_RELEASE_KEY_ALIAS`.
- `HULK_RELEASE_STORE_PASSWORD`.
- `HULK_RELEASE_KEY_PASSWORD`.
- `HULK_RELEASE_CERT_SHA256`.
- `HULK_PORTAL_URL` اختياري لمسار production المعتمد.

لا يجوز وضع أي قيمة سرية أو keystore أو password أو private key في Git أو PR أو Logs أو source artifacts.

## Fail-closed behavior

- بلا signing inputs يبني CI Release غير موقع بشكل صريح.
- عند توفير أي signing property تصبح جميع signing properties إلزامية.
- keystore المفقود أو الفارغ يوقف Gradle configuration.
- signed job يفشل إذا كان أي Secret مطلوب غير موجود.
- APK/AAB لا يُرفعان إلا بعد نجاح package/version/signature/certificate/ABI/checksum checks.

## هوية الإصدار المتوقعة

- Application ID: `sa.hulksa.player`.
- Version code: `62`.
- Version name: `0.9.3.18`.

## Qualification الحالية

PR #54 يضيف push trigger محدودًا بالـworkflow وmarker لتشغيل qualification مرة واحدة بعد الدمج على الفرع الرسمي، داخل `production-signing`، بدون نشر عام. بعد اكتمال النتيجة يجب إزالة push trigger والmarker والإبقاء على `workflow_dispatch` كالمسار الدائم.

## Upgrade qualification

`tools/verify-upgrade-compatibility.sh` يفحص static eligibility بين baseline APK وcandidate APK:

- applicationId متطابق.
- signer certificate SHA-256 متطابق.
- candidate versionCode أعلى.
- التوقيعان صالحان تشفيريًا.

هذا لا يساوي install test. القبول النهائي يتطلب:

1. الحصول على APK مرجع الاستقرار الحقيقي.
2. تثبيته وتشغيله.
3. تثبيت signed candidate باستخدام package replacement دون uninstall.
4. التأكد من عدم مسح البيانات.
5. تشغيل النسخة المحدثة.
6. تسجيل version وsigner evidence.

لا يوجد baseline APK صالح داخل المستودع حاليًا؛ لذلك لا يُدعى نجاح upgrade حتى توفير المرجع الحقيقي من مصدر موثوق.

## اختصارات ممنوعة

- لا تولد production key جديدًا لجعل CI أخضر.
- لا تستخدم Debug key لتسليم production.
- لا تقدم unsigned/debug/test-key artifact على أنه Production.
- لا تعتبر تطابق package name وحده دليل upgrade.
- لا تعرض signing material في troubleshooting output.
