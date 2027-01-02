#!/usr/bin/env python3
"""Losslessly convert oversized bundled PNG assets to WebP for the release build.

Original PNG files remain in the Git repository. This script runs only in the
GitHub Actions checkout before APK packaging and rewrites matching asset paths
in index.html for the generated release APK.
"""
from pathlib import Path
import sys
from PIL import Image, ImageChops

ROOT = Path("muvik-v2/app/src/main/assets")
IMAGE_ROOT = ROOT / "images"
HTML = ROOT / "index.html"
LIMIT = 1_000_000

if not IMAGE_ROOT.is_dir() or not HTML.is_file():
    sys.exit("Muvik image optimization: assets directory or index.html is missing")

source = HTML.read_text(encoding="utf-8")
converted = []
for png in sorted(IMAGE_ROOT.rglob("*.png")):
    if png.stat().st_size <= LIMIT:
        continue
    relative = png.relative_to(ROOT).as_posix()
    if relative not in source:
        sys.exit(f"Refusing to convert unreferenced PNG asset: {relative}")

    webp = png.with_suffix(".webp")
    if webp.exists():
        sys.exit(f"Refusing to overwrite existing WebP asset: {webp}")

    with Image.open(png) as original:
        original.load()
        original_mode = original.mode
        original_size = original.size
        temp = webp.with_name(webp.name + ".tmp")
        original.save(temp, format="WEBP", lossless=True, method=6)

    with Image.open(temp) as optimized:
        optimized.load()
        if optimized.size != original_size:
            temp.unlink(missing_ok=True)
            sys.exit(f"Dimensions changed during lossless conversion: {relative}")
        left = Image.open(png)
        try:
            left.load()
            a = left.convert("RGBA" if "A" in original_mode else "RGB")
            b = optimized.convert("RGBA" if "A" in original_mode else "RGB")
            if ImageChops.difference(a, b).getbbox() is not None:
                temp.unlink(missing_ok=True)
                sys.exit(f"Pixel mismatch during lossless conversion: {relative}")
        finally:
            left.close()

    temp.replace(webp)
    source = source.replace(relative, webp.relative_to(ROOT).as_posix())
    converted.append((relative, png.stat().st_size, webp.stat().st_size))
    png.unlink()

HTML.write_text(source, encoding="utf-8")
for name, before, after in converted:
    print(f"LOSSLESS WebP: {name}: {before} -> {after} bytes")
print(f"Muvik image optimization complete: {len(converted)} PNG file(s) converted losslessly.")
