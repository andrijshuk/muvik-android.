# Muvik image assets — source of truth

This document defines the permanent image system. Every image role is independent; replacing one file must never change another role or reset user data.

## Folder structure

All bundled defaults are stored offline in `muvik-v2/app/src/main/assets/images/`:

```text
images/
  category-covers/       # six home-screen category tiles
    vegetables.webp
    fruits.webp
    animals.webp
    wild-animals.webp
    colors.webp
    everyday-life.webp
  category-banners/      # wide photo shown inside each opened category
    c0.webp
    c1.webp
    c2.webp
    c3.webp
    c4.webp
    c5.webp
  columns/               # optional bundled photos for category/column tiles
    <stable-category-id>.webp
  cards/                 # optional bundled photos for individual AAC cards
    <stable-item-id>.webp
```

## Stable IDs and registry

The runtime registry is `IMAGE_ASSETS` in `app/src/main/assets/index.html`. It has four separate maps:

- `categoryCovers`: home-screen category photo.
- `categoryBanners`: wide photo at the top after opening a category.
- `columnPhotos`: bundled fallback for a category/column tile.
- `cardPhotos`: bundled fallback for an individual card.

Use stable IDs, never translated labels: `c0`–`c5` for the six starter categories and the existing item IDs for cards. Changing the Ukrainian, Polish, or English label must not break the image mapping.

## Quality rules (enforced during every APK build)

- Bundled raster photos must be at least 320 × 320 pixels. Use 640 px or higher for wide banners and detailed photos where possible.
- Keep original aspect ratio. Do not upscale a small thumbnail and call it a high-quality source.
- Use WebP or JPEG for photos; SVG is acceptable for simple vector illustrations, not as a substitute for the requested photographs.
- No words or labels baked into photographs. Captions are rendered separately by the app.
- Every registry path must exist in the Android assets directory.
- `scripts/validate-muvik-images.py` runs in the release workflow and rejects missing registry assets or raster images below the minimum dimensions. A failed validation must stop the APK build.

## How to replace or add photos

1. Put the file in the correct role folder using the stable filename above.
2. Change only the matching entry in the corresponding `IMAGE_ASSETS` map.
3. For a new category banner, add `cN: 'images/category-banners/cN.webp'` to `categoryBanners`; do not reuse the cover path.
4. For a category/column fallback, add the category ID to `columnPhotos`.
5. For an individual card, add its stable item ID to `cardPhotos`.
6. Run the image validator and build the signed APK.
7. Inspect the APK contents and confirm the exact image dimensions before sharing it.

## User-selected images and updates

User-selected photos are stored in the app's local media database and take priority over bundled defaults. New APK defaults must never overwrite user-selected images. Do not clear localStorage or IndexedDB, do not reset categories/cards, and do not change the permanent signing key or certificate.

## Current state

The six intended category photographs exist in the Muvik Library as separate 320 × 320 WebP files, but are not yet committed to the repository. The current category cover map still references the legacy SVG illustrations. Do not switch those paths until the six WebP files have actually been added. Category banner, column, and card bundled maps are currently empty; the app already supports user-selected top images and card photos independently.
