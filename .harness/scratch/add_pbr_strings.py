#!/usr/bin/env python3
import os

locales = [
    'values', 'values-ar', 'values-bn', 'values-de', 'values-es', 'values-es-rES',
    'values-fa', 'values-fil', 'values-fr', 'values-hi', 'values-in', 'values-it',
    'values-ja', 'values-ko', 'values-ms', 'values-nl', 'values-pl', 'values-pt-rBR',
    'values-ru', 'values-th', 'values-tr', 'values-uk', 'values-ur', 'values-vi',
    'values-zh-rCN', 'values-zh-rTW'
]

for locale in locales:
    path = os.path.join('shared', 'res', locale, 'strings.xml')
    if os.path.exists(path):
        with open(path, 'r', encoding='utf-8') as f:
            content = f.read()
        # Check if metallic already exists
        if 'name="bone_metallic"' not in content:
            # Add after the last facial string (bone_facial_spread)
            import re
            pattern = re.compile(r'(<string name="bone_facial_spread">.*?</string>)\n')
            m = pattern.search(content)
            if m:
                insertion = m.group(1) + '\n    <string name="bone_metallic">Metallic</string>\n    <string name="bone_roughness">Roughness</string>'
                content = content[:m.start(1)] + insertion + content[m.end(1):]
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(content)
                print(f"Added metallic/roughness to {locale}")
            else:
                print(f"Could not find bone_facial_spread in {locale}")
        else:
            print(f"Already has metallic in {locale}")
    else:
        print(f"File not found: {path}")
