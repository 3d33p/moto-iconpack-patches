# Moto Icon Pack Patches

A universal [Morphe](https://morphe.software) patch that makes icon packs from the Play Store work with
Motorola's stock launcher (`com.motorola.launcher3`, Hello UI / My UX).

## 🩹 Patch: Moto Launcher support

Apply it to any icon pack APK that ships an `appfilter.xml`. It changes resources only (no code):

| Moto Launcher needs | What the patch does |
|---|---|
| An activity with the `com.motorola.launcher.ACTION_ICON_PACK` action | Adds that intent filter (plus `com.motorola.launcher3.ICON_PACK_CHANGED`) when the pack lacks it |
| `res/xml/icon_config.xml` | Keeps the pack's own one when it has it, otherwise builds it from `appfilter.xml` |
| Adaptive icons only (transparent areas are drawn black) | Wraps every PNG or vector icon in an `<adaptive-icon>`: a solid colour plate behind the original artwork, inset. Calendar icons included |

What this means for packs:

- **Packs with full Moto support** (e.g. Pix Material Expressive): nothing changes except your custom mappings.
- **Packs that list Moto support but ship PNG icons** (e.g. Lena White): they show up in Moto's picker but apply nothing. The patch makes the icons adaptive.
- **Packs without Moto support** (e.g. Foxbit): the patch adds everything.

The original icons and `appfilter.xml` are untouched, so the pack still works with Nova, Lawnchair, Action Launcher etc.

### Options

- **Background plate color**: `#1C1C1E` by default. Use a dark plate for line/translucent packs (Arcticons, Whicons) and the icons' own background colour for opaque square packs.
- **Icon inset**: 5-45 %, default 24 %. Higher means smaller artwork inside the mask.
- **Hide the pack's app icon** (off by default): removes the icon pack's own app from the app drawer. The icons keep
  working in Moto Launcher, but the pack's app (wallpapers, icon requests) can't be opened any more; patch again
  without the option to get it back.
- **Custom icon mappings**: give apps an icon of your choice. In Morphe Manager, type each mapping into the option's box and tap + (no file needed), or put several in one entry separated by `;` or `,`, as `app package = icon name`:

  ```
  com.whatsapp = whatsapp_alt
  com.google.android.apps.photos = gallery
  ```

  - *App package*: from the app's Play Store link (`...?id=com.whatsapp`) or Settings → Apps → the app → App info.
  - *Icon name*: shown by most pack apps when you tap or long-press an icon in their icon list. A wrong name is
    skipped with a warning in the patch log, which lists similar icon names to pick from.

  A mapping themes an app the pack misses or swaps the icon it picked. `package/activity` and `ComponentInfo{...}`
  targets work too.

### How Moto Launcher matches icons

From `IconPack.getDrawableName` in Moto App Launcher 17: it tries the exact component (against lowercased keys,
so CamelCase activities rarely match), then `package/`, which it registers for the **first** item of each package,
then `<item package="...">` entries. It reads `icon_config`, then `theme_resources`, then `icons` from `res/xml`
or `assets`. Custom mappings therefore remove the pack's items for their package and go first in the config.

## 🛠 Building

Built with the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template):

1. Push this project to a new GitHub repository with `main` and `dev` branches.
2. Enable "Allow GitHub Actions to create and approve pull requests" in Settings → Actions → General.
3. Set `source` and `author` in [patches/build.gradle.kts](patches/build.gradle.kts).
4. Commit to `dev` with a `feat:` message. The release workflow builds the `.mpp` and publishes a pre-release.
5. In Morphe Manager, add the source `https://morphe.software/add-source?github=YOUR_USERNAME/moto-iconpack-patches` (enable pre-releases for the dev builds).

Local build: `./gradlew :patches:buildAndroid` (JDK 21). Patch with Morphe Desktop:
`java -jar morphe-desktop-*-all.jar patch -p patches/build/libs/patches-*.mpp --exclusive -e "Moto Launcher support" pack.apk`

## 📜 License

GPLv3. Patch logic is an independent reimplementation of the conversion that
[moto-iconstudio](https://github.com/chaotic771/moto-iconstudio) documents.
