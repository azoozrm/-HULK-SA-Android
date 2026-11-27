from __future__ import annotations

import importlib.util
import contextlib
import io
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch


ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location("mibox4_release_qualification", ROOT / "tools/mibox4_release_qualification.py")
assert SPEC is not None and SPEC.loader is not None
QUAL = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = QUAL
SPEC.loader.exec_module(QUAL)


def log(tag: str, message: str, pid: int = 101) -> str:
    return f"11-27 06:00:00.000 {pid:5d} {pid:5d} I {tag}: {message}"


def session(kind: str, generation: str, pid: int = 101) -> str:
    return log("HulkAudioDiag", f"session generation={generation} streamKind={kind} device=Xiaomi/MIBOX4 sdk=28", pid)


def source(kind: str, generation: str, candidate: int = 0, pid: int = 101) -> str:
    return log("HulkAudioDiag", f"source generation={generation} streamKind={kind} candidate={candidate} sourceType=HLS", pid)


def runtime(generation: str, candidate: int = 0, *, frame: bool = True, pid: int = 101,
            event: str = "position_advancing") -> str:
    return log("HulkAudioDiag", f"runtime generation={generation} candidate={candidate} event={event} "
        f"audioPositionAdvancing=true playbackState=3 firstFrameRendered={str(frame).lower()} isPlaying=true", pid)


def frame(generation: str, candidate: int = 0, pid: int = 101) -> str:
    return log("HulkPlayer", f"first frame rendered t=100 renderTimeMs=100 generation={generation} candidate={candidate} output=Surface", pid)


class PlaybackWindow:
    """External device-log boundary; the actual qualification decision is not mocked."""

    def __init__(self, *lines: str):
        self.raw = "\n".join(lines)
        self.playback_pid = 101

    def logcat(self) -> str:
        return self.raw

    def require_same_process(self) -> None:
        pass


class PlaybackEvidenceTest(unittest.TestCase):
    def rejected(self, *lines: str) -> None:
        with patch.object(QUAL.time, "sleep", return_value=None):
            with self.assertRaises(QUAL.QualificationError):
                QUAL.wait_playback(PlaybackWindow(*lines), "series", timeout=0.02)

    def test_unrelated_playback_lifetimes_do_not_qualify(self) -> None:
        self.rejected(session("series", "g2:series:10:10"), source("series", "g2:series:10:10"),
                      runtime("g1:movie:11:11", pid=102))

    def test_different_source_attempt_does_not_qualify(self) -> None:
        generation = "g1:series:10:10"
        self.rejected(session("series", generation), source("series", generation), runtime(generation),
                      source("series", generation, 1), runtime(generation, 1, frame=False))

    def test_runtime_error_is_not_a_playing_observation(self) -> None:
        generation = "g1:series:10:10"
        self.rejected(session("series", generation), source("series", generation),
                      runtime(generation, event="player_error"))

    def test_matching_playback_can_join_first_frame_and_audio_evidence_in_either_order(self) -> None:
        generation = "g7:series:10:10"
        for events in ((frame(generation), runtime(generation, frame=False)),
                       (runtime(generation, frame=False), frame(generation))):
            with self.subTest(events=events):
                with patch.object(QUAL.time, "sleep", return_value=None):
                    proof = QUAL.wait_playback(PlaybackWindow(session("series", generation),
                        source("series", generation), *events), "series", timeout=0.02)
                self.assertEqual("series", proof["streamKind"])
                self.assertEqual(101, proof["processPid"])
                self.assertEqual("g7", proof["generation"])
                self.assertEqual(0, proof["candidateIndex"])
                self.assertIs(proof["firstFrameRendered"], True)
                self.assertIs(proof["isPlaying"], True)


def node(*, text: str = "", desc: str = "") -> dict:
    return {"text": text, "desc": desc, "bounds": (0, 0, 100, 100), "center": (50, 50), "clickable": True}


class ProfileDevice:
    def __init__(self, current: bool = True, name: str = "ملف تجريبي"):
        self.picker = False
        self.current = current
        self.name = name

    def dump_ui(self) -> list[dict]:
        if not self.picker:
            return [node(desc="تغيير المستخدم")]
        nodes = [node(text="من يشاهد الان ؟"), node(text=self.name)]
        if self.current:
            nodes.append(node(text="الحالي"))
        return nodes

    def tap(self, *_: int) -> None:
        self.picker = True

    def key(self, code: str) -> None:
        if code == "KEYCODE_BACK":
            self.picker = False


