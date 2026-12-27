# Muvik image assets — source of truth

This file documents the image layout used by the app. Keep image roles separate so a future photo replacement changes only one asset and never resets user data.

## Asset registry

The runtime registry is `IMAGE_ASSETS` in `app/src/main/assets/index.html`. It has four independent maps:

- `categoryCovers` — photo shown on the home screen for each category tile.
- `categoryBanners` — wide photo shown at the top after opening a category.
- `columnPhotos` — optional bundled fallback image for a category/column tile, keyed by category id.
- `cardPhotos` — optional bundled fallback image for an individual card, keyed by item id.

Use stable IDs (`c0`–`c5` for the six starter categories and the existing item IDs for cards), not translated names. The UI text can change independently of image filenames.

## Folder and filename convention

All bundled defaults live under `app/src/main/assets/images/`:

```text
images/
  category-covers/
    vegetables.webp
    fruits.webp
    animals.webp
    wild-animals.webp
    colors.webp
    everyday-life.webp
  category-banners/
    c0.webp
    c1.webp
    c2.webp
    c3.webp
    c4.webp
    c5.webp
  columns/
    c0.webp
    c1.webp
    ...
  cards/
    <stable-item-id>.webp
```

The current category cover registry still points to the existing SVG assets until the six verified WebP photos have been committed to the repository. Do not change those paths before the corresponding files exist in the Android assets folder. When replacing a cover, keep the same logical category ID and update only its registry path.

## Which field controls which image

| Image shown | Data field / registry | How it is changed |
|---|---|---|
| Home category tile | `data.cats[].photo`, fallback `categoryCovers` | Category photo action |
| Top photo inside a category | `data.cats[].bannerPhoto`, fallback `categoryBanners` | Add/change top image |
| Optional bundled category/column fallback | `columnPhotos[categoryId]` | Registry only |
| Individual card photo | `data.cats[].items[].photo`, fallback `cardPhotos[itemId]` | Add/change card photo |

User-selected images are stored as app data/media references and take priority over bundled fallback images. Never replace a user's selected photo just because a new APK contains a new default.

## Safe replacement rules

1. Start from the latest `feature/edit-biometric-unlock` branch head.
2. Add the new image file to its role-specific folder and update only the corresponding registry entry.
3. Keep each role independent. A category cover must not change its top banner or its item photos.
4. Keep images self-contained and offline; no remote URLs, external fonts, or network dependencies.
5. Use clean photographs without embedded words; the app renders labels separately.
6. Do not clear localStorage or IndexedDB, and do not reset user-added photos.
7. For a bundled category-cover path change, update an existing category's `photo` only when its saved value exactly matches the previous bundled path. Preserve any other value as a user customization.
8. Validate JavaScript, check every registry path exists, build the signed APK, and verify the permanent signing certificate before sharing the APK.

## Current bundled category covers

- `c0` — `images/category-covers/vegetables.svg`
- `c1` — `images/category-covers/fruits.svg`
- `c2` — `images/category-covers/animals.svg`
- `c3` — `images/category-covers/wild-animals.svg`
- `c4` — `images/category-covers/colors.svg`
- `c5` — `images/category-covers/everyday-life.svg`

The six separate WebP photos already stored in the Muvik Library are the intended replacement set. They must be added to the repository before the registry is switched to WebP; this avoids a build that references missing assets.

## Important implementation detail

The app already supports custom top/banner images and individual item photos. The new registry adds clean, independent bundled fallbacks for category covers, optional column photos, and item/card photos. The one-time migration `categoryCoversRestoreOriginalV1` must not be reset or reused to overwrite customized photos.
