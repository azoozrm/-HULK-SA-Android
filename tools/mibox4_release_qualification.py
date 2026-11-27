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
import uuid
import xml.etree.ElementTree as ET
from dataclasses import dataclass
from pathlib import Path

PACKAGE = "sa.hulksa.player"
ACTIVITY = f"{PACKAGE}/.TvMainActivity"
EXPECTED_ABIS = {"arm64-v8a", "armeabi-v7a", "x86_64"}
LOG_MARKER_TAG = "HulkMiboxQual"
PROFILE_HEADING = "من يشاهد الان ؟"
KNOWN_SIDEBAR = {
    "الرئيسية", "البث المباشر", "الافلام", "المسلسلات", "المفضلة",
    "البحث", "التنزيلات", "تغيير المستخدم", "الاعدادات",
}


class QualificationError(RuntimeError):
    pass


class PlaybackTimeout(QualificationError):
    pass


def run(cmd: list[str], timeout: int = 60, check: bool = True) -> str:
    # Commands and device output can contain private transport/account data. Do not export
    # their raw arguments, stdout, stderr, or exception representations into CI evidence.
    tool = Path(cmd[0]).name
    try:
        proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        raise QualificationError(f"{tool} command timed out after {timeout}s") from None
    except OSError:
        raise QualificationError(f"Unable to execute {tool}") from None
    if check and proc.returncode != 0:
        raise QualificationError(f"{tool} command failed (exit {proc.returncode})")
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


@dataclass(frozen=True)
class LogEntry:
    timestamp: str
    pid: int
    tag: str
    message: str
    raw: str


def log_entries(raw: str) -> list[LogEntry]:
    entries = []
    for line in raw.splitlines():
        match = re.match(r"^(\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d+)\s+(\d+)\s+\d+\s+[VDIWEFA]\s+([^:]+):\s?(.*)$", line)
        if match:
            entries.append(LogEntry(match[1], int(match[2]), match[3].strip(), match[4], line))
    return entries


def marker_index(entries: list[LogEntry], marker: str) -> int:
    matches = [i for i, entry in enumerate(entries) if entry.tag == LOG_MARKER_TAG and entry.message == marker]
    if len(matches) != 1:
        raise QualificationError("Required device log coverage marker is missing or ambiguous")
    return matches[0]


def require_no_app_failure(entries: list[LogEntry], pid: int | None = None) -> None:
    package_pattern = re.escape(PACKAGE) + r"(?::[\w.]+)?"
    for entry in entries:
        if entry.tag == "AndroidRuntime" and (
            re.match(rf"Process: {package_pattern}, PID: \d+\b", entry.message)
            or (pid is not None and entry.pid == pid and entry.message.startswith("FATAL EXCEPTION"))
        ):
            raise QualificationError("Application crash detected in the qualification log window")
        if entry.tag in {"ActivityManager", "ActivityTaskManager"} and re.match(
            rf"ANR in {package_pattern}(?=\s|$)", entry.message
        ):
            raise QualificationError("Application ANR detected in the qualification log window")
        if (entry.tag == "DEBUG" and (
                re.fullmatch(rf"Cmdline: {package_pattern}", entry.message)
                or re.search(rf">>> {package_pattern} <<<", entry.message)
            )) or (entry.tag == "libc" and pid is not None and entry.pid == pid
                   and entry.message.startswith("Fatal signal ")):
            raise QualificationError("Application native crash detected in the qualification log window")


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
        remote = f"/sdcard/mibox4-qual-{uuid.uuid4().hex}.xml"
        with tempfile.TemporaryDirectory() as tmp:
            local = Path(tmp) / "ui.xml"
            try:
                self.shell(f"uiautomator dump {remote}", timeout=30)
                self.pull(remote, local)
                root = ET.parse(local).getroot()
            finally:
                self.shell(f"rm -f {remote}", check=False)
        nodes: list[dict] = []
        for node in root.iter():
            if (node.get("package") != PACKAGE or node.get("password") == "true"
                    or node.get("editable") == "true" or (node.get("class") or "").endswith("EditText")):
                continue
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

    def installed_apk(self, destination: Path) -> str:
        paths = self.shell(f"pm path {PACKAGE}", timeout=20).splitlines()
        if len(paths) != 1 or not paths[0].startswith("package:/"):
            raise QualificationError("Expected one installed official APK")
        self.pull(paths[0].removeprefix("package:").strip(), destination)
        return run(["sha256sum", str(destination)]).split()[0]

    def process_pid(self) -> int:
        pid = self.shell(f"pidof {PACKAGE}", timeout=15).strip()
        if not re.fullmatch(r"[1-9]\d*", pid):
            raise QualificationError("Exactly one live official application process is required")
        return int(pid)

    def log_marker(self) -> str:
        # A random, non-secret marker synchronizes snapshots with the device log buffer.
        # Do not clear the device-wide buffer or rely on the workstation/device clock offset.
        marker = f"qualification-{uuid.uuid4().hex}"
        self.shell(f"log -p i -t {LOG_MARKER_TAG} {marker}", timeout=15)
        return marker

    def logcat(self) -> str:
        return self.run("logcat", "-d", "-v", "threadtime", "-b", "main", "-b", "system", "-b", "crash",
                        f"{LOG_MARKER_TAG}:I", "HulkPlayer:I", "HulkAudioDiag:I", "AndroidRuntime:E",
                        "ActivityManager:I", "ActivityTaskManager:I", "DEBUG:I", "libc:F", "*:S", timeout=30)