class ProfileVerificationTest(unittest.TestCase):
    def test_existing_picker_heading_and_current_badge_qualify_without_selecting_profile(self) -> None:
        verify = getattr(QUAL, "verify_current_profile", None)
        self.assertTrue(callable(verify), "The real profile verification must be independently exercised")
        device = ProfileDevice()
        self.assertEqual("current/visible", verify(device))
        self.assertFalse(device.picker)
        with self.assertRaises(QUAL.QualificationError):
            verify(ProfileDevice(current=False))

    def test_a_profile_name_that_contains_current_is_not_the_current_badge(self) -> None:
        with self.assertRaises(QUAL.QualificationError):
            QUAL.verify_current_profile(ProfileDevice(current=False, name="ملف الحالي"))


class JournalDevice:
    def __init__(self):
        self.lines: list[str] = []
        self.counter = 0

    def log_marker(self) -> str:
        self.counter += 1
        marker = f"qualification-{self.counter}"
        self.lines.append(log("HulkMiboxQual", marker, 99))
        return marker

    def logcat(self) -> str:
        return "\n".join(self.lines)

    def process_pid(self) -> int:
        return 101


class CrashCoverageTest(unittest.TestCase):
    def test_earlier_application_crash_cannot_be_discarded_by_the_next_checkpoint(self) -> None:
        make_window = getattr(QUAL, "QualificationLog", None)
        self.assertTrue(callable(make_window), "A non-clearing checkpoint journal is required")
        device = JournalDevice()
        window = make_window(device)
        device.lines.append(log("AndroidRuntime", "Process: sa.hulksa.player, PID: 101"))
        with self.assertRaises(QUAL.QualificationError):
            window.checkpoint("profile")

    def test_unrelated_process_failure_does_not_fail_application_qualification(self) -> None:
        make_window = getattr(QUAL, "QualificationLog", None)
        self.assertTrue(callable(make_window))
        device = JournalDevice()
        window = make_window(device)
        device.lines.append(log("AndroidRuntime", "Process: example.other.app, PID: 808", 808))
        window.checkpoint("profile")
        self.assertEqual(["profile"], window.checkpoints)

    def test_missing_prior_marker_fails_closed(self) -> None:
        make_window = getattr(QUAL, "QualificationLog", None)
        self.assertTrue(callable(make_window))
        device = JournalDevice()
        window = make_window(device)
        device.lines.clear()
        with self.assertRaises(QUAL.QualificationError):
            window.checkpoint("profile")

    def test_native_application_crash_is_also_rejected(self) -> None:
        device = JournalDevice()
        window = QUAL.QualificationLog(device)
        device.lines.append(log("DEBUG", "Cmdline: sa.hulksa.player", 808))
        with self.assertRaises(QUAL.QualificationError):
            window.checkpoint("before-settings")

    def test_earlier_playback_observation_is_not_reused_after_fresh_start_checkpoint(self) -> None:
        device = JournalDevice()
        window = QUAL.QualificationLog(device)
        generation = "g1:series:10:10"
        device.lines.extend((session("series", generation), source("series", generation), runtime(generation)))
        window.begin_playback("series-start")
        with patch.object(QUAL.time, "sleep", return_value=None):
            with self.assertRaises(QUAL.PlaybackTimeout):
                QUAL.wait_playback(window, "series", timeout=0.02)
        generation = "g2:series:20:20"
        device.lines.extend((session("series", generation), source("series", generation), runtime(generation)))
        self.assertEqual("g2", QUAL.wait_playback(window, "series", timeout=0.02)["generation"])


