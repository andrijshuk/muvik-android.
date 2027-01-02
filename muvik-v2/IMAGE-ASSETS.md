# Muvik image assets — current repository map

This document describes the image files and runtime registry currently present in this branch. It is documentation only: changing or removing an asset must not reset user data or alter another image role.

## Current folder structure

All bundled images are stored offline in `muvik-v2/app/src/main/assets/images/`:

```text
images/
  vegetables.webp
  fruits.webp
  farm-animals.webp
  wild-animals.webp
  colors.webp
  daily-life.webp
  category-covers/
    file_00000000a35492439212ec7375388556.png
  top-banners/
    IMG_20261228_184927.jpg
    file_0000000009f49210bc642c67593ab1c1.png
    file_00000000264491f49bf1e40a3fd13216.png
    file_00000000a4a491f4bb2da92cac837b15.png
    file_00000000b9a49210baf121c51c46c98b.png
    file_00000000bfa891f4a37a2529d3e11479.png
  cards/
    apple.svg
    bear.svg
    bed.svg
    blue.svg
    carrot.svg
    cat.svg
    dog.svg
    drink.svg
    fox.svg
    pear.svg
    potato.svg
    red.svg
```

## Runtime registry

The source of truth is `IMAGE_ASSETS` in `app/src/main/assets/index.html`.

- `categoryCovers`: home-screen category images for IDs `c0`–`c6`. The first six use the six WebP files in the root `images/` folder; `c6` uses the uploaded PNG in `category-covers/`.
- `categoryBanners`: wide images for IDs `c0`–`c6`, stored in `top-banners` (six PNG/JPEG files and one WebP file).
- `columnPhotos`: currently empty.
- `cardPhotos`: currently empty. The 12 SVG illustrations in `cards/` are referenced directly by the starter-card definitions rather than through this map.

The user-selected category cover and banner are stored separately in app data. Do not merge these roles or overwrite a user's selected image during an update.

## Validation and cleanup rules

- Every path in the runtime registry must exist.
- SVG files must parse and have scalable dimensions or a `viewBox`.
- Registered raster images must be at least 320 px on their shortest side.
- The validator also reports unreferenced files as warnings. A warning is only a review candidate; it is not permission to delete the file.
- Large raster images should be reviewed for WebP/JPEG optimization while preserving visual quality and aspect ratio.
- Never delete, rename, or replace a photo until its use has been checked and the user has approved the change.

## Safe replacement procedure

1. Keep the existing stable category IDs and file roles.
2. Replace only the matching image file or registry entry.
3. Run `scripts/validate-muvik-images.py`.
4. Build the signed Release APK and verify its contents and signing certificate.
5. Confirm that existing user data and locally selected images remain untouched.