class QualificationLog:
    """Continuous coverage by adjacent, verified, non-destructive log checkpoints."""

    def __init__(self, adb: Adb):
        self.adb = adb
        self.marker = adb.log_marker()
        marker_index(log_entries(adb.logcat()), self.marker)
        self.checkpoints: list[str] = []
        self.playback_pid: int | None = None

    def checkpoint(self, stage: str) -> None:
        next_marker = self.adb.log_marker()
        entries = log_entries(self.adb.logcat())
        start = marker_index(entries, self.marker)
        end = marker_index(entries, next_marker)
        if end <= start:
            raise QualificationError("Device log checkpoints are not ordered")
        require_no_app_failure(entries[start + 1:end], self.playback_pid)
        self.marker = next_marker
        self.checkpoints.append(stage)

    def begin_playback(self, stage: str) -> None:
        self.checkpoint(stage)
        self.playback_pid = self.adb.process_pid()

    def logcat(self) -> str:
        entries = log_entries(self.adb.logcat())
        fresh = entries[marker_index(entries, self.marker) + 1:]
        require_no_app_failure(fresh, self.playback_pid)
        return "\n".join(entry.raw for entry in fresh)

    def require_same_process(self) -> None:
        if self.playback_pid is None or self.adb.process_pid() != self.playback_pid:
            raise QualificationError("Official application process changed during playback verification")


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
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        node = find_node(adb.dump_ui(), text=text, contains=contains)
        if node:
            return node
        time.sleep(1)
    raise QualificationError(f"Required UI text not found: {text!r}")


def wait_desc(adb: Adb, desc: str, timeout: int = 20) -> dict:
    deadline = time.time() + timeout
    while time.time() < deadline:
        node = find_node(adb.dump_ui(), desc=desc)
        if node:
            return node
        time.sleep(1)
    raise QualificationError(f"UI content-desc not found: {desc!r}")



def restart_home(adb: Adb) -> None:
    adb.shell(f"am force-stop {PACKAGE}")
    adb.shell(f"am start -W -n {ACTIVITY}", timeout=30)
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        nodes = adb.dump_ui()
        if find_node(nodes, text="تسجيل الدخول") or find_node(nodes, desc="تسجيل الدخول"):
            raise QualificationError("Login screen appeared; existing session was not preserved")
        if find_node(nodes, text="الرئيسية") or find_node(nodes, desc="الرئيسية"):
            adb.process_pid()
            return
        time.sleep(1)
    raise QualificationError("Authenticated Home screen did not load after restart")

def tap_text(adb: Adb, text: str, timeout: int = 20, contains: bool = False) -> None:
    node = wait_text(adb, text, timeout=timeout, contains=contains)
    adb.tap(*node["center"])


