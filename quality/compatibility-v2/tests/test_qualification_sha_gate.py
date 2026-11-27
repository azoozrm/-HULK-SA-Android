from __future__ import annotations

import importlib.util
import json
import sys
import tempfile
import unittest
from pathlib import Path

MODULE_PATH = Path(__file__).parents[1] / "qualification_sha_gate.py"
SPEC = importlib.util.spec_from_file_location("compatibility_v2_qualification_sha", MODULE_PATH)
MODULE = importlib.util.module_from_spec(SPEC)
assert SPEC.loader is not None
sys.modules[SPEC.name] = MODULE
SPEC.loader.exec_module(MODULE)

TARGET = "1" * 40
OTHER = "2" * 40
REPO = "azoozrm/-HULK-SA-Android"
BRANCH = MODULE.OFFICIAL_BRANCH


class QualificationShaGateTest(unittest.TestCase):
    def run_payload(self, run_id: int, workflow: str, *, sha: str = TARGET, branch: str = BRANCH) -> dict:
        return {
            "id": run_id,
            "repository": {"full_name": REPO},
            "head_branch": branch,
            "head_sha": sha,
            "path": workflow,
            "status": "completed",
            "conclusion": "success",
        }

    def artifact(self, name: str, run_id: int, *, sha: str = TARGET, expired: bool = False) -> dict:
        return {
            "name": name,
            "expired": expired,
            "workflow_run": {"id": run_id, "head_sha": sha},
        }

    def valid_contract(self, root: Path) -> dict:
        matrix = root / "device-matrix.json"
        matrix.write_text(json.dumps({"profiles": [{"id": "phone"}, {"id": "tv-4k"}]}), encoding="utf-8")
        canonical_id, full_id = 10, 20
        return {
            "expected_repo": REPO,
            "expected_branch": BRANCH,
            "target_sha": TARGET,
            "checkout_sha": TARGET,
            "execution_sha": TARGET,
            "execution_ref": f"refs/heads/{BRANCH}",
            "official_head_start": TARGET,
            "official_head_end": TARGET,
            "canonical_run": self.run_payload(canonical_id, MODULE.EXPECTED_WORKFLOWS["canonical"]),
            "canonical_artifacts": {
                "artifacts": [self.artifact(f"HULK-SA-BUILD-EVIDENCE-{canonical_id}", canonical_id)]
            },
            "full_run": self.run_payload(full_id, MODULE.EXPECTED_WORKFLOWS["full"]),
            "full_artifacts": {
                "artifacts": [
                    self.artifact(f"HULK-SA-COMPATIBILITY-V2-BINARIES-{full_id}", full_id),
                    self.artifact(f"HULK-SA-COMPATIBILITY-V2-RUNTIME-phone-{full_id}", full_id),
                    self.artifact(f"HULK-SA-COMPATIBILITY-V2-RUNTIME-tv-4k-{full_id}", full_id),
                ]
            },
            "device_matrix": matrix,
        }

    def test_exact_official_sha_and_same_sha_evidence_pass(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            MODULE.verify_exact_qualification(**self.valid_contract(Path(temp)))

    def test_signed_workflow_execution_sha_must_equal_target(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["execution_sha"] = OTHER
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_signed_workflow_execution_ref_must_be_official_branch(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["execution_ref"] = "refs/heads/feature/modified-qualification"
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_stale_evidence_sha_fails_closed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["full_run"]["head_sha"] = OTHER
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_non_official_evidence_ref_fails_closed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["full_run"]["head_branch"] = "feature/not-official"
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_official_head_change_during_qualification_fails_closed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["official_head_end"] = OTHER
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_missing_or_expired_full_matrix_evidence_fails_closed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["full_artifacts"]["artifacts"][1]["expired"] = True
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_artifact_without_run_provenance_fails_closed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            del contract["canonical_artifacts"]["artifacts"][0]["workflow_run"]
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_wrong_workflow_cannot_impersonate_required_evidence(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_contract(Path(temp))
            contract["canonical_run"]["path"] = ".github/workflows/other.yml"
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_exact_qualification(**contract)

    def test_signed_metadata_keeps_physical_qualification_pending(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            out = Path(temp) / "SIGNED-QUALIFICATION.json"
            MODULE.write_signed_metadata(
                out=out,
                source_sha=TARGET,
                canonical_run_id="10",
                full_run_id="20",
            )
            payload = json.loads(out.read_text(encoding="utf-8"))
            self.assertEqual(TARGET, payload["source_sha"])
            self.assertEqual("PENDING", payload["evidence"]["physical_devices"]["status"])
            self.assertEqual("PENDING_PHYSICAL_QUALIFICATION", payload["release_readiness_status"])

    def final_summary(self, root: Path, apk: Path) -> Path:
        digest = MODULE.sha256_file(apk)
        signed_in_state = {"home": True, "profile": "current/visible", "subscription": "active/visible"}
        playback = {
            kind: {"streamKind": kind, "processPid": 101, "generation": f"g{index + 1}", "candidateIndex": 0,
                   "firstFrameRendered": True, "isPlaying": True, "audioPositionAdvancing": True,
                   "event": "position_advancing", "observedAtDeviceLogTime": {
                       "session": "11-27 06:00:00.000", "source": "11-27 06:00:00.100",
                       "firstFrame": "11-27 06:00:01.000", "playing": "11-27 06:00:01.100",
                   }} for index, kind in enumerate(("live", "movie", "series"))
        }
        summary = {
            "result": "PASS",
            "device": {"model": "MIBOX4", "api": "35", "serial": "<redacted>"},
            "install": {"command": "adb install -r", "output": "Success", "skipped": False},
            "before": {"versionCode": "70", "versionName": "1.0.2", "dataDir": "/data/user/0/sa.hulksa.player", "firstInstallTime": "2026-11-01"},
            "after": {"versionCode": "71", "versionName": "1.0.3", "dataDir": "/data/user/0/sa.hulksa.player", "firstInstallTime": "2026-11-01"},
            "beforeApkSha256": "b" * 64,
            "beforeSignerSha256": "a" * 64,
            "installedApkSha256": digest,
            "installedSignerSha256": "a" * 64,
            "artifact": {
                "sha256": digest,
                "bytes": apk.stat().st_size,
                "package": "sa.hulksa.player",
                "versionCode": "71",
                "versionName": "1.0.3",
                "abis": ["arm64-v8a", "armeabi-v7a", "x86_64"],
                "signerSha256": "a" * 64,
            },
            "profile": "current/visible",
            "subscription": "active/visible",
            "sessionBefore": signed_in_state,
            "sessionAfter": signed_in_state,
            "playback": playback,
            "crashScan": "PASS",
            "crashCheckpoints": ["before-home", "before-profile", "before-settings", "before-install", "install",
                                 "after-home", "after-profile", "after-settings", "live-start", "live-end",
                                 "movie-start", "movie-end", "series-start", "series-end", "final"],
            "dataPreserved": True,
            "provenance": {
                "signedRunId": 40,
                "sourceSha": TARGET,
                "artifactName": "HULK-SA-SIGNED-RELEASE-QUALIFICATION",
            },
        }
        path = root / "SUMMARY.json"
        path.write_text(json.dumps(summary), encoding="utf-8")
        return path

    def valid_final_contract(self, root: Path) -> dict:
        apk = root / "app-release.apk"
        apk.write_bytes(b"synthetic signed release apk")
        return {
            "target_sha": TARGET,
            "checkout_sha": TARGET,
            "official_head": TARGET,
            "signed_run_id": "40",
            "signed_artifact_name": "HULK-SA-SIGNED-RELEASE-QUALIFICATION",
            "canonical_run_id": "10",
            "full_run_id": "20",
            "apk": apk,
            "expected_apk_sha256": MODULE.sha256_file(apk),
            "expected_version_code": "71",
            "expected_version_name": "1.0.3",
            "expected_signer_sha256": "a" * 64,
            "mibox4_summary": self.final_summary(root, apk),
            "out": root / "FINAL-RELEASE-ELIGIBILITY.json",
        }

    def test_final_release_eligibility_binds_exact_signed_bytes(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            MODULE.verify_final_eligibility(**contract)
            payload = json.loads(contract["out"].read_text(encoding="utf-8"))
            self.assertEqual("ELIGIBLE", payload["release_readiness_status"])
            self.assertEqual("PASS", payload["evidence"]["physical_mibox4"]["status"])
            self.assertEqual(contract["expected_apk_sha256"], payload["artifact"]["sha256"])

    def test_final_release_eligibility_rejects_changed_signed_bytes(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            contract["apk"].write_bytes(b"different bytes")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_final_release_eligibility_rejects_signer_or_data_loss(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            summary = json.loads(contract["mibox4_summary"].read_text(encoding="utf-8"))
            summary["dataPreserved"] = False
            contract["mibox4_summary"].write_text(json.dumps(summary), encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_final_release_eligibility_rejects_unbound_mibox4_evidence(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            summary = json.loads(contract["mibox4_summary"].read_text(encoding="utf-8"))
            summary["provenance"]["signedRunId"] = 41
            contract["mibox4_summary"].write_text(json.dumps(summary), encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_final_release_eligibility_rejects_unstructured_playback(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            summary = json.loads(contract["mibox4_summary"].read_text(encoding="utf-8"))
            summary["playback"]["series"] = ["unstructured observation"]
            contract["mibox4_summary"].write_text(json.dumps(summary), encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_final_release_eligibility_rejects_missing_earlier_crash_checkpoint(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            summary = json.loads(contract["mibox4_summary"].read_text(encoding="utf-8"))
            summary["crashCheckpoints"].remove("before-profile")
            contract["mibox4_summary"].write_text(json.dumps(summary), encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_final_release_eligibility_rejects_missing_before_state_even_with_current_subscription(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            contract = self.valid_final_contract(Path(temp))
            summary = json.loads(contract["mibox4_summary"].read_text(encoding="utf-8"))
            summary.pop("sessionBefore")
            contract["mibox4_summary"].write_text(json.dumps(summary), encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                MODULE.verify_final_eligibility(**contract)

    def test_signed_identity_record_binds_fingerprint_to_expected_apk(self) -> None:
        read = getattr(MODULE, "read_signed_identity", None)
        self.assertTrue(callable(read), "Signed identity must travel in the verified artifact record")
        with tempfile.TemporaryDirectory() as temp:
            identity = Path(temp) / "EXACT-ARTIFACT-IDENTITY.txt"
            identity.write_text(f"APK SHA-256: {'a' * 64}\nSigner certificate SHA-256: {'b' * 64}\n", encoding="utf-8")
            self.assertEqual("b" * 64, read(identity, "a" * 64))
            with self.assertRaises(MODULE.QualificationError):
                read(identity, "c" * 64)
            identity.write_text(f"APK SHA-256: {'a' * 64}\nSigner certificate SHA-256: invalid\n", encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                read(identity, "a" * 64)
            identity.write_text(f"APK SHA-256: {'a' * 64}\nSigner certificate SHA-256: {'b' * 64}\nSigner certificate SHA-256: {'c' * 64}\n", encoding="utf-8")
            with self.assertRaises(MODULE.QualificationError):
                read(identity, "a" * 64)

    def test_current_head_must_still_equal_signed_source(self) -> None:
        with self.assertRaises(MODULE.QualificationError):
            MODULE.verify_current_head(target_sha=TARGET, checkout_sha=TARGET, official_head=OTHER)


if __name__ == "__main__":
    unittest.main()
