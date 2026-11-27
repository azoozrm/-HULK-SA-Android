#!/usr/bin/env python3
"""MIBOX4 physical qualification for the production-signed release APK.

The tool is intentionally external to the app: it installs only the signed release
package with `adb install -r`, preserves all data, and drives the existing signed-in
app through bounded UI/logcat checks. It never installs a debug/test companion,
never clears data, and never enters credentials.
"""
from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "sa.hulksa.player"
ACTIVITY = f"{PACKAGE}/.TvMainActivity"
EXPECTED_ABIS = {"arm64-v8a", "armeabi-v7a", "x86_64"}
KNOWN_SIDEBAR = {
    "الرئيسية", "البث المباشر", "الافلام", "المسلسلات", "المفضلة",
    "البحث", "التنزيلات", "تغيير المستخدم", "الاعدادات",
}


class QualificationError(RuntimeError):
    pass


def run(cmd: list[str], timeout: int = 60, check: bool = True) -> str:
    proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    if check and proc.returncode != 0:
        raise QualificationError(
            f"command failed ({proc.returncode}): {' '.join(cmd)}\n"
            f"stdout: {proc.stdout[-2000:]}\nstderr: {proc.stderr[-2000:]}"
        )
    return proc.stdout


def which_tool(name: str) -> str:
    candidates = [shutil.which(name)]
    for root in (os.environ.get("HULK_LAB_ANDROID_SDK"), os.environ.get("ANDROID_SDK_ROOT"), os.environ.get("ANDROID_HOME")):
        if root:
            candidates.extend(str(p) for p in Path(root).glob(f"build-tools/*/{name}"))
    for candidate in candidates:
        if candidate and Path(candidate).is_file():
            return candidate
    raise QualificationError(f"Required Android tool not found: {name}")


def parse_bounds(raw: str) -> tuple[int, int, int, int] | None:
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", raw or "")
    if not match:
        return None
    return tuple(int(value) for value in match.groups())  # type: ignore[return-value]


def sanitize_log(text: str) -> str:
    text = re.sub(r"g\d+:(live|movie|series):\d+:[-\d]+", r"gN:\1:<redacted>", text)
    text = re.sub(r"streamId=\d+", "streamId=<redacted>", text)
    text = re.sub(r"sessionId=\d+", "sessionId=<redacted>", text)
    return text