def tap_desc(adb: Adb, desc: str, timeout: int = 20) -> None:
    node = wait_desc(adb, desc, timeout=timeout)
    adb.tap(*node["center"])


def verify_current_profile(adb: Adb) -> str:
    tap_desc(adb, "تغيير المستخدم")
    wait_text(adb, PROFILE_HEADING)
    nodes = adb.dump_ui()
    # The source renders this badge only for the active profile. Never assume a particular
    # profile name, select another profile, or export the customer's visible name.
    if not any(node["text"] == "الحالي" or (node["clickable"] and "الحالي" in {
        part.strip() for part in re.split(r"[,،\n]", node["text"])
    }) for node in nodes):
        raise QualificationError("Existing current profile is not visible")
    adb.key("KEYCODE_BACK")
    return "current/visible"


def verify_signed_in_state(adb: Adb, logs: QualificationLog, prefix: str) -> dict:
    restart_home(adb)
    logs.checkpoint(f"{prefix}-home")
    profile = verify_current_profile(adb)
    logs.checkpoint(f"{prefix}-profile")
    restart_home(adb)
    tap_desc(adb, "الاعدادات")
    wait_text(adb, "بيانات الاشتراك")
    nodes = adb.dump_ui()
    if not find_node(nodes, text="نشط") or not find_node(nodes, text="المتبقي"):
        raise QualificationError("Subscription is not active/visible in settings")
    logs.checkpoint(f"{prefix}-settings")
    restart_home(adb)
    return {"home": True, "profile": profile, "subscription": "active/visible"}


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


def playback_evidence(entries: list[LogEntry], kind: str, pid: int) -> dict | None:
    """Only fresh observations from one app process, generation and source attempt count."""
    generation: str | None = None
    sequence: str | None = None
    candidate: int | None = None
    first_frame = playing = False
    observed: dict[str, str] = {}
    for entry in entries:
        if entry.pid != pid or entry.tag not in {"HulkAudioDiag", "HulkPlayer"}:
            continue
        message = entry.message
        match = re.search(r"\bgeneration=(g(\d+):(live|movie|series):-?\d+:-?\d+)(?=\s|$)", message)
        if not match:
            continue
        if entry.tag == "HulkAudioDiag" and message.startswith("session generation="):
            if match[3] == kind and f"streamKind={kind}" in message.split():
                generation, sequence = match[1], f"g{match[2]}"
                observed = {"session": entry.timestamp}
            else:
                generation = sequence = None
                observed = {}
            candidate = None
            first_frame = playing = False
            continue
        if match[1] != generation:
            continue
        if entry.tag == "HulkPlayer" and message.startswith("playback invalidated "):
            generation = sequence = None
            candidate = None
            first_frame = playing = False
            observed = {}
            continue
        candidate_match = re.search(r"\bcandidate=(\d+)(?=\s|$)", message)
        if not candidate_match:
            continue
        observed_candidate = int(candidate_match[1])
        if entry.tag == "HulkAudioDiag" and message.startswith("source generation="):
            if f"streamKind={kind}" not in message.split():
                candidate = None
            else:
                candidate = observed_candidate
            # A retry may reuse the same candidate index. Treat each prepare as a new attempt.
            first_frame = playing = False
            observed = {"session": observed["session"], "source": entry.timestamp}
            continue
        if candidate != observed_candidate:
            continue
        if entry.tag == "HulkPlayer" and message.startswith("first frame rendered "):
            first_frame = True
            observed["firstFrame"] = entry.timestamp
        elif entry.tag == "HulkAudioDiag" and message.startswith("runtime generation="):
            fields = set(message.split())
            if "firstFrameRendered=true" in fields:
                first_frame = True
                observed.setdefault("firstFrame", entry.timestamp)
            playing = {"event=position_advancing", "audioPositionAdvancing=true", "playbackState=3", "isPlaying=true"}.issubset(fields)
            if playing:
                observed["playing"] = entry.timestamp
            else:
                observed.pop("playing", None)
    if generation is None or sequence is None or candidate is None or not first_frame or not playing:
        return None
    # Export only structured, credential-safe facts; discard stream IDs, history IDs and raw log messages.
    return {"streamKind": kind, "processPid": pid, "generation": sequence, "candidateIndex": candidate,
            "firstFrameRendered": True, "isPlaying": True, "audioPositionAdvancing": True,
            "event": "position_advancing", "observedAtDeviceLogTime": observed}