class UpdatePreflightTest(unittest.TestCase):
    def test_rejects_missing_preservation_baseline_and_different_signer_before_install(self) -> None:
        validate = getattr(QUAL, "verify_update_preflight", None)
        self.assertTrue(callable(validate), "Install eligibility must check the installed package before mutation")
        baseline = {"versionCode": "70", "versionName": "1.0.2", "dataDir": "/data/user/0/sa.hulksa.player",
                    "firstInstallTime": "2026-11-01", "codePath": "/data/app/package"}
        self.assertEqual("a" * 64, validate(baseline, "a" * 64, "a" * 64, "71"))
        for state, signer, version in ((dict(baseline, firstInstallTime=""), "a" * 64, "71"),
                                       (baseline, "b" * 64, "71"), (baseline, "a" * 64, "69")):
            with self.subTest(state=state, signer=signer, version=version):
                with self.assertRaises(QUAL.QualificationError):
                    validate(state, "a" * 64, signer, version)


class PrivacyTest(unittest.TestCase):
    def test_failed_device_command_does_not_include_private_command_output(self) -> None:
        with patch.object(QUAL.subprocess, "run", return_value=subprocess.CompletedProcess(
                ["adb"], 1, stdout="synthetic-private-stdout", stderr="synthetic-private-stderr")):
            with self.assertRaises(QUAL.QualificationError) as caught:
                QUAL.run(["adb", "-s", "synthetic-private-device", "shell", "getprop"])
        self.assertNotIn("synthetic-private", str(caught.exception))

    def test_failed_ui_lookup_does_not_emit_visible_customer_text(self) -> None:
        class Device:
            def dump_ui(self):
                return [node(text="synthetic-private-profile")]

        with patch.object(QUAL.time, "sleep", return_value=None):
            with self.assertRaises(QUAL.QualificationError) as caught:
                QUAL.wait_text(Device(), "من يشاهد الان ؟", timeout=0.02)
        self.assertNotIn("synthetic-private", str(caught.exception))


class FakeQualificationDevice(JournalDevice):
    """Simulated external ADB/SDK boundary; main's ordering, selectors and gates remain real."""

    def __init__(self):
        super().__init__()
        self.screen = "home"
        self.pid = 200
        self.version = "70"
        self.install_calls: list[tuple] = []

    def connect(self):
        pass

    def shell(self, command: str, **_):
        if command == "getprop ro.product.model":
            return "MIBOX4"
        if command == "getprop ro.build.version.sdk":
            return "28"
        if command.startswith("am force-stop "):
            self.screen = "stopped"
            return ""
        if command.startswith("am start -W -n "):
            self.screen = "home"
            self.pid += 1
            return "Status: ok"
        raise AssertionError("Unexpected synthetic device command")

    def process_pid(self):
        return self.pid

    def package_info(self):
        return {"versionCode": self.version, "versionName": "1.0.3" if self.version == "71" else "1.0.2",
                "dataDir": "/data/user/0/sa.hulksa.player", "firstInstallTime": "2026-11-01", "codePath": "/data/app/package"}

    def run(self, *args, **_):
        self.install_calls.append(args)
        self.version = "71"
        return "Success\n"

    def key(self, code):
        if code == "KEYCODE_BACK":
            self.screen = "home"

    @staticmethod
    def n(x, *, text="", desc="", y=50):
        result = node(text=text, desc=desc)
        result.update(bounds=(x - 2, y - 2, x + 2, y + 2), center=(x, y))
        return result

    def dump_ui(self):
        if self.screen == "home":
            return [self.n(1, text="الرئيسية"), self.n(2, desc="تغيير المستخدم"), self.n(3, desc="الاعدادات"),
                    self.n(4, desc="البث المباشر"), self.n(5, desc="الافلام"), self.n(6, desc="المسلسلات")]
        if self.screen == "profile":
            return [self.n(7, text="من يشاهد الان ؟"), self.n(8, text="الحالي")]
        if self.screen == "settings":
            return [self.n(7, text="بيانات الاشتراك"), self.n(8, text="نشط"), self.n(9, text="المتبقي")]
        if self.screen.endswith("-catalog"):
            kind = self.screen.split("-")[0]
            return [self.n(8, text={"live": "1 قناة", "movie": "1 فلم", "series": "1 مسلسل"}[kind]),
                    self.n(10, text={"live": "AR: Synthetic", "movie": "Synthetic (2026)", "series": "Synthetic: Test"}[kind], y=500)]
        if self.screen.endswith("-details"):
            return [self.n(11, desc="ابدا المشاهدة")]
        if self.screen.endswith("-resume"):
            return [self.n(12, text="من البداية", y=520), self.n(13, text="اكمل المشاهدة", y=540)]
        return []

    def tap(self, x, _y):
        if x in (2, 3, 4, 5, 6):
            self.screen = {2: "profile", 3: "settings", 4: "live-catalog", 5: "movie-catalog", 6: "series-catalog"}[x]
        elif x == 10:
            kind = self.screen.split("-")[0]
            if kind == "live":
                self.play(kind)
            else:
                self.screen = f"{kind}-details"
        elif x == 11:
            self.screen = self.screen.replace("-details", "-resume")
        elif x == 13:
            self.play(self.screen.split("-")[0])
        else:
            raise AssertionError("Unexpected synthetic UI action")

    def play(self, kind):
        self.screen = "player"
        generation = f"g1:{kind}:100:100"
        self.lines.extend((session(kind, generation, self.pid), source(kind, generation, pid=self.pid),
                           runtime(generation, pid=self.pid)))


