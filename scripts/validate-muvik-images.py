#!/usr/bin/env python3
"""Validate every bundled Muvik image, registered path, and unreferenced candidate."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET
from PIL import Image

ROOT = Path("muvik-v2/app/src/main/assets")
IMAGE_ROOT = ROOT / "images"
HTML = ROOT / "index.html"
MIN_SIDE = 320
MIN_BANNER_SIDE = 280
LARGE_IMAGE_BYTES = 1_000_000
RASTER_SUFFIXES = {".webp", ".jpg", ".jpeg", ".png"}

if not HTML.is_file():
    sys.exit("Muvik image validation: index.html is missing")

source = HTML.read_text(encoding="utf-8")
start = source.find("const IMAGE_ASSETS")
end = source.find(");", start)
if start < 0 or end < 0:
    sys.exit("Muvik image validation: IMAGE_ASSETS registry was not found")

registry_source = source[start:end]
registered = set(re.findall(r"""['"](images/[^'"]+)['"]""", registry_source))
if not registered:
    sys.exit("Muvik image validation: no registered image paths were found")

# Direct starter-card paths are not in IMAGE_ASSETS, so validate all files too.
referenced = set(re.findall(r"""['"](images/[^'"]+)['"]""", source))
errors = []
warnings = []

for rel in sorted(registered):
    if not (ROOT / rel).is_file():
        errors.append(f"Missing registered asset: {rel}")

image_files = sorted(
    path for path in IMAGE_ROOT.rglob("*")
    if path.is_file() and path.suffix.lower() in RASTER_SUFFIXES | {".svg"}
)

for path in image_files:
    rel = path.relative_to(ROOT).as_posix()
    suffix = path.suffix.lower()

    if suffix == ".svg":
        try:
            svg_root = ET.parse(path).getroot()
            if not svg_root.tag.endswith("svg"):
                errors.append(f"Invalid SVG root element: {rel}")
            if not svg_root.get("viewBox") and not (svg_root.get("width") and svg_root.get("height")):
                errors.append(f"SVG has no scalable dimensions or viewBox: {rel}")
        except Exception as exc:
            errors.append(f"Unreadable SVG {rel}: {exc}")
        continue

    try:
        with Image.open(path) as im:
            width, height = im.size
            im.verify()
        minimum_side = MIN_BANNER_SIDE if rel.startswith("images/top-banners/") else MIN_SIDE
        if min(width, height) < minimum_side:
            errors.append(
                f"Image too small ({width}x{height}; minimum {minimum_side}px): {rel}"
            )
        if path.stat().st_size > LARGE_IMAGE_BYTES:
            warnings.append(
                f"Large raster ({path.stat().st_size / 1_000_000:.2f} MB): {rel}"
            )
    except Exception as exc:
        errors.append(f"Unreadable image {rel}: {exc}")

if IMAGE_ROOT.is_dir():
    for path in image_files:
        rel = path.relative_to(ROOT).as_posix()
        if rel not in referenced:
            warnings.append(f"Unreferenced image candidate (review; do not auto-delete): {rel}")

if errors:
    print("\n".join("ERROR: " + item for item in errors))
    sys.exit(1)

print(
    f"Muvik image validation passed: {len(registered)} registered asset(s), "
    f"{len(image_files)} bundled image file(s) checked."
)
for warning in warnings:
    print("WARNING: " + warning)
