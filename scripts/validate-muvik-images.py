#!/usr/bin/env python3
"""Validate only image assets actually referenced by the Muvik app registry."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET
from PIL import Image

ROOT = Path("muvik-v2/app/src/main/assets")
HTML = ROOT / "index.html"
MIN_SIDE = 320

if not HTML.is_file():
    sys.exit("Muvik image validation: index.html is missing")

source = HTML.read_text(encoding="utf-8")
match = re.search(r"const IMAGE_ASSETS\\s*=\\s*Object\\.freeze\\(\\s*\\{(.*?)\\}\\s*\\);", source, re.S)
if not match:
    sys.exit("Muvik image validation: IMAGE_ASSETS registry was not found")

paths = re.findall(r"['\"]((?:images/)[^'\"]+)['\"]", match.group(1))
errors = []
for rel in paths:
    path = ROOT / rel
    if not path.is_file():
        errors.append(f"Missing registered asset: {rel}")
        continue
    suffix = path.suffix.lower()
    if suffix == ".svg":
        try:
            root = ET.parse(path).getroot()
            if not root.tag.endswith("svg"):
                errors.append(f"Invalid SVG root element: {rel}")
            if not root.get("viewBox") and not (root.get("width") and root.get("height")):
                errors.append(f"SVG has no scalable dimensions or viewBox: {rel}")
        except Exception as exc:
            errors.append(f"Unreadable SVG {rel}: {exc}")
    elif suffix in {".webp", ".jpg", ".jpeg", ".png"}:
        try:
            with Image.open(path) as im:
                w, h = im.size
            if min(w, h) < MIN_SIDE:
                errors.append(f"Registered raster image too small ({w}x{h}; minimum {MIN_SIDE}px): {rel}")
        except Exception as exc:
            errors.append(f"Unreadable image {rel}: {exc}")

if errors:
    print("\\n".join("ERROR: " + e for e in errors))
    sys.exit(1)
print(f"Muvik image validation passed: {len(paths)} registered asset(s); SVG artwork is scalable and registered raster images are at least {MIN_SIDE}px.")