def wait_playback(logs: QualificationLog, kind: str, timeout: int = 45) -> dict:
    if logs.playback_pid is None:
        raise QualificationError("Playback requires a fresh application process and log checkpoint")
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        entries = log_entries(logs.logcat())
        require_no_app_failure(entries, logs.playback_pid)
        proof = playback_evidence(entries, kind, logs.playback_pid)
        if proof is not None:
            logs.require_same_process()
            return proof
        time.sleep(min(2, max(0, deadline - time.monotonic())))
    raise PlaybackTimeout(f"No correlated first-frame/playing evidence for {kind} within {timeout}s")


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
    if expected_signer and signer.group(1).lower() != normalized_cert(expected_signer):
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


def normalized_cert(value: str) -> str:
    digest = re.sub(r"[:\s]", "", value).lower()
    if not re.fullmatch(r"[0-9a-f]{64}", digest):
        raise QualificationError("Invalid signer certificate SHA-256")
    return digest


def verify_update_preflight(before: dict[str, str], installed_signer: str,
                            expected_signer: str | None, expected_code: str) -> str:
    if any(not before.get(field) for field in ("versionCode", "versionName", "dataDir", "firstInstallTime", "codePath")):
        raise QualificationError("Required installed package preservation baseline is missing")
    if not re.fullmatch(r"[1-9]\d*", before["versionCode"]) or not re.fullmatch(r"[1-9]\d*", expected_code):
        raise QualificationError("Invalid installed or candidate versionCode")
    if int(expected_code) < int(before["versionCode"]):
        raise QualificationError("Candidate versionCode would downgrade the official application")
    signer = normalized_cert(installed_signer)
    if expected_signer and normalized_cert(expected_signer) != signer:
        raise QualificationError("Expected production signer does not match the installed official signer")
    return signer


