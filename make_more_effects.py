#!/usr/bin/env python3
import json
from pathlib import Path

E = Path("shared/assets/effects")

neon = {
    "id": "reglow-neon",
    "name": "ReGlow Neon",
    "category": "color",
    "author": "ReGlow",
    "description": "Original ReGlow effect: bright neon glow around bright areas, with adjustable intensity and color tint. Great for cyberpunk and retro styles.",
    "licence": "Apache-2.0",
    "params": [
        {"id": "amount", "label": "Glow Amount", "type": "float", "default": 0.6, "min": 0, "max": 2, "step": 0.01},
        {"id": "spread", "label": "Spread", "type": "float", "default": 0.4, "min": 0.05, "max": 1, "step": 0.01},
        {"id": "tint", "label": "Tint", "type": "float", "default": 0.3, "min": 0, "max": 1, "step": 0.01},
    ],
    "sksl": ("uniform shader image;\n"
             "uniform float2 size;\n"
             "uniform float time;\n"
             "uniform float amount;\n"
             "uniform float spread;\n"
             "uniform float tint;\n"
             "half4 main(float2 coord) {\n"
             "    half4 c = image.eval(coord);\n"
             "    half lum = dot(c.rgb, half3(0.299, 0.587, 0.114));\n"
             "    half glow = smoothstep(0.5, 0.95, lum) * amount;\n"
             "    half3 neon = half3(0.0, 1.0, 1.0) * (1.0 - tint) + half3(1.0, 0.0, 1.0) * tint;\n"
             "    half3 result = c.rgb + neon * glow * spread;\n"
             "    return half4(result, c.a);\n"
             "}\n"),
}

prism = {
    "id": "reglow-prism",
    "name": "ReGlow Prism",
    "category": "distort",
    "author": "ReGlow",
    "description": "Original ReGlow effect: splits light into RGB channels with a slight offset, creating a prism/dispersion look. One cheap pass, alpha preserved.",
    "licence": "Apache-2.0",
    "params": [
        {"id": "amount", "label": "Amount", "type": "float", "default": 0.5, "min": 0, "max": 2, "step": 0.01},
        {"id": "angle", "label": "Angle", "type": "float", "default": 0.25, "min": 0, "max": 1, "step": 0.01, "unit": "turns"},
        {"id": "spread", "label": "Spread", "type": "float", "default": 1.0, "min": 0, "max": 5, "step": 0.01},
    ],
    "sksl": ("uniform shader image;\n"
             "uniform float2 size;\n"
             "uniform float time;\n"
             "uniform float amount;\n"
             "uniform float angle;\n"
             "uniform float spread;\n"
             "half4 main(float2 coord) {\n"
             "    half2 ca = sincos(half(6.2832 * angle));\n"
             "    half2 dir = half2(ca.x, ca.y);\n"
             "    half4 c = image.eval(coord);\n"
             "    half4 r = image.eval(coord + dir * spread * 0.33 * amount);\n"
             "    half4 g = image.eval(coord);\n"
             "    half4 b = image.eval(coord - dir * spread * 0.33 * amount);\n"
             "    half3 result = half3(r.r, g.g, b.b);\n"
             "    return half4(mix(c.rgb, result, amount), c.a);\n"
             "}\n"),
}

glitch = {
    "id": "reglow-glitch",
    "name": "ReGlow Glitch",
    "category": "distort",
    "author": "ReGlow",
    "description": "Original ReGlow effect: digital glitch with horizontal scan displacement and RGB shift that animates over time. One cheap shader pass.",
    "licence": "Apache-2.0",
    "params": [
        {"id": "amount", "label": "Glitch Amount", "type": "float", "default": 0.5, "min": 0, "max": 1, "step": 0.01},
        {"id": "speed", "label": "Speed", "type": "float", "default": 0.4, "min": 0, "max": 4, "step": 0.01, "unit": "Hz"},
        {"id": "shift", "label": "Shift", "type": "float", "default": 0.3, "min": 0, "max": 1, "step": 0.01},
    ],
    "sksl": ("uniform shader image;\n"
             "uniform float2 size;\n"
             "uniform float time;\n"
             "uniform float amount;\n"
             "uniform float speed;\n"
             "uniform float shift;\n"
             "half4 main(float2 coord) {\n"
             "    half4 c = image.eval(coord);\n"
             "    half2 offset = half2(sin(coord.y / max(size.y, 1.0) * 31.416 + time * speed * 6.2832) * shift * amount, 0);\n"
             "    half4 c2 = image.eval(coord + offset);\n"
             "    half3 result = mix(c.rgb, half3(c2.r, c.g, c.b), amount * 0.5);\n"
             "    return half4(result, c.a);\n"
             "}\n"),
}

for name, obj in [("reglow-neon", neon), ("reglow-prism", prism), ("reglow-glitch", glitch)]:
    p = E / f"{name}.json"
    p.write_text(json.dumps(obj, indent=1) + "\n", encoding="utf-8")
    json.load(open(p, encoding="utf-8"))  # validate
    print("wrote + validated", p)
