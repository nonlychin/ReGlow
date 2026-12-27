#!/usr/bin/env python3
import os
import glob

section_strings = [
    ("bone_group_hair", "Hair"),
    ("bone_group_eye", "Eyes"),
    ("bone_group_finger", "Fingers"),
    ("bone_group_facial", "Facial"),
    ("bone_group_material", "Material"),
]

base = "/storage/emulated/0/Android/data/com.androidharness.app.clone1/files/workspace/reglow/shared/res/"
locale_files = sorted(glob.glob(base + "values*/strings.xml"))
print(f"Found {len(locale_files)} locale files")

for file_path in locale_files:
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    if "bone_group_hair" in content:
        print(f"skip {file_path}")
        continue
    idx = content.find("</resources>")
    if idx < 0:
        print(f"no resources tag in {file_path}")
        continue
    block = "".join(f'    <string name="{k}">{v}</string>\n' for k, v in section_strings)
    content = content[:idx] + block + content[idx:]
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"added 5 section strings to {file_path}")

print("done")