class MainQualificationBehaviorTest(unittest.TestCase):
    def invoke(self, device, root, expected_cert):
        signer = "a" * 64
        candidate = {"sha256": "b" * 64, "signerSha256": signer, "package": "sa.hulksa.player",
                     "versionCode": "71", "versionName": "1.0.3", "abis": ["arm64-v8a", "armeabi-v7a", "x86_64"], "bytes": 10}

        def installed(_device, state):
            return dict(candidate, sha256="c" * 64 if state["versionCode"] == "70" else candidate["sha256"],
                        versionCode=state["versionCode"], versionName=state["versionName"])

        argv = ["qual", "--apk", str(root / "candidate.apk"), "--expected-sha256", candidate["sha256"],
                "--expected-version-code", "71", "--expected-version-name", "1.0.3", "--serial", "synthetic",
                "--expected-signer-sha256", expected_cert, "--signed-run-id", "10", "--source-sha", "1" * 40,
                "--artifact-name", "synthetic", "--out", str(root)]
        with patch.object(QUAL, "Adb", return_value=device), patch.object(QUAL, "inspect_installed_apk", side_effect=installed), \
                patch.object(QUAL, "verify_apk", return_value=candidate), patch.object(QUAL.sys, "argv", argv), \
                patch.object(QUAL.time, "sleep", return_value=None), contextlib.redirect_stdout(io.StringIO()):
            return QUAL.main()

    def test_complete_simulated_round_retains_all_each_phase_and_only_in_place_update(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            device = FakeQualificationDevice()
            self.assertEqual(0, self.invoke(device, root, "a" * 64))
            result = json.loads((root / "SUMMARY.json").read_text(encoding="utf-8"))
            self.assertEqual([("install", "-r", str(root / "candidate.apk"))], device.install_calls)
            self.assertEqual(["before-home", "before-profile", "before-settings", "before-install", "install",
                              "after-home", "after-profile", "after-settings", "live-start", "live-end",
                              "movie-start", "movie-end", "series-start", "series-end", "final"], result["crashCheckpoints"])
            self.assertEqual({"live", "movie", "series"}, set(result["playback"]))
            self.assertEqual(result["sessionBefore"], result["sessionAfter"])

    def test_wrong_installed_signer_never_reaches_install_or_writes_pass(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            device = FakeQualificationDevice()
            with self.assertRaises(QUAL.QualificationError):
                self.invoke(device, root, "b" * 64)
            self.assertEqual([], device.install_calls)
            self.assertFalse((root / "SUMMARY.json").exists())

    def test_installed_baseline_change_during_preflight_blocks_update(self):
        class ChangedDevice(FakeQualificationDevice):
            reads = 0

            def package_info(self):
                state = super().package_info()
                self.reads += 1
                if self.reads > 1:
                    state["codePath"] = "/data/app/changed-package"
                return state

        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            device = ChangedDevice()
            with self.assertRaises(QUAL.QualificationError):
                self.invoke(device, root, "a" * 64)
            self.assertEqual([], device.install_calls)
            self.assertFalse((root / "SUMMARY.json").exists())


if __name__ == "__main__":
    unittest.main()
