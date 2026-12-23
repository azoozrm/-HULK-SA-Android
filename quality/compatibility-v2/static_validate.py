#!/usr/bin/env python3
"""Fail-closed static validation for HULK SA Compatibility Lab V2."""

from __future__ import annotations

import argparse
import hashlib
import html
import json
import re
import struct
import sys
import zipfile
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path
from xml.etree import ElementTree

STATUSES = ("PASS", "FAIL", "BLOCKED", "SKIPPED")
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
DEFAULT_LOGO_SHA256 = "d347165df52c3a1decda570759cd09a3407af1b4f67835fd72036c3beedd7d01"
APPROVED_BRAND_ASSETS = {
    "app/src/main/res/drawable-nodpi/hulk_sa_logo.png": DEFAULT_LOGO_SHA256,
    "app/src/main/res/mipmap-xhdpi/tv_banner.png": "e629640c3d0ba94189b1775efc75453a3ba5110a07a2e76d54489545447ae2e3",
    "app/src/main/res/mipmap-xhdpi/ic_launcher_tv.png": "fdcb9ef4561caf96855a1318382f7e1ecc0399660fec2ee406893d75bca09699",
}
ICON_DENSITY_SPECS = {
    "mdpi": {"launcher": 48, "tv_launcher": 80, "banner": (160, 90), "notification": 24},
    "hdpi": {"launcher": 72, "tv_launcher": 120, "banner": (240, 135), "notification": 36},
    "xhdpi": {"launcher": 96, "tv_launcher": 160, "banner": (320, 180), "notification": 48},
    "xxhdpi": {"launcher": 144, "tv_launcher": 240, "banner": (480, 270), "notification": 72},
    "xxxhdpi": {"launcher": 192, "tv_launcher": 320, "banner": (640, 360), "notification": 96},
}
ICON_ASSET_DIMENSIONS: dict[str, tuple[int, int]] = {}
for density, sizes in ICON_DENSITY_SPECS.items():
    launcher = int(sizes["launcher"])
    tv_launcher = int(sizes["tv_launcher"])
    notification = int(sizes["notification"])
    banner = sizes["banner"]
    assert isinstance(banner, tuple)
    ICON_ASSET_DIMENSIONS.update(
        {
            f"app/src/main/res/mipmap-{density}/ic_launcher.png": (launcher, launcher),
            f"app/src/main/res/mipmap-{density}/ic_launcher_round.png": (launcher, launcher),
            f"app/src/main/res/mipmap-{density}/ic_launcher_tv.png": (tv_launcher, tv_launcher),
            f"app/src/main/res/mipmap-{density}/tv_banner.png": banner,
            f"app/src/main/res/drawable-{density}/ic_stat_hulk.png": (notification, notification),
        }
    )
