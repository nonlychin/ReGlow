#!/usr/bin/env python3
import re
import sys
from pathlib import Path

LEVEL = sys.argv[1] if len(sys.argv) > 1 else "patch"
if LEVEL not in ("patch", "minor", "major"):
    print("usage: bump_version.py [patch|minor|major]", file=sys.stderr)
    sys.exit(2)

path = Path(__file__).resolve().parent.parent / "version.properties"
text = path.read_text(encoding="utf-8")
match = re.search(r"^versionName=(\d+)\.(\d+)\.(\d+)$", text, re.M)
if not match:
    print("version.properties has no versionName", file=sys.stderr)
    sys.exit(1)
major, minor, patch = map(int, match.groups())
if LEVEL == "major":
    major, minor, patch = major + 1, 0, 0
elif LEVEL == "minor":
    minor, patch = minor + 1, 0
else:
    patch += 1
code = int(re.search(r"^versionCode=(\d+)$", text, re.M).group(1)) + 1
text = re.sub(r"^versionName=.*$", f"versionName={major}.{minor}.{patch}", text, flags=re.M)
text = re.sub(r"^versionCode=.*$", f"versionCode={code}", text, flags=re.M)
path.write_text(text, encoding="utf-8")
print(f"{major}.{minor}.{patch} ({code})")
