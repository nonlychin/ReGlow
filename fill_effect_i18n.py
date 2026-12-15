#!/usr/bin/env python3
"""Fill missing effect translation units with English source text across all
language i18n files. Effect names/descriptions fall back to English in the app
when the translation is blank, but the i18n check requires an explicit entry in
every language file. Run this after adding new effects."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent
EFFECTS = ROOT / "shared" / "assets" / "effects"
I18N = EFFECTS / "i18n"
NOT_EFFECTS = {"index", "schema"}


def effect_units():
    units = {}
    for path in sorted(EFFECTS.glob("*.json")):
        if path.stem in NOT_EFFECTS:
            continue
        data = json.loads(path.read_text(encoding="utf-8"))
        if not isinstance(data, dict) or "id" not in data:
            continue
        key = data["id"]
        units[f"fx:{key}:name"] = data.get("name", key)
        if data.get("description"):
            units[f"fx:{key}:description"] = data["description"]
        for i, alias in enumerate(data.get("aliases") or []):
            units[f"fx:{key}:alias{i}"] = alias
        for p in data.get("params", []):
            if p.get("label"):
                units[f"fx:{key}:{p['id']}:label"] = p["label"]
            for i, option in enumerate(p.get("options") or []):
                units[f"fx:{key}:{p['id']}:option{i}"] = option
        for preset in data.get("presets", []):
            units[f"fxpreset:{key}:{preset['name'].lower().replace(' ', '-')}"] = preset["name"]
        for shortcut in data.get("shortcuts", []):
            units[f"fxshortcut:{key}:{shortcut['key']}:name"] = shortcut["name"]
            if shortcut.get("description"):
                units[f"fxshortcut:{key}:{shortcut['key']}:description"] = shortcut["description"]
    return units


def get_value(data, key):
    parts = key.split(":")
    kind = parts[0]
    eff_key = parts[1]
    effects = data.setdefault("effects", {})
    eff = effects.setdefault(eff_key, {})

    if kind == "fxcat":
        return data.setdefault("categories", {}).get(parts[1])
    if kind == "fx":
        field = parts[2]
        if field == "name":
            return eff.get("name")
        if field == "description":
            return eff.get("description")
        if field == "alias" and len(parts) == 4:
            idx = int(parts[3])
            aliases = eff.get("aliases", [])
            return aliases[idx] if idx < len(aliases) else None
        if len(parts) == 4:
            pid = parts[2]
            param = eff.setdefault("params", {}).get(pid, {})
            return param.get("label")
    if kind == "fxpreset":
        preset = parts[2]
        return eff.setdefault("presets", {}).get(preset)
    if kind == "fxshortcut":
        sc = parts[2]
        field = parts[3]
        return eff.setdefault("shortcuts", {}).setdefault(sc, {}).get(field)
    return None


def set_value(data, key, value):
    parts = key.split(":")
    kind = parts[0]
    eff_key = parts[1]
    effects = data.setdefault("effects", {})
    eff = effects.setdefault(eff_key, {})

    if kind == "fxcat":
        data.setdefault("categories", {})[parts[1]] = value
        return
    if kind == "fx":
        field = parts[2]
        if field == "name":
            eff["name"] = value
        elif field == "description":
            eff["description"] = value
        elif field == "alias" and len(parts) == 4:
            idx = int(parts[3])
            aliases = eff.setdefault("aliases", [])
            while len(aliases) <= idx:
                aliases.append("")
            aliases[idx] = value
        elif len(parts) == 4:
            pid = parts[2]
            param = eff.setdefault("params", {}).setdefault(pid, {})
            param["label"] = value
        return
    if kind == "fxpreset":
        eff.setdefault("presets", {})[parts[2]] = value
        return
    if kind == "fxshortcut":
        sc = parts[2]
        field = parts[3]
        eff.setdefault("shortcuts", {}).setdefault(sc, {})[field] = value


def main():
    units = effect_units()
    changed = 0
    total_missing = 0
    for lang_path in sorted(I18N.glob("*.json")):
        data = json.loads(lang_path.read_text(encoding="utf-8"))
        missing = {}
        for key, value in units.items():
            if get_value(data, key) is not None:
                continue
            missing[key] = value
        if not missing:
            continue
        for key, value in missing.items():
            set_value(data, key, value)
        lang_path.write_text(
            json.dumps(data, ensure_ascii=False, indent=1, sort_keys=True) + "\n",
            encoding="utf-8",
        )
        changed += 1
        total_missing += len(missing)
        print(f"{lang_path.name}: +{len(missing)} entries")
    print(f"\n{changed} language file(s) updated, {total_missing} total entries")


if __name__ == "__main__":
    main()
