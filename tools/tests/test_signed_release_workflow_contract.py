from __future__ import annotations

import unittest
from pathlib import Path


REPO_ROOT = Path(__file__).resolve().parents[2]
SIGNED_WORKFLOW = REPO_ROOT / ".github" / "workflows" / "signed-release-qualification.yml"
MIBOX_WORKFLOW = REPO_ROOT / ".github" / "workflows" / "mibox4-release-qualification.yml"
MIBOX_TOOL = REPO_ROOT / "tools" / "mibox4_release_qualification.py"


class SignedReleaseWorkflowContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.workflow = SIGNED_WORKFLOW.read_text(encoding="utf-8")
        cls.mibox_workflow = MIBOX_WORKFLOW.read_text(encoding="utf-8")
        cls.tool = MIBOX_TOOL.read_text(encoding="utf-8")

    def test_signing_does_not_depend_on_the_emulator_smoke(self) -> None:
        for forbidden in (
            "production_smoke_run_id",
            "PRODUCTION_SMOKE_RUN_ID",
            "production-run",
            "production-artifacts",
        ):
            self.assertNotIn(forbidden, self.workflow)

    def test_official_sequence_is_sign_then_mibox4_then_eligibility(self) -> None:
        self.assertIn("name: Bind required evidence to exact current Official SHA", self.workflow)
        self.assertIn("needs: qualification-evidence", self.workflow)
        self.assertIn("needs: signing-preflight", self.workflow)
        self.assertIn("needs: signed-release", self.workflow)
        self.assertIn("needs: [signed-release, mibox4-qualification]", self.workflow)
        self.assertIn("needs: release-eligibility", self.workflow)

    def test_mibox4_qualifies_the_exact_signed_artifact(self) -> None:
        for value in (
            "runs-on: hulk-lab-smoke",
            "environment: production-e2e",
            "HULK_LAB_TV_SERIAL",
            "HULK_LAB_ANDROID_SDK",
            "EXPECTED_APK_SHA256",
            "EXPECTED_SIGNER_SHA256",
            "sha256sum -c signed-apk.sha256",
            "tools/mibox4_release_qualification.py",
            "--expected-signer-sha256",
            "--signed-run-id",
            "--source-sha",
            "--artifact-name",
            "HULK-SA-MIBOX4-RELEASE-QUALIFICATION-",
        ):
            self.assertIn(value, self.workflow)
        for forbidden in (
            "connectedDebugAndroidTest",
            "sa.hulksa.player.dev",
            "sa.hulksa.player.preview",
            "pm clear",
            "adb uninstall",
            "SM-A065F",
            "Galaxy A06",
        ):
            self.assertNotIn(forbidden, self.workflow)

    def test_final_eligibility_requires_exact_bytes_and_physical_pass(self) -> None:
        for value in (
            "verify-final",
            "FINAL-RELEASE-ELIGIBILITY.json",
            "--expected-apk-sha256",
            "--expected-signer-sha256",
            "--mibox4-summary",
            "verify-apk-signing.sh",
            "verify-android-architectures.py",
            "Official HEAD",
        ):
            self.assertIn(value, self.workflow)

    def test_production_signer_fingerprint_is_read_from_the_verified_artifact_not_job_output(self) -> None:
        self.assertNotIn("needs.signed-release.outputs.signer_sha256", self.workflow)
        self.assertNotIn('echo "signer_sha256=$signer_sha256" >> "$GITHUB_OUTPUT"', self.workflow)
        self.assertEqual(2, self.workflow.count("qualification_sha_gate.py read-signed-identity"))
        self.assertIn("--identity signed-artifact/EXACT-ARTIFACT-IDENTITY.txt", self.workflow)
        self.assertIn("--identity final-signed-artifact/EXACT-ARTIFACT-IDENTITY.txt", self.workflow)

    def test_integrated_and_standalone_physical_jobs_share_a_non_canceling_device_lock(self) -> None:
        for workflow in (self.workflow, self.mibox_workflow):
            self.assertIn("group: hulk-sa-official-mibox4-physical\n      cancel-in-progress: false", workflow)

    def test_standalone_mibox4_workflow_keeps_same_signing_binding(self) -> None:
        for value in (
            "expected_signer_sha256",
            "--expected-signer-sha256",
            "--signed-run-id",
            "--source-sha",
            "--artifact-name",
        ):
            self.assertIn(value, self.mibox_workflow)
        for value in (
            'parser.add_argument("--signed-run-id")',
            'parser.add_argument("--source-sha")',
            'parser.add_argument("--artifact-name")',
            '"provenance": provenance',
        ):
            self.assertIn(value, self.tool)


if __name__ == "__main__":
    unittest.main()
