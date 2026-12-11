# Moto Icon Pack Patches

A universal [Morphe](https://morphe.software) patch that makes icon packs from the Play Store work with
Motorola's stock launcher (`com.motorola.launcher3`, Hello UI / My UX).

## 🩹 Patch: Moto Launcher support

Apply it to any icon pack APK that ships an `appfilter.xml`. It changes resources only (no code):

| Moto Launcher needs | What the patch does |
|---|---|
| An activity with the `com.motorola.launcher.ACTION_ICON_PACK` action | Adds an intent filter with that action (and `com.motorola.launcher3.ICON_PACK_CHANGED`) to the pack's launcher activity |
| `res/xml/icon_config.xml` | Generates it from `appfilter.xml` (assets or res/xml, whichever maps more apps), including calendar entries |
| Adaptive icons only (transparent areas are drawn black) | Wraps every icon that is not adaptive in an `<adaptive-icon>`: a solid colour plate behind the original artwork, inset |

The original icons and `appfilter.xml` are untouched, so the pack still works with Nova, Lawnchair, Action Launcher etc.

### Options

- **Background plate color**: `#1C1C1E` by default. Use a dark plate for line/translucent packs (Arcticons, Whicons) and the icons' own background colour for opaque square packs.
- **Icon inset**: 5-45 %, default 24 %. Higher means smaller artwork inside the mask.
- **Custom icon mappings**: choose any icon of the pack for any app, or swap the icon it picks.
  Entries are `package=icon_name`, separated by `;` or new lines, e.g. `com.whatsapp=whatsapp_alt; org.example.notes=notes`.
  Moto Launcher matches icons by package name, so no activity name is needed (`package/activity` and
  `ComponentInfo{...}` targets are accepted too). Icon names are shown in most pack dashboards (long-press an icon).
  Bad entries are skipped with a warning in the patch log, which lists similar icon names when a name is wrong.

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
5. In Morphe Manager, add the source `https://morphe.software/add-source?github=3d33p/moto-iconpack-patches` (enable pre-releases for the dev builds).

Local build: `./gradlew :patches:buildAndroid` (JDK 21). Patch with Morphe Desktop:
`java -jar morphe-desktop-*-all.jar patch -p patches/build/libs/patches-*.mpp --exclusive -e "Moto Launcher support" pack.apk`

## 📜 License

GPLv3. Patch logic is an independent reimplementation of the conversion that
[moto-iconstudio](https://github.com/chaotic771/moto-iconstudio) documents.
