#!/usr/bin/env python3
"""Fail the Muvik release if a registered bundled image is missing or blurry."""
from pathlib import Path
import re
import sys
from PIL import Image

ROOT = Path("muvik-v2/app/src/main/assets")
HTML = ROOT / "index.html"
MIN_SIDE = 320
ROLE_DIRS = ("category-covers", "category-banners", "columns", "cards")

if not HTML.is_file():
    sys.exit("Muvik image validation: index.html is missing")

source = HTML.read_text(encoding="utf-8")
# The registry is deliberately a compact object literal. Extract only its four maps.
match = re.search(r"const IMAGE_ASSETS\s*=\s*Object\.freeze\(\s*\{(.*?)\}\s*\);", source, re.S)
if not match:
    sys.exit("Muvik image validation: IMAGE_ASSETS registry was not found")
registry = match.group(1)
paths = re.findall(r"['\"](images/[^'\"]+)['\"]", registry)
errors = []
for rel in paths:
    path = ROOT / rel
    if not path.is_file():
        errors.append(f"Missing registered asset: {rel}")
        continue
    if path.suffix.lower() in {".webp", ".jpg", ".jpeg", ".png"}:
        try:
            with Image.open(path) as im:
                w, h = im.size
            if min(w, h) < MIN_SIDE:
                errors.append(f"Image too small ({w}x{h}; minimum {MIN_SIDE}px): {rel}")
        except Exception as exc:
            errors.append(f"Unreadable image {rel}: {exc}")

# Also reject small raster files placed in managed image folders, even before registration.
for role in ROLE_DIRS:
    folder = ROOT / "images" / role
    if not folder.exists():
        continue
    for path in folder.iterdir():
        if path.is_file() and path.suffix.lower() in {".webp", ".jpg", ".jpeg", ".png"}:
            try:
                with Image.open(path) as im:
                    w, h = im.size
                if min(w, h) < MIN_SIDE:
                    errors.append(f"Low-resolution bundled photo ({w}x{h}): {path.relative_to(ROOT)}")
            except Exception as exc:
                errors.append(f"Unreadable bundled photo {path.relative_to(ROOT)}: {exc}")

if errors:
    print("\n".join("ERROR: " + e for e in errors))
    sys.exit(1)
print(f"Muvik image validation passed: {len(paths)} registered image path(s); minimum raster side {MIN_SIDE}px.")