def inspect_installed_apk(adb: Adb, state: dict[str, str]) -> dict:
    with tempfile.TemporaryDirectory(prefix="mibox4-installed-") as tmp:
        local = Path(tmp) / "base.apk"
        digest = adb.installed_apk(local)
        return verify_apk(local, digest, state.get("versionCode", ""), state.get("versionName", ""), None)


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

    # Reject bad provenance before any device operation.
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

    args.out.mkdir(parents=True, exist_ok=True)
    if (args.out / "SUMMARY.json").exists() or (args.out / "SUMMARY.md").exists():
        raise QualificationError("Qualification output already contains a result; use a new evidence directory")
    adb = Adb(args.serial)
    adb.connect()
    model = adb.shell("getprop ro.product.model").strip()
    api = adb.shell("getprop ro.build.version.sdk").strip()
    if args.model != "MIBOX4" or model != "MIBOX4":
        raise QualificationError("Only the approved MIBOX4 device may be qualified")

    before = adb.package_info()
    installed_before = inspect_installed_apk(adb, before)
    expected_signer = verify_update_preflight(before, installed_before["signerSha256"],
                                             args.expected_signer_sha256, args.expected_version_code)
    apk_info = verify_apk(
        args.apk, args.expected_sha256, args.expected_version_code,
        args.expected_version_name, expected_signer,
    )

    logs = QualificationLog(adb)
    session_before = verify_signed_in_state(adb, logs, "before")
    logs.checkpoint("before-install")
    if adb.package_info() != before:
        raise QualificationError("Installed official package baseline changed during preflight")

    install_output = "skipped"
    if not args.skip_install:
        result = adb.run("install", "-r", str(args.apk), timeout=180)
        if not any(line.strip() == "Success" for line in result.splitlines()):
            raise QualificationError("adb install -r did not report Success")
        install_output = "Success"
    logs.checkpoint("install")

    after = adb.package_info()
    installed_after = inspect_installed_apk(adb, after)
    if installed_after["sha256"] != args.expected_sha256:
        raise QualificationError("Installed APK bytes differ from the signed artifact")
    if installed_after["signerSha256"] != expected_signer:
        raise QualificationError("Installed signer differs from the previous official signer")
    if after["versionCode"] != args.expected_version_code or after["versionName"] != args.expected_version_name:
        raise QualificationError("Installed version differs from the signed artifact")
    if before["dataDir"] != after["dataDir"] or before["firstInstallTime"] != after["firstInstallTime"]:
        raise QualificationError("DataDir or firstInstallTime changed during in-place update")

    session_after = verify_signed_in_state(adb, logs, "after")
    if session_before != session_after:
        raise QualificationError("Existing signed-in state was not preserved")

    playback: dict[str, dict] = {}
    for kind, section, title_wait in (
        ("live", "البث المباشر", "قناة"),
        ("movie", "الافلام", "فلم"),
        ("series", "المسلسلات", "مسلسل"),
    ):
        if kind != "live":
            restart_home(adb)
        tap_desc(adb, section)
        time.sleep(4)
        # The list/catalog must load before selecting an item.
        if title_wait not in " ".join(n["text"] for n in adb.dump_ui()):
            raise QualificationError(f"{kind} catalog did not load")
        item = first_title(adb, kind=kind)
        if kind == "live":
            logs.begin_playback(f"{kind}-start")
            adb.tap(*item["center"])
            playback[kind] = wait_playback(logs, kind)
            adb.shell(f"am force-stop {PACKAGE}")
            logs.checkpoint(f"{kind}-end")
            logs.playback_pid = None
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
        logs.begin_playback(f"{kind}-start")
        adb.tap(*start["center"])
        time.sleep(2)
        handle_resume_dialog(adb)
        try:
            playback[kind] = wait_playback(logs, kind, timeout=20)
        except PlaybackTimeout:
            # Retry only when the real details action is still present. Never retry a crash,
            # missing log evidence or a tap against a stale coordinate inside the player.
            details = adb.dump_ui()
            retry = (find_node(details, desc="ابدا المشاهدة") or find_node(details, desc="اكمل المشاهدة")
                     or find_node(details, text="ابدا المشاهدة") or find_node(details, text="اكمل المشاهدة"))
            if retry is None:
                raise
            logs.begin_playback(f"{kind}-retry")
            adb.tap(*retry["center"])
            time.sleep(2)
            handle_resume_dialog(adb)
            playback[kind] = wait_playback(logs, kind, timeout=40)
        adb.shell(f"am force-stop {PACKAGE}")
        logs.checkpoint(f"{kind}-end")
        logs.playback_pid = None

    logs.checkpoint("final")

    summary = {
        "result": "PASS",
        "device": {"model": model, "api": api, "serial": "<redacted>"},
        "install": {"command": "adb install -r", "output": install_output.strip()[-200:], "skipped": args.skip_install},
        "before": before,
        "after": after,
        "beforeApkSha256": installed_before["sha256"],
        "beforeSignerSha256": installed_before["signerSha256"],
        "installedApkSha256": installed_after["sha256"],
        "installedSignerSha256": installed_after["signerSha256"],
        "artifact": apk_info,
        "profile": session_after["profile"],
        "subscription": "active/visible",
        "sessionBefore": session_before,
        "sessionAfter": session_after,
        "playback": playback,
        "crashScan": "PASS",
        "crashCheckpoints": logs.checkpoints,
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
        f"- Signer: `{installed_after['signerSha256']}`",
        f"- DataDir preserved: `{summary['dataPreserved']}`",
        f"- Profile: {session_after['profile']} (before and after)",
        "- Subscription: active/visible",
        "- Live/Movies/Series playback: PASS (same process/generation/source: first frame + playing)",
        "- Crash/ANR scan: PASS (adjacent non-clearing checkpoints)",
        "- Install: `adb install -r` only",
    ]
    (args.out / "SUMMARY.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except QualificationError as error:
        print(f"FAIL: {error}", file=sys.stderr)
        raise SystemExit(1)
    except Exception as error:
        print(f"FAIL: unexpected {type(error).__name__}", file=sys.stderr)
        raise SystemExit(1)
