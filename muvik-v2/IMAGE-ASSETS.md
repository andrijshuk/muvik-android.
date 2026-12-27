# Muvik image assets — maintenance guide

This guide is the source of truth for future image additions and replacements. Keep the three image roles separate.

## 1. Home/category cover images (bundled defaults)

Folder:
`app/src/main/assets/images/category-covers/`

Current files:
- `vegetables.svg` — category id `c0`
- `fruits.svg` — category id `c1`
- `animals.svg` — category id `c2`
- `wild-animals.svg` — category id `c3`
- `colors.svg` — category id `c4`
- `everyday-life.svg` — category id `c5`

The mapping is in `app/src/main/assets/index.html`, in the `bundled` object near startup initialization. To replace one default cover, keep its filename and replace only that SVG. To add a new category, add a uniquely named asset and a category-id mapping. Keep SVGs self-contained (no external fonts, scripts, or network images); use viewBox and preserve a clean image without embedded words because the app renders labels below.

The one-time migration flag `categoryCoversRestoreOriginalV1` has already been applied to existing installations. Do not reset it or add another blanket reset: that could overwrite user-customized category covers. Existing custom cover changes are saved in app data.

## 2. Top/hero image inside a category

This is not the home/category cover. It is the separate `bannerPhoto` property on a category object (`data.cats[].bannerPhoto`). The edit-menu actions are `addTopImage`, `editTopImage`, and `deleteTopImage`; rendering uses the section banner. User-selected images are stored through the app's media storage helper and referenced by their media ID/data reference. Do not replace the category `photo` field when changing a top image.

## 3. Individual picture/card images

Each item is stored under its category in `data.cats[].items[]`, using the item's `photo` field (plus `media` and `poster` when relevant). Add/replace actions are `addItem` and `editItem`. Media files are handled by `putMedia` / `getPhoto` and the app's IndexedDB media store; the app data stores references. Preserve this distinction and do not write user-added media into the category-cover folder.

## 4. Safe replacement / build checklist

1. Start from the current branch `feature/edit-biometric-unlock` and inspect the latest commit.
2. Change only the requested image asset(s), unless the user explicitly requests a code change.
3. For home covers, keep the exact mapped filenames or update the mapping deliberately. For top images and item images, preserve their separate data fields and storage references.
4. Never run a blanket migration that overwrites existing user images. Never delete or reset localStorage/IndexedDB content.
5. Check all six bundled SVG files exist and are non-empty; run the existing JavaScript syntax check and release workflow.
6. Verify the signed APK certificate fingerprint matches the established permanent signing certificate. Never create or substitute a signing key.
7. Report the exact changed files, commit/build number, and APK only after the workflow and artifact are verified.

## Important
The app currently supports user-selected top images and item images at runtime. Bundled category-cover SVGs are the six default home covers. Do not confuse those three roles.