FORBIDDEN_PRODUCTION_MARKERS = (
    "qaMarker",
    "qaTvPageContent",
    "qa-tv-",
    "compatibilityTestOverlay",
)
# Horizon Gold V6 production boundary (P00 06 / D-07). These are prototype review
# artifacts, illustration sheets, demo data markers and synthetic fixture inputs that must
# never ship in production sources or the APK. Test sources are intentionally excluded.
V6_EXCLUDED_FILENAMES = {
    "neo4k-horizon-gold-v6.html",
    "review.html",
    "neo4k-horizon-gold-v6.pdf",
    "assemble.py",
    "cases.json",
    "tokens.json",
    "shell.txt",
    "account.js",
    "actions.js",
    "cinema.js",
    "core.js",
    "studio.js",
    "watch.js",
    "main.css",
    "symbols.svg",
    "manifest.sha256",
}
V6_EXCLUDED_SUFFIXES = (".woff2", ".woff")
V6_EXCLUDED_SHA256 = {
    "f4929045a51821e6453f1d43ed7eb3991c65dde32316fe46676321af8d88b034": "NEO4K-Horizon-Gold-V6.html",
    "7b3e838a61e0ec65a791ba3269c22edfcdd8407699c5ce883cc7839fbd2f691d": "REVIEW.html",
    "c820781e21c5c283d493fd4d30d757eb84f6c2b1f1b8fd05249bae81e93d470d": "reference/NEO4K-Horizon-Gold-V6.pdf",
    "b0df19d196049f06b3d59c94f2985cd90ce156b7affe9fce3d0a721d7ed2f91b": "design/assemble.py",
    "83013ab1df924e31f15254f1c4a99d222ab6061c1af608d5775d60e6511b3de0": "design/cases.json",
    "3be449d12f821320e203d872c7d47b0d919930dc5f95befee6eb2eb9df99e42d": "design/tokens.json",
    "22102fc45d0175b7769f36dba87a62dfb7a7c756302a39b886e548cd1e9df3ad": "design/shell.txt",
    "c8e3ba7d54dcdd1757115b01199be35711990399bf48529d0f0f42b448e9a02f": "design/media/19d1.webp",
    "50e63b44c86e693ba74391aebf37b5823056b2eb1920289ada7b37c3def0a47c": "design/media/3dc3.webp",
    "3b9302ec3174af8d6444524e77bdad791223bdadc7c82c476fd141268e4ec423": "design/media/4fa4.webp",
    "8c0c1f17ddb3ae50a684f85634bd5b0a75945a889f5749699496cec6c0ef9d12": "design/media/cb27.webp",
    "427997fec9c57f5b74ee42bc55a345cf88174b56943c1bd6d718b25e8775d8ab": "design/media/still.webp",
}
V6_FORBIDDEN_FIXTURE_MARKERS = (
    "PIN 1234",
    "neo.demo",
    "DEMO-1234",
    "048 362",
    "2027/03/22",
    "HG-0",
)
V6_REQUIRED_ASSET_NOTICES = (
    "app/src/main/assets/licenses/@fontsource-aref-ruqaa.txt",
    "app/src/main/assets/licenses/@fontsource-variable-alexandria.txt",
    "app/src/main/assets/licenses/@fontsource-variable-manrope.txt",
    "app/src/main/assets/licenses/@phosphor-icons-core.txt",
)
V6_REQUIRED_FONTS = (
    "manrope_400.ttf",
    "manrope_500.ttf",
    "manrope_600.ttf",
    "manrope_700.ttf",
    "manrope_800.ttf",
    "alexandria_400.ttf",
    "alexandria_500.ttf",
    "alexandria_600.ttf",
    "alexandria_700.ttf",
    "alexandria_800.ttf",
    "aref_ruqaa_700.ttf",
)
# Existing approved login poster wall assets are not prototype illustration sheets and are
# allowed by path; the guard relying on exact excluded hashes above avoids false positives.
LEGACY_PATHS = (
    "qa/compatibility",
    "qa/quality",
    "qa/canonical",
    ".github/workflows/compatibility-lab.yml",
    ".github/workflows/quality-lab-self-validation.yml",
    ".github/workflows/quality-pr.yml",
    ".github/workflows/quality-ui.yml",
    ".github/workflows/quality-nightly.yml",
    ".github/workflows/quality-release.yml",
    ".github/workflows/targeted-compatibility-retest.yml",
    ".github/workflows/generated-source-snapshot.yml",
)


@dataclass(frozen=True)
class Check:
    id: str
    status: str
    message: str
    evidence: list[str]


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def png_dimensions(path: Path) -> tuple[int, int] | None:
    """Read PNG dimensions without adding an image-library dependency to CI."""
    try:
        with path.open("rb") as handle:
            if handle.read(8) != b"\x89PNG\r\n\x1a\n":
                return None
            length = struct.unpack(">I", handle.read(4))[0]
            if handle.read(4) != b"IHDR" or length < 8:
                return None
            return struct.unpack(">II", handle.read(8))
    except (OSError, struct.error):
        return None


