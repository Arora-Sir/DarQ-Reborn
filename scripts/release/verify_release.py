"""Check what a release APK declares before it is published.

1. The package id is DarQ Reborn's.
2. Every requested permission is in allowed_permissions.txt, so a library cannot add one unnoticed.
3. There is exactly one launcher activity and the build is not debuggable.

The release workflow checks the signature, the lineage and the version itself.

Usage: python scripts/release/verify_release.py path/to/DarQ-Reborn.apk
"""
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

PACKAGE = "com.mohitarora.darqreborn"
ALLOWLIST = Path(__file__).resolve().parent / "allowed_permissions.txt"


def find_aapt2() -> str:
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if sdk:
        versions = sorted(
            Path(sdk, "build-tools").glob("*"),
            key=lambda path: [int(part) for part in re.findall(r"\d+", path.name)],
            reverse=True,
        )
        for version in versions:
            for name in ("aapt2", "aapt2.exe"):
                if (version / name).is_file():
                    return str(version / name)
    found = shutil.which("aapt2")
    if found:
        return found
    raise SystemExit("aapt2 not found. Set ANDROID_HOME or add build-tools to PATH.")


def problems_in(badging: str) -> list[str]:
    lines = [line.strip() for line in ALLOWLIST.read_text(encoding="utf-8").splitlines()]
    allowed = {PACKAGE + line if line.startswith(".") else line for line in lines if line and not line.startswith("#")}
    problems = []
    package = re.search(r"^package: name='([^']+)'", badging, re.MULTILINE)
    if not package or package.group(1) != PACKAGE:
        problems.append(f"Unexpected package id {package.group(1) if package else None}, expected {PACKAGE}")
    requested = set(re.findall(r"^uses-permission(?:-sdk-23)?: name='([^']+)'", badging, re.MULTILINE))
    problems += [f"Permission not on the allow-list: {name}" for name in sorted(requested - allowed)]
    launchers = re.findall(r"^launchable-activity: name='([^']+)'", badging, re.MULTILINE)
    if len(launchers) != 1:
        problems.append(f"Expected exactly one launcher activity, found {launchers}")
    if "application-debuggable" in badging:
        problems.append("APK is debuggable")
    return problems


def main() -> int:
    if len(sys.argv) != 2 or not Path(sys.argv[1]).is_file():
        print(__doc__)
        return 2
    result = subprocess.run([find_aapt2(), "dump", "badging", sys.argv[1]], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if result.returncode != 0:
        print(f"FAIL: aapt2 dump badging failed: {result.stderr.strip()[:400]}")
        return 1
    problems = problems_in(result.stdout)
    for problem in problems:
        print(f"FAIL: {problem}")
    print(f"verify_release: {len(problems)} problem(s)")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
