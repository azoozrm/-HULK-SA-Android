from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
WORKFLOW = REPO_ROOT / ".github" / "workflows" / "mibox4-release-qualification.yml"
TOOL = REPO_ROOT / "tools" / "mibox4_release_qualification.py"
DOC = REPO_ROOT / "docs" / "android-engineering-lab" / "PHYSICAL-ENGINEERING-INSTANCES.md"


class Mibox4ReleaseQualificationContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.workflow = WORKFLOW.read_text(encoding="utf-8")
        cls.tool = TOOL.read_text(encoding="utf-8")
        cls.doc = DOC.read_text(encoding="utf-8")

    def test_workflow_binds_exact_signed_artifact_and_mibox4(self) -> None:
        for value in (
            "signed_run_id",
            "signed_artifact_name",
            "expected_source_sha",
            "expected_apk_sha256",
            "expected_signer_sha256",
            "expected_version_code",
            "expected_version_name",
            "--signed-run-id",
            "--source-sha",
            "--artifact-name",
            "runs-on: hulk-lab-smoke",
            "HULK_LAB_TV_SERIAL",
            "HULK_LAB_ANDROID_SDK",
        ):
            self.assertIn(value, self.workflow)
        self.assertIn("sha256sum -c signed-apk.sha256", self.workflow)
        self.assertIn("tools/mibox4_release_qualification.py", self.workflow)

    def test_workflow_does_not_install_debug_preview_or_test_packages(self) -> None:
        for forbidden in (
            "connectedDebugAndroidTest",
            "androidTest",
            "sa.hulksa.player.dev",
            "sa.hulksa.player.preview",
            "sa.hulksa.player.benchmark",
            "pm clear",
            "adb uninstall",
            "install-multiple",
        ):
            self.assertNotIn(forbidden, self.workflow)

    def test_tool_uses_only_signed_release_package_and_preserves_data(self) -> None:
        self.assertIn('PACKAGE = "sa.hulksa.player"', self.tool)
        self.assertIn('"install", "-r"', self.tool)
        self.assertIn("firstInstallTime", self.tool)
        self.assertIn("dataDir", self.tool)
        self.assertIn("Subscription is not active", self.tool)
        self.assertIn("firstFrameRendered=true", self.tool)
        self.assertIn("isPlaying=true", self.tool)
        for forbidden in ("pm clear", "adb uninstall", "connectedDebugAndroidTest"):
            self.assertNotIn(forbidden, self.tool)

    def test_contract_orders_sign_then_physical_then_publication(self) -> None:
        self.assertIn("sign the exact candidate", self.doc)
        self.assertIn("run MIBOX4 qualification on that same signed APK", self.doc)
        self.assertIn("then publish the tested bytes", self.doc)
        self.assertIn("Galaxy A06 is not required", self.doc)
        self.assertIn("Do not install a debug, preview, benchmark", self.doc)


if __name__ == "__main__":
    unittest.main()