def _read(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def player_surface_seek_contract(text: str) -> bool:
    """Owner-approved physical direction: Left rewinds, Right forwards for every input mode.

    The approved Movies/VOD design keeps the conventional media axis (past left, future right)
    and explicitly removes the previous RTL D-pad inversion. A residual `if (tvRemoteInput)`
    seek branch would double-reverse the signed delta and fails this check.
    """
    left = re.search(
        r"KEYCODE_DPAD_LEFT\s*->\s*if\s*\([^)]*surfaceFocused[^)]*\)\s*\{"
        r"(?:(?!KEYCODE_DPAD_RIGHT).)*?"
        r"seekBy\(\s*-\s*(?:SEEK_STEP_MS|seekStepMs)\s*\)",
        text,
        re.DOTALL,
    )
    right = re.search(
        r"KEYCODE_DPAD_RIGHT\s*->\s*if\s*\([^)]*surfaceFocused[^)]*\)\s*\{"
        r"(?:(?!KEYCODE_MEDIA_REWIND).)*?"
        r"seekBy\(\s*\+?\s*(?:SEEK_STEP_MS|seekStepMs)\s*\)",
        text,
        re.DOTALL,
    )
    reversed_branch = re.search(r"if\s*\(\s*tvRemoteInput\s*\)\s*\{", text)
    return left is not None and right is not None and reversed_branch is None


def player_seekbar_contract(text: str) -> bool:
    """Owner-approved seek-bar direction: Left decreases the preview target, Right increases it.

    The target is clamped to the real duration and the previous RTL preview inversion must not
    remain anywhere in the player source.
    """
    left = re.search(
        r"KEYCODE_DPAD_LEFT\s*->(?:(?!KEYCODE_DPAD_RIGHT).)*?"
        r"(?:onPreview|previewMs\s*=)[^;\n]*?-\s*(?:SEEK_STEP_MS|seekStepMs)"
        r"[^;\n]*?coerceIn\(\s*0L\s*,\s*durationMs\s*\)",
        text,
        re.DOTALL,
    )
    right = re.search(
        r"KEYCODE_DPAD_RIGHT\s*->(?:(?!KEYCODE_DPAD_CENTER).)*?"
        r"(?:onPreview|previewMs\s*=)[^;\n]*?\+\s*(?:SEEK_STEP_MS|seekStepMs)"
        r"[^;\n]*?coerceIn\(\s*0L\s*,\s*durationMs\s*\)",
        text,
        re.DOTALL,
    )
    reversed_branch = re.search(r"if\s*\(\s*tvRemoteInput\s*\)\s*\{", text)
    return left is not None and right is not None and reversed_branch is None


def player_focus_race_findings(text: str) -> list[str]:
    findings: list[str] = []
    repeated = re.compile(
        r"repeat\s*\(\s*\d+\s*\)\s*\{(?:(?!\n\s*\}).)*?requestFocus\(\)",
        re.DOTALL,
    )
    delayed = re.compile(
        r"delay\(\s*(?:\d+L?|if\s*\([^)]*\)[^\n]+)\s*\)\s*\n\s*"
        r"runCatching\s*\{\s*[A-Za-z0-9_]+\.requestFocus\(\)",
        re.DOTALL,
    )
    if repeated.search(text):
        findings.append("repeated requestFocus retry loop")
    if delayed.search(text):
        findings.append("time-delayed requestFocus")
    return findings


def _is_excluded_fixture_name(name: str) -> bool:
    lowered = name.replace("\\", "/").lower()
    base = lowered.rsplit("/", 1)[-1]
    if base in V6_EXCLUDED_FILENAMES:
        return True
    if lowered.endswith(V6_EXCLUDED_SUFFIXES):
        return True
    return any(
        lowered.endswith(suffix)
        for suffix in ("/design/media/", "/design/web/", "/reference/neo4k-horizon-gold-v6.pdf")
    )


def scan_production_fixture_violations(repo_root: Path) -> list[str]:
    """Return D-07 findings from production inputs (app/src/main and build configs).

    Excludes app/src/test and app/src/androidTest by construction: deterministic fixtures and
    state injection are permitted only in test sources.
    """
    findings: list[str] = []
    main_root = repo_root / "app/src/main"
    if not main_root.is_dir():
        return ["app/src/main is missing"]
    text_suffixes = {
        ".kt", ".java", ".xml", ".json", ".js", ".html", ".htm", ".txt", ".csv",
        ".md", ".css", ".svg", ".properties", ".gradle", ".kts",
    }
    for path in sorted(p for p in main_root.rglob("*") if p.is_file()):
        relative = path.relative_to(repo_root).as_posix()
        if _is_excluded_fixture_name(relative):
            findings.append(f"{relative}: excluded prototype/fixture filename")
            continue
        try:
            digest = sha256(path)
        except OSError as exc:
            findings.append(f"{relative}: unreadable ({exc})")
            continue
        if digest in V6_EXCLUDED_SHA256:
            findings.append(f"{relative}: exact excluded artifact bytes ({V6_EXCLUDED_SHA256[digest]})")
            continue
        if path.suffix.lower() in text_suffixes:
            try:
                text = path.read_text(encoding="utf-8", errors="replace")
            except OSError:
                continue
            for marker in V6_FORBIDDEN_FIXTURE_MARKERS:
                if marker in text:
                    findings.append(f"{relative}: forbidden demo/fixture marker {marker!r}")
    return findings


def scan_apk_fixture_violations(apk_path: Path) -> list[str]:
    """Return D-07 findings from all APK entries (names, hashes and bytes)."""
    findings: list[str] = []
    if not apk_path.is_file():
        return [f"{apk_path}: APK is missing"]
    try:
        archive = zipfile.ZipFile(apk_path, "r")
    except (OSError, zipfile.BadZipFile) as exc:
        return [f"{apk_path}: unreadable APK ({exc})"]
    with archive:
        names = archive.namelist()
        if len(names) != len(set(names)):
            findings.append("duplicate APK zip entries present")
        for info in archive.infolist():
            name = info.filename
            if _is_excluded_fixture_name(name):
                findings.append(f"{name}: excluded prototype/fixture path inside APK")
                continue
            if info.is_dir():
                continue
            try:
                data = archive.read(info)
            except (OSError, zipfile.BadZipFile, RuntimeError) as exc:
                findings.append(f"{name}: unreadable entry ({exc})")
                continue
            digest = hashlib.sha256(data).hexdigest()
            if digest in V6_EXCLUDED_SHA256:
                findings.append(f"{name}: exact excluded artifact hash ({V6_EXCLUDED_SHA256[digest]})")
            for marker in V6_FORBIDDEN_FIXTURE_MARKERS:
                encoded = marker.encode("utf-8")
                if encoded in data:
                    # Markers are checked in every entry; binary resources are unlikely to
                    # collide with these long literal demo identifiers.
                    findings.append(f"{name}: forbidden demo/fixture marker {marker!r} in APK entry")
    return findings


def validate_apk(apk_path: Path) -> list[Check]:
    checks: list[Check] = []
    findings = scan_apk_fixture_violations(apk_path)
    checks.append(
        Check(
            "apk-production-fixture-guard",
            "PASS" if not findings else "FAIL",
            (
                "Built APK contains no excluded prototype/fixture artifacts or demo markers"
                if not findings
                else "Built APK production fixture guard failed: " + "; ".join(findings[:20])
            ),
            [str(apk_path)],
        )
    )
    return checks


def validate_repo(repo_root: Path, expected_logo_sha256: str = DEFAULT_LOGO_SHA256) -> list[Check]:
    checks: list[Check] = []

    def add(check_id: str, condition: bool, success: str, failure: str, evidence: list[str]) -> None:
        checks.append(Check(check_id, "PASS" if condition else "FAIL", success if condition else failure, evidence))

    build_file = repo_root / "app/build.gradle.kts"
    if not build_file.is_file():
        checks.append(Check("android-build-file", "FAIL", "app/build.gradle.kts is missing", [str(build_file)]))
        return checks

    build_text = _read(build_file)
    add(
        "package-identity",
        'applicationId = "sa.hulksa.player"' in build_text,
        "Application ID is sa.hulksa.player",
        "Application ID changed or is not explicit",
        [str(build_file)],
    )
    add(
        "namespace-identity",
        'namespace = "sa.hulksa.player"' in build_text,
        "Namespace is sa.hulksa.player",
        "Namespace changed or is not explicit",
        [str(build_file)],
    )
    add(
        "version-name",
        'versionName = "1.0.0"' in build_text,
        "versionName is 1.0.0",
        "versionName is not 1.0.0",
        [str(build_file)],
    )
    add(
        "version-code",
        re.search(r"\bversionCode\s*=\s*68\b", build_text) is not None,
        "versionCode is 68",
        "versionCode is not 68",
        [str(build_file)],
    )
    add(
        "reseller-api-runtime-config",
        all(
            marker in build_text
            for marker in (
                'val resellerApiUrl = "https://neo4ksa.com"',
                'buildConfigField("String", "RESELLER_API_URL"',
                "verifyProductionRuntimeConfig",
            )
        ) and "http://3162356.xyz:8080" not in build_text,
        "Production uses only the configurable HTTPS reseller API",
        "Reseller API BuildConfig contract is missing or the legacy IPTV host returned",
        [str(build_file)],
    )
    add(
        "abi-policy",
        all(abi in build_text for abi in ("arm64-v8a", "armeabi-v7a", "x86_64")),
        "Qualified ABI set is present",
        "One or more qualified ABIs are missing",
        [str(build_file)],
    )

    login_file = repo_root / "app/src/main/java/sa/hulksa/player/ui/screens/LoginScreen.kt"
    resolver_file = repo_root / "app/src/main/java/sa/hulksa/player/data/PortalResolver.kt"
    models_file = repo_root / "app/src/main/java/sa/hulksa/player/model/Models.kt"
    login_text = _read(login_file) if login_file.is_file() else ""
    resolver_text = _read(resolver_file) if resolver_file.is_file() else ""
    models_text = _read(models_file) if models_file.is_file() else ""
    access_code_position = login_text.find('label = "كود الدخول"')
    username_position = login_text.find('label = "اسم المستخدم"')
    password_position = login_text.find('label = "كلمة المرور"')
    add(
        "reseller-access-login-order",
        -1 < access_code_position < username_position < password_position,
        "Login fields are ordered access code, username, then password",
        "Login screen does not preserve the required reseller access field order",
        [str(login_file)],
    )
    add(
        "reseller-access-resolution",
        all(
            marker in resolver_text
            for marker in (
                "BuildConfig.RESELLER_API_URL",
                'addPathSegments("api/reseller/resolve")',
                "PortalConfig.Source.ACCESS_CODE",
            )
        ) and "val accessCode: String" in models_text,
        "Android resolves the access code through the HULK API before IPTV login",
        "Android reseller resolution contract is incomplete",
        [str(resolver_file), str(models_file)],
    )
    add(
        "legacy-iptv-host-absent",
        "http://3162356.xyz:8080" not in (build_text + resolver_text + models_text + login_text),
        "Legacy IPTV host is absent from Android production source",
        "Legacy IPTV host is still present in Android production source",
        [str(build_file), str(resolver_file)],
    )

    manifest_file = repo_root / "app/src/main/AndroidManifest.xml"
    if manifest_file.is_file():
        try:
            manifest_root = ElementTree.parse(manifest_file).getroot()
            features = {node.get(ANDROID_NS + "name"): node for node in manifest_root.findall("uses-feature")}
            leanback = features.get("android.software.leanback")
            touchscreen = features.get("android.hardware.touchscreen")
            app = manifest_root.find("application")
            activities = manifest_root.findall("application/activity")
            tv_activity = next(
                (
                    activity
                    for activity in activities
                    if activity.get(ANDROID_NS + "name") == ".TvMainActivity"
                ),
                None,
            )
            launcher_categories = {
                category.get(ANDROID_NS + "name")
                for activity in activities
                for intent_filter in activity.findall("intent-filter")
                for category in intent_filter.findall("category")
            }
            add(
                "manifest-leanback-optional",
                leanback is not None and leanback.get(ANDROID_NS + "required") == "false",
                "Leanback is optional",
                "Leanback is missing or required",
                [str(manifest_file)],
            )
            add(
                "manifest-touch-optional",
                touchscreen is not None and touchscreen.get(ANDROID_NS + "required") == "false",
                "Touchscreen is optional",
                "Touchscreen is missing or required",
                [str(manifest_file)],
            )
            add(
                "manifest-launchers",
                {"android.intent.category.LAUNCHER", "android.intent.category.LEANBACK_LAUNCHER"}.issubset(launcher_categories),
                "Phone and TV launchers are declared",
                "Phone or TV launcher category is missing",
                [str(manifest_file)],
            )
            add(
                "manifest-rtl",
                app is not None and app.get(ANDROID_NS + "supportsRtl") == "true",
                "RTL support is enabled",
                "RTL support is not enabled",
                [str(manifest_file)],
            )
            add(
                "manifest-tv-banner",
                app is not None
                and app.get(ANDROID_NS + "icon") == "@mipmap/ic_launcher"
                and app.get(ANDROID_NS + "banner") == "@mipmap/tv_banner"
                and tv_activity is not None
                and tv_activity.get(ANDROID_NS + "icon") == "@mipmap/ic_launcher_tv"
                and tv_activity.get(ANDROID_NS + "banner") == "@mipmap/tv_banner",
                "Phone and TV use distinct launcher resources and the density-aware TV banner",
                "Phone/TV launcher or TV banner resources are missing, shared, or not density-aware",
                [str(manifest_file)],
            )
        except ElementTree.ParseError as exc:
            checks.append(Check("manifest-parse", "FAIL", f"Manifest XML is invalid: {exc}", [str(manifest_file)]))
    else:
        checks.append(Check("manifest-present", "FAIL", "AndroidManifest.xml is missing", [str(manifest_file)]))

    for relative, approved_hash in APPROVED_BRAND_ASSETS.items():
        expected_hash = expected_logo_sha256 if relative.endswith("hulk_sa_logo.png") else approved_hash
        asset = repo_root / relative
        if relative.endswith("hulk_sa_logo.png"):
            check_id = "approved-logo-sha256"
        elif relative.endswith("tv_banner.png"):
            check_id = "approved-banner-sha256"
        else:
            check_id = "approved-tv-launcher-sha256"
        if asset.is_file():
            actual_hash = sha256(asset)
            add(
                check_id,
                actual_hash == expected_hash,
                f"Approved brand asset bytes are unchanged: {relative}",
                f"Approved brand asset hash changed: {relative} = {actual_hash}",
                [str(asset)],
            )
        else:
            checks.append(Check(check_id, "FAIL", f"Approved brand asset is missing: {relative}", [str(asset)]))

    icon_dimension_failures: list[str] = []
    for relative, expected_dimensions in ICON_ASSET_DIMENSIONS.items():
        asset = repo_root / relative
        actual_dimensions = png_dimensions(asset) if asset.is_file() else None
        if actual_dimensions != expected_dimensions:
            icon_dimension_failures.append(
                f"{relative}: expected {expected_dimensions}, got {actual_dimensions}"
            )
    add(
        "android-icon-density-matrix",
        not icon_dimension_failures,
        "Phone, round, TV, banner, and notification assets cover every required density at exact dimensions",
        "Android icon density matrix is incomplete or dimensionally invalid: " + "; ".join(icon_dimension_failures),
        icon_dimension_failures or list(ICON_ASSET_DIMENSIONS),
    )
    legacy_tv_banner = repo_root / "app/src/main/res/drawable-xhdpi/tv_banner.png"
    add(
        "legacy-tv-banner-resource-absent",
        not legacy_tv_banner.exists(),
        "The obsolete single-density TV banner resource is absent",
        "The obsolete drawable-xhdpi TV banner would override the density-aware package",
        [str(legacy_tv_banner)],
    )

    components_file = repo_root / "app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt"
    component_text = _read(components_file) if components_file.is_file() else ""
    add(
        "logo-content-scale",
        "ContentScale.Fit" in component_text,
        "Logo rendering uses ContentScale.Fit",
        "Logo rendering no longer proves ContentScale.Fit",
        [str(components_file)],
    )

    present_legacy = [path for path in LEGACY_PATHS if (repo_root / path).exists()]
    add(
        "legacy-lab-removed",
        not present_legacy,
        "Legacy compatibility/quality lab paths are absent",
        "Legacy paths remain: " + ", ".join(present_legacy),
        present_legacy or ["repository tree"],
    )

    main_root = repo_root / "app/src/main"
    production_files = list(main_root.rglob("*.kt")) + list(main_root.rglob("*.java")) + list(main_root.rglob("*.xml"))
    marker_hits: list[str] = []
    hardcoded_pixel_hits: list[str] = []
    for path in production_files:
        text = _read(path)
        if any(marker in text for marker in FORBIDDEN_PRODUCTION_MARKERS):
            marker_hits.append(str(path.relative_to(repo_root)))
        if re.search(r"\b(?:1920|1080|1280|720)\s*\.\s*px\b", text):
            hardcoded_pixel_hits.append(str(path.relative_to(repo_root)))
    add(
        "production-test-hooks-absent",
        not marker_hits,
        "No legacy QA marker or overlay is present in production sources",
        "Production QA hooks found: " + ", ".join(marker_hits),
        marker_hits or ["app/src/main"],
    )
    add(
        "hardcoded-pixel-layout-absent",
        not hardcoded_pixel_hits,
        "No fixed 720p/1080p pixel layout literals were found",
        "Hardcoded pixel layout candidates found: " + ", ".join(hardcoded_pixel_hits),
        hardcoded_pixel_hits or ["app/src/main"],
    )
    fixture_findings = scan_production_fixture_violations(repo_root)
    add(
        "production-fixture-guard",
        not fixture_findings,
        "Production inputs contain no prototype HTML/PDF, illustration sheets, demo fixtures or fixture logic",
        "Production fixture guard failed: " + "; ".join(fixture_findings[:20]),
        fixture_findings or ["app/src/main"],
    )
    missing_fonts = [
        relative for relative in V6_REQUIRED_FONTS
        if not (repo_root / "app/src/main/res/font" / relative).is_file()
    ]
    missing_notices = [
        relative for relative in V6_REQUIRED_ASSET_NOTICES
        if not (repo_root / relative).is_file()
    ]
    icon_registry = repo_root / "app/src/main/assets/icons/phosphor/icon-index.csv"
    has_v6_assets = (
        (repo_root / "app/src/main/res/font").is_dir()
        or (repo_root / "app/src/main/assets/icons").is_dir()
    )
    if has_v6_assets:
        notice_text = ""
        for relative in V6_REQUIRED_ASSET_NOTICES:
            notice_path = repo_root / relative
            if notice_path.is_file():
                notice_text += notice_path.read_text(encoding="utf-8", errors="replace")
        notices_ok = (
            not missing_notices
            and "SIL OPEN FONT LICENSE" in notice_text.upper()
            and "MIT" in notice_text.upper()
            and icon_registry.is_file()
        )
        add(
            "v6-approved-assets-and-notices",
            not missing_fonts and notices_ok,
            "Approved V6 fonts/icons and OFL/MIT notices are present",
            "V6 asset/license requirement incomplete: missing_fonts="
            + ",".join(missing_fonts)
            + " missing_notices="
            + ",".join(missing_notices)
            + f" icon_registry={icon_registry.is_file()}",
            ["app/src/main/res/font", "app/src/main/assets/licenses", str(icon_registry)],
        )

    player_file = repo_root / "app/src/main/java/sa/hulksa/player/ui/screens/PlayerScreen.kt"
    if player_file.is_file():
        player_text = _read(player_file)
        add(
            "player-surface-dpad-seek-direction",
            player_surface_seek_contract(player_text),
            "Player surface maps D-pad Left to rewind and Right to forward for touch and TV/remote inputs",
            "Player surface D-pad seek contract is reversed, RTL-inverted or unverified",
            [str(player_file)],
        )
        add(
            "player-seekbar-dpad-direction",
            player_seekbar_contract(player_text),
            "Seek bar maps D-pad Left to decrease and Right to increase the clamped preview target",
            "Seek bar D-pad direction is reversed, RTL-inverted or unverified",
            [str(player_file)],
        )
        focus_races = player_focus_race_findings(player_text)
        add(
            "player-focus-race-policy",
            not focus_races,
            "Player focus ownership contains no timing retries",
            "Player focus race workaround remains: " + ", ".join(focus_races),
            [str(player_file)],
        )
    else:
        checks.append(Check("player-source-present", "FAIL", "PlayerScreen.kt is missing", [str(player_file)]))

    workflow_root = repo_root / ".github/workflows"
    v2_workflows = list(workflow_root.glob("compatibility-v2-*.yml")) if workflow_root.is_dir() else []
    workflow_policy_hits: list[str] = []
    for path in v2_workflows:
        text = _read(path)
        if "continue-on-error:" in text or "update-baseline" in text or "update_baseline" in text:
            workflow_policy_hits.append(str(path.relative_to(repo_root)))
    add(
        "v2-workflow-fail-closed",
        not workflow_policy_hits,
        "V2 workflows contain no continue-on-error or automatic baseline update",
        "Unsafe V2 workflow policy found: " + ", ".join(workflow_policy_hits),
        workflow_policy_hits or [".github/workflows"],
    )

    return checks


def write_reports(checks: list[Check], out_dir: Path) -> dict[str, object]:
    out_dir.mkdir(parents=True, exist_ok=True)
    summary = {status: sum(check.status == status for check in checks) for status in STATUSES}
    payload = {
        "schema_version": 2,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "summary": summary,
        "checks": [asdict(check) for check in checks],
    }
    (out_dir / "STATIC-RESULT.json").write_text(
        json.dumps(payload, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )

    md = ["# Compatibility V2 static result", "", "| Status | Count |", "|---|---:|"]
    md.extend(f"| {status} | {summary[status]} |" for status in STATUSES)
    md.extend(["", "## Checks", ""])
    md.extend(f"- **{check.status}** `{check.id}` — {check.message}" for check in checks)
    (out_dir / "STATIC-RESULT.md").write_text("\n".join(md) + "\n", encoding="utf-8")

    failures = summary["FAIL"]
    skipped = summary["BLOCKED"] + summary["SKIPPED"]
    cases: list[str] = []
    for check in checks:
        body = ""
        if check.status == "FAIL":
            body = (
                f'<failure message="{html.escape(check.message, quote=True)}">'
                f"{html.escape(check.message)}</failure>"
            )
        elif check.status in ("BLOCKED", "SKIPPED"):
            body = f'<skipped message="{html.escape(check.message, quote=True)}" />'
        cases.append(
            f'<testcase classname="compatibility.v2.static" name="{html.escape(check.id, quote=True)}">'
            f"{body}</testcase>"
        )
    junit = (
        f'<testsuite name="compatibility-v2-static" tests="{len(checks)}" '
        f'failures="{failures}" skipped="{skipped}">'
        + "".join(cases)
        + "</testsuite>\n"
    )
    (out_dir / "STATIC-RESULT.xml").write_text(junit, encoding="utf-8")
    return payload


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path("."))
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--expected-logo-sha256", default=DEFAULT_LOGO_SHA256)
    parser.add_argument("--apk", type=Path, help="Also run the D-07 production fixture guard on a built APK")
    args = parser.parse_args(argv)
    checks = validate_repo(args.repo_root.resolve(), args.expected_logo_sha256)
    if args.apk is not None:
        checks.extend(validate_apk(args.apk.resolve()))
    payload = write_reports(checks, args.out)
    print(json.dumps(payload["summary"], sort_keys=True))
    return 1 if payload["summary"]["FAIL"] else 0


if __name__ == "__main__":
    sys.exit(main())
