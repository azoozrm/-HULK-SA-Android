#!/usr/bin/env python3
"""Fail-closed exact-SHA contract for final HULK SA release qualification."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
from pathlib import Path
from typing import Any

SHA_PATTERN = re.compile(r"^[0-9a-f]{40}$")
DIGEST_PATTERN = re.compile(r"^[0-9a-f]{64}$")
PACKAGE_ID = "sa.hulksa.player"
OFFICIAL_BRANCH = "phase-3-v0.9.3.0-adaptive-foundation"
EXPECTED_WORKFLOWS = {
    "canonical": ".github/workflows/canonical-build.yml",
    "full": ".github/workflows/compatibility-v2-full.yml",
}
REQUIRED_MIBOX4_CHECKPOINTS = [
    "before-home", "before-profile", "before-settings", "before-install", "install",
    "after-home", "after-profile", "after-settings", "live-start", "live-end",
    "movie-start", "movie-end", "series-start", "series-end", "final",
]


class QualificationError(ValueError):
    pass


def validated_sha(label: str, value: str) -> str:
    normalized = value.strip().lower()
    if not SHA_PATTERN.fullmatch(normalized):
        raise QualificationError(f"{label} is not a full 40-character commit SHA")
    return normalized


def read_json(path: Path) -> dict[str, Any]:
    try:
        value = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise QualificationError(f"Unable to read {path}: {exc}") from exc
    if not isinstance(value, dict):
        raise QualificationError(f"{path} must contain a JSON object")
    return value


def run_id(run: dict[str, Any], label: str) -> int:
    value = run.get("id")
    if not isinstance(value, int) or value <= 0:
        raise QualificationError(f"{label} run has an invalid id")
    return value


def verify_run(
    *,
    label: str,
    run: dict[str, Any],
    expected_repo: str,
    expected_branch: str,
    expected_sha: str,
    expected_workflow: str,
) -> int:
    repository = run.get("repository")
    repo_name = repository.get("full_name") if isinstance(repository, dict) else None
    if repo_name != expected_repo:
        raise QualificationError(f"{label} run belongs to {repo_name!r}, expected {expected_repo!r}")
    if run.get("head_branch") != expected_branch:
        raise QualificationError(
            f"{label} run ref is {run.get('head_branch')!r}, expected Official Branch {expected_branch!r}"
        )
    actual_sha = validated_sha(f"{label} run head_sha", str(run.get("head_sha", "")))
    if actual_sha != expected_sha:
        raise QualificationError(f"{label} run SHA {actual_sha} does not match target {expected_sha}")
    path = str(run.get("path", "")).split("@", 1)[0]
    if path != expected_workflow:
        raise QualificationError(f"{label} run workflow is {path!r}, expected {expected_workflow!r}")
    if run.get("status") != "completed" or run.get("conclusion") != "success":
        raise QualificationError(
            f"{label} run is not a completed success: status={run.get('status')!r}, conclusion={run.get('conclusion')!r}"
        )
    return run_id(run, label)


def artifact_list(payload: dict[str, Any], label: str) -> list[dict[str, Any]]:
    artifacts = payload.get("artifacts")
    if not isinstance(artifacts, list):
        raise QualificationError(f"{label} artifacts response does not contain an artifacts list")
    return [item for item in artifacts if isinstance(item, dict)]


def verify_artifact(
    artifacts: list[dict[str, Any]],
    *,
    label: str,
    expected_name: str,
    expected_run_id: int,
    expected_sha: str,
) -> None:
    matches = [item for item in artifacts if item.get("name") == expected_name]
    if len(matches) != 1:
        raise QualificationError(f"{label} evidence artifact {expected_name!r} is missing or ambiguous")
    artifact = matches[0]
    if artifact.get("expired") is not False:
        raise QualificationError(f"{label} evidence artifact {expected_name!r} is expired or unavailable")
    workflow_run = artifact.get("workflow_run")
    if not isinstance(workflow_run, dict):
        raise QualificationError(f"{label} artifact is missing workflow-run provenance")
    if workflow_run.get("id") != expected_run_id:
        raise QualificationError(f"{label} artifact is attached to a different workflow run")
    artifact_sha = validated_sha(
        f"{label} artifact workflow_run.head_sha", str(workflow_run.get("head_sha", ""))
    )
    if artifact_sha != expected_sha:
        raise QualificationError(f"{label} artifact SHA {artifact_sha} does not match target {expected_sha}")


def expected_full_runtime_artifacts(device_matrix: Path, run_id_value: int) -> list[str]:
    matrix = read_json(device_matrix)
    profiles = matrix.get("profiles")
    if not isinstance(profiles, list) or not profiles:
        raise QualificationError("Compatibility V2 device matrix has no profiles")
    ids: list[str] = []
    for profile in profiles:
        if not isinstance(profile, dict) or not isinstance(profile.get("id"), str) or not profile["id"]:
            raise QualificationError("Compatibility V2 device matrix contains an invalid profile id")
        ids.append(profile["id"])
    return [f"HULK-SA-COMPATIBILITY-V2-RUNTIME-{profile_id}-{run_id_value}" for profile_id in ids]


def verify_exact_qualification(
    *,
    expected_repo: str,
    expected_branch: str,
    target_sha: str,
    checkout_sha: str,
    execution_sha: str,
    execution_ref: str,
    official_head_start: str,
    official_head_end: str,
    canonical_run: dict[str, Any],
    canonical_artifacts: dict[str, Any],
    full_run: dict[str, Any],
    full_artifacts: dict[str, Any],
    device_matrix: Path,
) -> None:
    target = validated_sha("target Official SHA", target_sha)
    expected_ref = f"refs/heads/{expected_branch}"
    if execution_ref != expected_ref:
        raise QualificationError(
            f"qualification execution ref is {execution_ref!r}, expected {expected_ref!r}"
        )

    comparisons = {
        "workflow execution SHA": execution_sha,
        "checked-out SHA": checkout_sha,
        "Official HEAD at qualification start": official_head_start,
        "Official HEAD after evidence validation": official_head_end,
    }
    for label, value in comparisons.items():
        actual = validated_sha(label, value)
        if actual != target:
            raise QualificationError(f"{label} {actual} does not match target {target}")

    canonical_id = verify_run(
        label="canonical build",
        run=canonical_run,
        expected_repo=expected_repo,
        expected_branch=expected_branch,
        expected_sha=target,
        expected_workflow=EXPECTED_WORKFLOWS["canonical"],
    )
    full_id = verify_run(
        label="Compatibility V2 Full Matrix",
        run=full_run,
        expected_repo=expected_repo,
        expected_branch=expected_branch,
        expected_sha=target,
        expected_workflow=EXPECTED_WORKFLOWS["full"],
    )
    verify_artifact(
        artifact_list(canonical_artifacts, "canonical build"),
        label="canonical build",
        expected_name=f"HULK-SA-BUILD-EVIDENCE-{canonical_id}",
        expected_run_id=canonical_id,
        expected_sha=target,
    )

    full_items = artifact_list(full_artifacts, "Compatibility V2 Full Matrix")
    verify_artifact(
        full_items,
        label="Compatibility V2 Full Matrix binaries",
        expected_name=f"HULK-SA-COMPATIBILITY-V2-BINARIES-{full_id}",
        expected_run_id=full_id,
        expected_sha=target,
    )
    for expected_name in expected_full_runtime_artifacts(device_matrix, full_id):
        verify_artifact(
            full_items,
            label="Compatibility V2 Full Matrix runtime",
            expected_name=expected_name,
            expected_run_id=full_id,
            expected_sha=target,
        )


def verify_current_head(*, target_sha: str, checkout_sha: str, official_head: str) -> None:
    target = validated_sha("target Official SHA", target_sha)
    for label, value in (("checked-out SHA", checkout_sha), ("current Official HEAD", official_head)):
        actual = validated_sha(label, value)
        if actual != target:
            raise QualificationError(f"{label} {actual} does not match target {target}")


def positive_run_id(label: str, value: str) -> int:
    if not str(value).isdigit() or int(value) <= 0:
        raise QualificationError(f"{label} is invalid")
    return int(value)


def write_signed_metadata(
    *,
    out: Path,
    source_sha: str,
    canonical_run_id: str,
    full_run_id: str,
) -> None:
    source = validated_sha("signed qualification source SHA", source_sha)
    canonical_id = positive_run_id("canonical build run id", canonical_run_id)
    full_id = positive_run_id("Full Matrix run id", full_run_id)
    payload = {
        "schema_version": 1,
        "qualification_kind": "hulk-sa-signed-release-exact-sha",
        "source_sha": source,
        "evidence": {
            "canonical_build": {"status": "PASS", "run_id": canonical_id},
            "compatibility_v2_full": {"status": "PASS", "run_id": full_id},
            "signed_artifacts": {"status": "PASS"},
            "physical_devices": {
                "status": "PENDING",
                "reason": "The exact signed bytes still require MIBOX4 release qualification",
            },
        },
        "release_readiness_status": "PENDING_PHYSICAL_QUALIFICATION",
        "release_readiness_reason": (
            "The signed artifact is not eligible for publication until the exact bytes pass "
            "MIBOX4 physical qualification in this release run"
        ),
    }
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(payload, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def read_signed_identity(path: Path, expected_apk_sha256: str) -> str:
    """Read the public certificate fingerprint from the same verified signed artifact.

    The signing job has already compared it to the protected production certificate. Do not
    depend on propagating a value equal to a GitHub secret through cross-job outputs.
    """
    expected = expected_apk_sha256.strip().lower()
    if not DIGEST_PATTERN.fullmatch(expected):
        raise QualificationError("Expected signed APK SHA-256 is invalid")
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except (OSError, UnicodeError) as error:
        raise QualificationError("Signed artifact identity record is unavailable") from error
    if len(lines) != 2:
        raise QualificationError("Signed artifact identity record is incomplete or ambiguous")
    apk_match = re.fullmatch(r"APK SHA-256: ([0-9a-f]{64})", lines[0])
    signer_match = re.fullmatch(r"Signer certificate SHA-256: ([0-9a-f]{64})", lines[1])
    if not apk_match or not signer_match or apk_match[1] != expected:
        raise QualificationError("Signed artifact identity record does not bind the expected APK and certificate")
    return signer_match[1]


def require_mapping(value: Any, label: str) -> dict[str, Any]:
    if not isinstance(value, dict):
        raise QualificationError(f"{label} must be a JSON object")
    return value


def verify_final_eligibility(
    *,
    target_sha: str,
    checkout_sha: str,
    official_head: str,
    signed_run_id: str,
    signed_artifact_name: str,
    canonical_run_id: str,
    full_run_id: str,
    apk: Path,
    expected_apk_sha256: str,
    expected_version_code: str,
    expected_version_name: str,
    expected_signer_sha256: str,
    mibox4_summary: Path,
    out: Path,
) -> None:
    target = validated_sha("final eligibility source SHA", target_sha)
    verify_current_head(target_sha=target, checkout_sha=checkout_sha, official_head=official_head)
    signed_id = positive_run_id("signed release run id", signed_run_id)
    canonical_id = positive_run_id("canonical build run id", canonical_run_id)
    full_id = positive_run_id("Full Matrix run id", full_run_id)

    apk_sha = expected_apk_sha256.strip().lower()
    signer_sha = expected_signer_sha256.strip().lower()
    if not DIGEST_PATTERN.fullmatch(apk_sha):
        raise QualificationError("expected APK SHA-256 is invalid")
    if not DIGEST_PATTERN.fullmatch(signer_sha):
        raise QualificationError("expected signer SHA-256 is invalid")
    if not expected_version_code.isdigit() or int(expected_version_code) <= 0:
        raise QualificationError("expected versionCode is invalid")
    if not expected_version_name:
        raise QualificationError("expected versionName is empty")

    if not apk.is_file():
        raise QualificationError(f"signed APK is missing: {apk}")
    actual_apk_sha = sha256_file(apk)
    if actual_apk_sha != apk_sha:
        raise QualificationError(
            f"signed APK SHA-256 {actual_apk_sha} does not match expected {apk_sha}"
        )

    summary = require_mapping(read_json(mibox4_summary), "MIBOX4 summary")
    if summary.get("result") != "PASS":
        raise QualificationError("MIBOX4 qualification did not produce a PASS result")
    device = require_mapping(summary.get("device"), "MIBOX4 device")
    if device.get("model") != "MIBOX4":
        raise QualificationError(f"MIBOX4 qualification device is {device.get('model')!r}")

    install = require_mapping(summary.get("install"), "MIBOX4 install")
    if install.get("command") != "adb install -r":
        raise QualificationError("MIBOX4 qualification did not use adb install -r")
    if install.get("skipped") is not False:
        raise QualificationError("MIBOX4 qualification skipped the in-place install")
    if install.get("output") != "Success":
        raise QualificationError("MIBOX4 qualification did not establish a successful in-place install")

    before = require_mapping(summary.get("before"), "MIBOX4 before state")
    after = require_mapping(summary.get("after"), "MIBOX4 after state")
    for field in ("dataDir", "firstInstallTime"):
        if not before.get(field) or before.get(field) != after.get(field):
            raise QualificationError(f"MIBOX4 qualification did not preserve {field}")
    if summary.get("dataPreserved") is not True:
        raise QualificationError("MIBOX4 qualification did not preserve application data")
    before_code = str(before.get("versionCode", ""))
    if (not before_code.isdigit() or int(before_code) <= 0 or int(before_code) > int(expected_version_code)
            or str(after.get("versionCode", "")) != expected_version_code
            or after.get("versionName") != expected_version_name):
        raise QualificationError("MIBOX4 before/after package versions do not prove an eligible update")
    if not DIGEST_PATTERN.fullmatch(str(summary.get("beforeApkSha256", ""))):
        raise QualificationError("MIBOX4 qualification is missing the installed baseline APK identity")
    if str(summary.get("beforeSignerSha256", "")).lower() != signer_sha:
        raise QualificationError("MIBOX4 installed baseline signer does not match the production signer")

    artifact = require_mapping(summary.get("artifact"), "MIBOX4 artifact")
    expected_fields = {
        "sha256": apk_sha,
        "package": PACKAGE_ID,
        "versionCode": expected_version_code,
        "versionName": expected_version_name,
        "signerSha256": signer_sha,
    }
    for field, expected in expected_fields.items():
        actual = str(artifact.get(field, "")).lower() if field == "signerSha256" else str(artifact.get(field, ""))
        if actual != expected:
            raise QualificationError(f"MIBOX4 artifact {field} is {actual!r}, expected {expected!r}")
    if str(summary.get("installedApkSha256", "")).lower() != apk_sha:
        raise QualificationError("installed APK bytes do not match the signed artifact")
    if str(summary.get("installedSignerSha256", "")).lower() != signer_sha:
        raise QualificationError("installed signer does not match the production signer")
    abis = set(artifact.get("abis") or [])
    if not {"arm64-v8a", "armeabi-v7a", "x86_64"}.issubset(abis):
        raise QualificationError(f"MIBOX4 artifact is missing supported ABIs: {sorted(abis)}")

    playback = require_mapping(summary.get("playback"), "MIBOX4 playback")
    for kind in ("live", "movie", "series"):
        evidence = require_mapping(playback.get(kind), f"MIBOX4 {kind} playback evidence")
        if (evidence.get("streamKind") != kind or type(evidence.get("processPid")) is not int
                or evidence["processPid"] <= 0 or not re.fullmatch(r"g[1-9]\d*", str(evidence.get("generation", "")))
                or type(evidence.get("candidateIndex")) is not int or evidence["candidateIndex"] < 0
                or evidence.get("event") != "position_advancing"
                or any(evidence.get(key) is not True for key in ("firstFrameRendered", "isPlaying", "audioPositionAdvancing"))):
            raise QualificationError(f"MIBOX4 {kind} playback evidence is incomplete or uncorrelated")
        times = require_mapping(evidence.get("observedAtDeviceLogTime"), f"MIBOX4 {kind} event times")
        if any(not re.fullmatch(r"\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d+", str(times.get(key, "")))
               for key in ("session", "source", "firstFrame", "playing")):
            raise QualificationError(f"MIBOX4 {kind} playback observation timestamps are missing")
    if summary.get("crashScan") != "PASS":
        raise QualificationError("MIBOX4 crash/ANR scan did not pass")
    checkpoints = summary.get("crashCheckpoints")
    optional = {"movie-retry", "series-retry"}
    if (not isinstance(checkpoints, list) or not all(isinstance(value, str) for value in checkpoints)
            or len(checkpoints) != len(set(checkpoints))
            or [value for value in checkpoints if value not in optional] != REQUIRED_MIBOX4_CHECKPOINTS
            or any(f"{kind}-retry" in checkpoints and not (
                checkpoints.index(f"{kind}-start") < checkpoints.index(f"{kind}-retry") < checkpoints.index(f"{kind}-end")
            ) for kind in ("movie", "series"))):
        raise QualificationError("MIBOX4 crash/ANR coverage is incomplete or unordered")
    if summary.get("subscription") != "active/visible":
        raise QualificationError("MIBOX4 subscription was not preserved as active/visible")
    expected_session = {"home": True, "profile": "current/visible", "subscription": "active/visible"}
    if (summary.get("profile") != "current/visible" or summary.get("sessionBefore") != expected_session
            or summary.get("sessionAfter") != expected_session):
        raise QualificationError("MIBOX4 qualification did not establish signed-in state before and after the update")

    provenance = require_mapping(summary.get("provenance"), "MIBOX4 provenance")
    if positive_run_id("MIBOX4 signed run id", str(provenance.get("signedRunId", ""))) != signed_id:
        raise QualificationError("MIBOX4 evidence is not bound to the signed release run")
    if provenance.get("sourceSha") != target:
        raise QualificationError("MIBOX4 evidence is not bound to the exact source SHA")
    if provenance.get("artifactName") != signed_artifact_name:
        raise QualificationError("MIBOX4 evidence is not bound to the signed artifact name")

    payload = {
        "schema_version": 1,
        "qualification_kind": "hulk-sa-final-release-eligibility",
        "source_sha": target,
        "signed_release_run_id": signed_id,
        "signed_artifact_name": signed_artifact_name,
        "artifact": {
            "sha256": apk_sha,
            "bytes": apk.stat().st_size,
            "package": PACKAGE_ID,
            "versionCode": expected_version_code,
            "versionName": expected_version_name,
            "signerSha256": signer_sha,
            "abis": sorted(abis),
        },
        "evidence": {
            "canonical_build": {"status": "PASS", "run_id": canonical_id},
            "compatibility_v2_full": {"status": "PASS", "run_id": full_id},
            "signed_artifacts": {"status": "PASS", "run_id": signed_id},
            "physical_mibox4": {"status": "PASS", "run_id": signed_id, "device": "MIBOX4"},
        },
        "release_readiness_status": "ELIGIBLE",
        "release_readiness_reason": (
            "The exact signed bytes passed MIBOX4 physical qualification and all exact-source gates"
        ),
    }
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(payload, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser()
    subparsers = parser.add_subparsers(dest="command", required=True)

    verify = subparsers.add_parser("verify-evidence")
    verify.add_argument("--expected-repo", required=True)
    verify.add_argument("--expected-branch", default=OFFICIAL_BRANCH)
    verify.add_argument("--target-sha", required=True)
    verify.add_argument("--checkout-sha", required=True)
    verify.add_argument("--execution-sha", required=True)
    verify.add_argument("--execution-ref", required=True)
    verify.add_argument("--official-head-start", required=True)
    verify.add_argument("--official-head-end", required=True)
    verify.add_argument("--canonical-run", type=Path, required=True)
    verify.add_argument("--canonical-artifacts", type=Path, required=True)
    verify.add_argument("--full-run", type=Path, required=True)
    verify.add_argument("--full-artifacts", type=Path, required=True)
    verify.add_argument(
        "--device-matrix",
        type=Path,
        default=Path("quality/compatibility-v2/config/device-matrix.json"),
    )

    head = subparsers.add_parser("verify-head")
    head.add_argument("--target-sha", required=True)
    head.add_argument("--checkout-sha", required=True)
    head.add_argument("--official-head", required=True)

    metadata = subparsers.add_parser("write-signed-metadata")
    metadata.add_argument("--out", type=Path, required=True)
    metadata.add_argument("--source-sha", required=True)
    metadata.add_argument("--canonical-run-id", required=True)
    metadata.add_argument("--full-run-id", required=True)

    identity = subparsers.add_parser("read-signed-identity")
    identity.add_argument("--identity", type=Path, required=True)
    identity.add_argument("--expected-apk-sha256", required=True)
    identity.add_argument("--out", type=Path, required=True)

    final = subparsers.add_parser("verify-final")
    final.add_argument("--target-sha", required=True)
    final.add_argument("--checkout-sha", required=True)
    final.add_argument("--official-head", required=True)
    final.add_argument("--signed-run-id", required=True)
    final.add_argument(
        "--signed-artifact-name",
        default="HULK-SA-SIGNED-RELEASE-QUALIFICATION",
    )
    final.add_argument("--canonical-run-id", required=True)
    final.add_argument("--full-run-id", required=True)
    final.add_argument("--apk", type=Path, required=True)
    final.add_argument("--expected-apk-sha256", required=True)
    final.add_argument("--expected-version-code", required=True)
    final.add_argument("--expected-version-name", required=True)
    final.add_argument("--expected-signer-sha256", required=True)
    final.add_argument("--mibox4-summary", type=Path, required=True)
    final.add_argument("--out", type=Path, required=True)

    args = parser.parse_args(argv)
    try:
        if args.command == "verify-evidence":
            verify_exact_qualification(
                expected_repo=args.expected_repo,
                expected_branch=args.expected_branch,
                target_sha=args.target_sha,
                checkout_sha=args.checkout_sha,
                execution_sha=args.execution_sha,
                execution_ref=args.execution_ref,
                official_head_start=args.official_head_start,
                official_head_end=args.official_head_end,
                canonical_run=read_json(args.canonical_run),
                canonical_artifacts=read_json(args.canonical_artifacts),
                full_run=read_json(args.full_run),
                full_artifacts=read_json(args.full_artifacts),
                device_matrix=args.device_matrix,
            )
        elif args.command == "verify-head":
            verify_current_head(
                target_sha=args.target_sha,
                checkout_sha=args.checkout_sha,
                official_head=args.official_head,
            )
        elif args.command == "verify-final":
            verify_final_eligibility(
                target_sha=args.target_sha,
                checkout_sha=args.checkout_sha,
                official_head=args.official_head,
                signed_run_id=args.signed_run_id,
                signed_artifact_name=args.signed_artifact_name,
                canonical_run_id=args.canonical_run_id,
                full_run_id=args.full_run_id,
                apk=args.apk,
                expected_apk_sha256=args.expected_apk_sha256,
                expected_version_code=args.expected_version_code,
                expected_version_name=args.expected_version_name,
                expected_signer_sha256=args.expected_signer_sha256,
                mibox4_summary=args.mibox4_summary,
                out=args.out,
            )
        elif args.command == "read-signed-identity":
            signer = read_signed_identity(args.identity, args.expected_apk_sha256)
            args.out.write_text(signer + "\n", encoding="utf-8")
        else:
            write_signed_metadata(
                out=args.out,
                source_sha=args.source_sha,
                canonical_run_id=args.canonical_run_id,
                full_run_id=args.full_run_id,
            )
    except QualificationError as exc:
        print(f"FAIL: {exc}")
        return 1
    print("PASS: exact-SHA release qualification contract satisfied")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