class Adb:
    def __init__(self, serial: str, timeout: int = 45):
        self.serial = serial
        self.timeout = timeout

    def run(self, *args: str, timeout: int | None = None, check: bool = True) -> str:
        return run(["adb", "-s", self.serial, *args], timeout=timeout or self.timeout, check=check)

    def shell(self, command: str, timeout: int | None = None, check: bool = True) -> str:
        return self.run("shell", command, timeout=timeout, check=check)

    def connect(self) -> None:
        run(["adb", "connect", self.serial], timeout=30, check=False)
        time.sleep(1)
        self.run("wait-for-device", timeout=60)
        state = self.run("get-state", timeout=15, check=False).strip()
        if state != "device":
            raise QualificationError(f"ADB device is not ready: {state or 'unknown'}")

    def tap(self, x: int, y: int) -> None:
        self.shell(f"input tap {x} {y}")

    def key(self, code: str) -> None:
        self.shell(f"input keyevent {code}")

    def pull(self, remote: str, local: Path, timeout: int = 120) -> None:
        run(["adb", "-s", self.serial, "pull", remote, str(local)], timeout=timeout)

    def dump_ui(self) -> list[dict]:
        remote = f"/sdcard/mibox4-qual-{os.getpid()}.xml"
        with tempfile.TemporaryDirectory() as tmp:
            local = Path(tmp) / "ui.xml"
            self.shell(f"uiautomator dump {remote}", timeout=30, check=False)
            try:
                self.pull(remote, local)
                root = ET.parse(local).getroot()
            finally:
                self.shell(f"rm -f {remote}", check=False)
        nodes: list[dict] = []
        for node in root.iter():
            text = (node.get("text") or "").strip()
            desc = (node.get("content-desc") or "").strip()
            bounds = parse_bounds(node.get("bounds") or "")
            if not (text or desc) or bounds is None:
                continue
            x1, y1, x2, y2 = bounds
            nodes.append({
                "text": text,
                "desc": desc,
                "bounds": bounds,
                "center": ((x1 + x2) // 2, (y1 + y2) // 2),
                "clickable": node.get("clickable") == "true",
            })
        return nodes

    def package_info(self) -> dict[str, str]:
        raw = self.shell(f"dumpsys package {PACKAGE}", timeout=30)
        fields: dict[str, str] = {}
        patterns = {
            "versionCode": r"versionCode=(\d+)",
            "versionName": r"versionName=(\S+)",
            "dataDir": r"dataDir=(\S+)",
            "firstInstallTime": r"firstInstallTime=(.+)",
            "lastUpdateTime": r"lastUpdateTime=(.+)",
            "codePath": r"codePath=(\S+)",
        }
        for key, pattern in patterns.items():
            match = re.search(pattern, raw)
            fields[key] = match.group(1).strip() if match else ""
        return fields

    def installed_apk(self) -> tuple[Path, str]:
        path = self.shell(f"pm path {PACKAGE}", timeout=20).removeprefix("package:").strip()
        if not path:
            raise QualificationError("Installed package path is missing")
        local = Path(tempfile.mkdtemp(prefix="mibox4-installed-")) / "base.apk"
        self.pull(path, local)
        digest = run(["sha256sum", str(local)]).split()[0]
        return local, digest

    def logcat_clear(self) -> None:
        self.run("logcat", "-c", check=False)

    def logcat(self) -> str:
        return self.run("logcat", "-d", "-v", "time", timeout=30, check=False)


def find_node(nodes: list[dict], *, text: str | None = None, desc: str | None = None,
              contains: bool = False, min_y: int = -1) -> dict | None:
    for node in nodes:
        if min_y >= 0 and node["bounds"][1] < min_y:
            continue
        for key, wanted in (("text", text), ("desc", desc)):
            if wanted is None:
                continue
            value = node[key]
            if (contains and wanted in value) or (not contains and value == wanted):
                return node
    return None


def wait_text(adb: Adb, text: str, timeout: int = 20, contains: bool = False) -> dict:
    deadline = time.time() + timeout
    last: list[dict] = []
    while time.time() < deadline:
        last = adb.dump_ui()
        node = find_node(last, text=text, contains=contains)
        if node:
            return node
        time.sleep(1)
    sample = [n["text"] or n["desc"] for n in last[:20]]
    raise QualificationError(f"UI text not found: {text!r}; visible sample={sample}")


def wait_desc(adb: Adb, desc: str, timeout: int = 20) -> dict:
    deadline = time.time() + timeout
    while time.time() < deadline:
        node = find_node(adb.dump_ui(), desc=desc)
        if node:
            return node
        time.sleep(1)
    raise QualificationError(f"UI content-desc not found: {desc!r}")



def restart_home(adb: Adb) -> None:
    adb.shell(f"am force-stop {PACKAGE}", check=False)
    time.sleep(1)
    adb.shell(f"am start -n {ACTIVITY}", check=False)
    time.sleep(8)
    text = " ".join((n["text"] or n["desc"]) for n in adb.dump_ui())
    if "الرئيسية" not in text and "NEO 4K" not in text:
        raise QualificationError("Home screen did not load after restart")

def tap_text(adb: Adb, text: str, timeout: int = 20, contains: bool = False) -> None:
    node = wait_text(adb, text, timeout=timeout, contains=contains)
    adb.tap(*node["center"])


def tap_desc(adb: Adb, desc: str, timeout: int = 20) -> None:
    node = wait_desc(adb, desc, timeout=timeout)
    adb.tap(*node["center"])



def handle_resume_dialog(adb: Adb, timeout: int = 12) -> None:
    """The details start action can open a resume prompt; choose resume deterministically."""
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = adb.dump_ui()
        if find_node(nodes, text="من البداية", contains=True):
            resume = find_node(nodes, text="اكمل المشاهدة", contains=True, min_y=500)
            if resume:
                adb.tap(*resume["center"])
                time.sleep(1)
            return
        time.sleep(1)

def first_title(adb: Adb, *, kind: str) -> dict:
    nodes = adb.dump_ui()
    preferred = {
        "live": ("AR: ", "AR| "),
        "movie": ("(20", ":"),
        "series": (":", "("),
    }[kind]
    candidates: list[dict] = []
    for node in nodes:
        text = node["text"]
        if not text or text in KNOWN_SIDEBAR or len(text) < 6:
            continue
        if node["bounds"][1] < 380:
            continue
        if any(text.startswith(prefix) or prefix in text for prefix in preferred):
            candidates.append(node)
    if not candidates:
        for node in nodes:
            if node["clickable"] and node["bounds"][1] > 380 and len(node["text"] or node["desc"]) > 6:
                candidates.append(node)
    if not candidates:
        raise QualificationError(f"No {kind} title candidate found in UI")
    return candidates[0]


def wait_playback(adb: Adb, kind: str, timeout: int = 45) -> list[str]:
    deadline = time.time() + timeout
    required = (f"streamKind={kind}", "firstFrameRendered=true", "isPlaying=true")
    while time.time() < deadline:
        raw = adb.logcat()
        if all(marker in raw for marker in required):
            lines = [
                sanitize_log(line) for line in raw.splitlines()
                if (f"streamKind={kind}" in line or "first frame rendered" in line or "runtime generation" in line)
            ]
            return lines[-12:]
        time.sleep(2)
    raise QualificationError(f"No first-frame/playing evidence for {kind} within {timeout}s")


def verify_apk(apk: Path, expected_sha: str, expected_code: str, expected_name: str,
               expected_signer: str | None) -> dict:
    if not apk.is_file():
        raise QualificationError(f"APK missing: {apk}")
    digest = run(["sha256sum", str(apk)]).split()[0]
    if digest != expected_sha:
        raise QualificationError(f"APK SHA-256 mismatch: {digest} != {expected_sha}")
    aapt2 = which_tool("aapt2")
    apksigner = which_tool("apksigner")
    badging = run([aapt2, "dump", "badging", str(apk)])
    package = re.search(r"package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", badging)
    if not package or package.group(1) != PACKAGE:
        raise QualificationError("APK package identity mismatch")
    if package.group(2) != expected_code or package.group(3) != expected_name:
        raise QualificationError(
            f"APK version mismatch: {package.group(2)}/{package.group(3)} != {expected_code}/{expected_name}"
        )
    if "application-debuggable" in badging:
        raise QualificationError("APK is debuggable")
    native = re.search(r"native-code: (.+)", badging)
    abis = set(re.findall(r"'([^']+)'", native.group(1))) if native else set()
    if not EXPECTED_ABIS.issubset(abis):
        raise QualificationError(f"Missing approved ABIs: {sorted(EXPECTED_ABIS - abis)}")
    signer_text = run([apksigner, "verify", "--verbose", "--print-certs", str(apk)])
    signer = re.search(r"Signer #1 certificate SHA-256 digest: ([0-9a-f]+)", signer_text)
    if not signer:
        raise QualificationError("APK signer certificate missing")
    if expected_signer and signer.group(1).lower() != expected_signer.lower():
        raise QualificationError("APK signer does not match continuity baseline")
    if "Verifies" not in signer_text:
        raise QualificationError("APK signature verification failed")
    return {
        "sha256": digest,
        "bytes": apk.stat().st_size,
        "package": package.group(1),
        "versionCode": package.group(2),
        "versionName": package.group(3),
        "abis": sorted(abis),
        "signerSha256": signer.group(1).lower(),
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--expected-sha256", required=True)
    parser.add_argument("--expected-version-code", required=True)
    parser.add_argument("--expected-version-name", required=True)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--model", default="MIBOX4")
    parser.add_argument("--expected-signer-sha256")
    parser.add_argument("--signed-run-id")
    parser.add_argument("--source-sha")
    parser.add_argument("--artifact-name")
    parser.add_argument("--out", type=Path, required=True)
    parser.add_argument("--skip-install", action="store_true")
    args = parser.parse_args()

    args.out.mkdir(parents=True, exist_ok=True)
    adb = Adb(args.serial)
    adb.connect()
    model = adb.shell("getprop ro.product.model").strip()
    api = adb.shell("getprop ro.build.version.sdk").strip()
    if model != args.model:
        raise QualificationError(f"Unexpected device model: {model!r} != {args.model!r}")

    before = adb.package_info()
    installed_before, installed_before_sha = adb.installed_apk()
    signer_text = run([which_tool("apksigner"), "verify", "--verbose", "--print-certs", str(installed_before)])
    installed_signer = re.search(r"Signer #1 certificate SHA-256 digest: ([0-9a-f]+)", signer_text)
    if not installed_signer:
        raise QualificationError("Installed signer could not be read")
    expected_signer = args.expected_signer_sha256 or installed_signer.group(1)
    apk_info = verify_apk(
        args.apk, args.expected_sha256, args.expected_version_code,
        args.expected_version_name, expected_signer,
    )

    install_output = "skipped"
    if not args.skip_install:
        install_output = run(
            ["adb", "-s", args.serial, "install", "-r", str(args.apk)], timeout=180, check=False
        )
        if "Success" not in install_output:
            raise QualificationError(f"adb install -r failed: {install_output[-2000:]}")

    after = adb.package_info()
    installed_after, installed_after_sha = adb.installed_apk()
    if installed_after_sha != args.expected_sha256:
        raise QualificationError("Installed APK bytes differ from the signed artifact")
    if after["versionCode"] != args.expected_version_code or after["versionName"] != args.expected_version_name:
        raise QualificationError("Installed version differs from the signed artifact")
    if before["dataDir"] != after["dataDir"] or before["firstInstallTime"] != after["firstInstallTime"]:
        raise QualificationError("DataDir or firstInstallTime changed during in-place update")

    restart_home(adb)
    home = adb.dump_ui()
    home_text = " ".join((n["text"] or n["desc"]) for n in home)
    if "تسجيل الدخول" in home_text or "بيانات الدخول" in home_text:
        raise QualificationError("Login screen appeared; existing session was not preserved")

    profile = adb.dump_ui()
    profile_name = "الرئيسي" if "الرئيسي" in " ".join(n["text"] for n in profile) else ""
    if not profile_name:
        tap_desc(adb, "تغيير المستخدم")
        wait_text(adb, "من يشاهد الان")
        profile_nodes = adb.dump_ui()
        profile_text = " ".join(n["text"] for n in profile_nodes)
        if "الرئيسي" not in profile_text or "الحالي" not in profile_text:
            raise QualificationError("Existing profile is not present/current")
        profile_name = "الرئيسي"
        adb.key("KEYCODE_BACK")
        time.sleep(2)
    restart_home(adb)

    tap_desc(adb, "الاعدادات")
    wait_text(adb, "بيانات الاشتراك")
    settings_text = " ".join(n["text"] for n in adb.dump_ui())
    if "نشط" not in settings_text or "المتبقي" not in settings_text:
        raise QualificationError("Subscription is not active/visible in settings")
    restart_home(adb)

    playback: dict[str, list[str]] = {}
    for kind, section, title_wait in (
        ("live", "البث المباشر", "قناة"),
        ("movie", "الافلام", "فلم"),
        ("series", "المسلسلات", "مسلسل"),
    ):
        if kind != "live":
            adb.shell(f"am force-stop {PACKAGE}", check=False)
            time.sleep(1)
            adb.shell(f"am start -n {ACTIVITY}", check=False)
            time.sleep(8)
        tap_desc(adb, section)
        time.sleep(4)
        # The list/catalog must load before selecting an item.
        if title_wait not in " ".join(n["text"] for n in adb.dump_ui()):
            raise QualificationError(f"{kind} catalog did not load")
        item = first_title(adb, kind=kind)
        if kind == "live":
            adb.logcat_clear()
            adb.tap(*item["center"])
            playback[kind] = wait_playback(adb, kind)
            adb.shell(f"am force-stop {PACKAGE}", check=False)
            time.sleep(1)
            continue
        adb.tap(*item["center"])
        time.sleep(5)
        details = adb.dump_ui()
        start = (
            find_node(details, desc="ابدا المشاهدة")
            or find_node(details, desc="اكمل المشاهدة")
            or find_node(details, text="ابدا المشاهدة")
            or find_node(details, text="اكمل المشاهدة")
        )
        if not start:
            raise QualificationError(f"{kind} start/resume action not found")
        time.sleep(2)
        adb.logcat_clear()
        adb.tap(*start["center"])
        time.sleep(2)
        handle_resume_dialog(adb)
        try:
            playback[kind] = wait_playback(adb, kind, timeout=20)
        except QualificationError:
            # The first tap can race the details transition; a bounded second tap is safe.
            adb.tap(*start["center"])
            time.sleep(2)
            handle_resume_dialog(adb)
            playback[kind] = wait_playback(adb, kind, timeout=40)
        adb.shell(f"am force-stop {PACKAGE}", check=False)
        time.sleep(1)

    log = adb.logcat()
    crash_lines = [
        line for line in log.splitlines()
        if "FATAL EXCEPTION" in line or "ANR in sa.hulksa.player" in line or "Process: sa.hulksa.player" in line
    ]
    if crash_lines:
        raise QualificationError("Crash/ANR detected: " + "\n".join(crash_lines[-5:]))

    provenance = {}
    if args.signed_run_id:
        if not args.signed_run_id.isdigit() or int(args.signed_run_id) <= 0:
            raise QualificationError("Signed release run ID is invalid")
        provenance["signedRunId"] = int(args.signed_run_id)
    if args.source_sha:
        if not re.fullmatch(r"[0-9a-f]{40}", args.source_sha):
            raise QualificationError("Source SHA must be a full lowercase 40-character commit SHA")
        provenance["sourceSha"] = args.source_sha
    if args.artifact_name:
        provenance["artifactName"] = args.artifact_name

    summary = {
        "result": "PASS",
        "device": {"model": model, "api": api, "serial": "<redacted>"},
        "install": {"command": "adb install -r", "output": install_output.strip()[-200:], "skipped": args.skip_install},
        "before": before,
        "after": after,
        "installedApkSha256": installed_after_sha,
        "installedSignerSha256": installed_signer.group(1).lower(),
        "artifact": apk_info,
        "profile": profile_name,
        "subscription": "active/visible",
        "playback": playback,
        "crashScan": "PASS",
        "dataPreserved": before["dataDir"] == after["dataDir"] and before["firstInstallTime"] == after["firstInstallTime"],
        "provenance": provenance,
    }
    (args.out / "SUMMARY.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lines = [
        "# MIBOX4 Release Qualification",
        "",
        f"- Result: **PASS**",
        f"- Device: {model} / API {api}",
        f"- Installed: {after['versionName']} / {after['versionCode']}",
        f"- APK SHA-256: `{args.expected_sha256}`",
        f"- Signer: `{installed_signer.group(1).lower()}`",
        f"- DataDir preserved: `{summary['dataPreserved']}`",
        f"- Profile: {profile_name}",
        "- Subscription: active/visible",
        "- Live/Movies/Series playback: PASS (first frame + playing)",
        "- Crash/ANR scan: PASS",
        "- Install: `adb install -r` only",
    ]
    (args.out / "SUMMARY.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"FAIL: {error}", file=sys.stderr)
        raise SystemExit(1)
