#!/usr/bin/env python3
import os
import re

root = "/storage/emulated/0/Android/data/com.androidharness.app.clone1/files/workspace/reglow"
main = os.path.join(root, "shared/res/values/strings.xml")

with open(main, encoding="utf-8") as f:
    defined = set(re.findall(r'<string name="([^"]+)"', f.read()))

refs = {}
pattern = re.compile(r'R\.string\.([a-z0-9_]+)')
for base in ("shared/kotlin", "android/src"):
    for dirpath, _, files in os.walk(os.path.join(root, base)):
        for name in files:
            if not name.endswith(".kt"):
                continue
            path = os.path.join(dirpath, name)
            with open(path, encoding="utf-8") as f:
                for m in pattern.finditer(f.read()):
                    refs.setdefault(m.group(1), set()).add(os.path.relpath(path, root))

missing = sorted(k for k in refs if k not in defined)
print(f"defined in values/strings.xml: {len(defined)}")
print(f"referenced R.string keys: {len(refs)}")
if missing:
    print(f"MISSING ({len(missing)}):")
    for k in missing:
        print(f"  {k} <- {sorted(refs[k])[:2]}")
else:
    print("no missing strings")
