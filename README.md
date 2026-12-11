# 🎨 Moto Icon Pack Patches

Use icon packs from the Play Store with **Motorola's stock launcher** (Moto App Launcher, `com.motorola.launcher3`).

Moto Launcher has its own icon pack picker, but it only accepts packs built in a Motorola-specific way, so
almost every pack on the Play Store is either missing from the picker or does nothing when you apply it.
This repository has one [Morphe](https://morphe.software) patch, **Moto Launcher support**, that converts
an icon pack you already have so Moto Launcher can use it. No root is needed, and the launcher is not modified.

<a href="https://morphe.software/add-source?github=3d33p/moto-iconpack-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!IMPORTANT]
> **This is not a piracy tool.** The patch only makes an icon pack you already have readable by Moto Launcher.
> It does not unlock paid features, bypass licence or purchase checks, or change any of the pack's code.
> See the [disclaimer](#%EF%B8%8F-disclaimer).

---

## 📋 Contents

- [What it does](#-what-it-does)
- [Requirements](#-requirements)
- [Quick start](#-quick-start)
- [Options](#%EF%B8%8F-options)
- [Custom icon mappings](#%EF%B8%8F-custom-icon-mappings)
- [Keeping the original pack installed](#-keeping-the-original-pack-installed)
- [Troubleshooting](#-troubleshooting)
- [Limitations](#%EF%B8%8F-limitations)
- [How it works](#-how-it-works)
- [Building from source](#-building-from-source)
- [Disclaimer](#%EF%B8%8F-disclaimer)
- [License and credits](#-license-and-credits)

---

## ✨ What it does

Moto Launcher only lists and applies an icon pack when the pack meets three conditions. The patch adds
whichever ones the pack is missing:

| Moto Launcher needs | What the patch does |
|---|---|
| The pack declares Motorola's icon pack action (`com.motorola.launcher.ACTION_ICON_PACK`) | Adds it, so the pack appears in **Personalize → Icon packs** |
| A Motorola icon list, `res/xml/icon_config.xml` | Keeps the pack's own list if it has one; otherwise builds it from the pack's standard `appfilter.xml` |
| Every icon is an **adaptive icon** | Converts PNG and vector icons into adaptive icons, including dynamic calendar and clock icons |

Packs fall into three groups, and the patch handles each:

| Your pack | Before patching | After patching |
|---|---|---|
| **No Moto support** (most packs, e.g. Foxbit) | Missing from Moto's picker | Appears and applies |
| **Lists Moto support but ships PNG icons** (e.g. Lena White) | Appears, but shows no icons and *Save* does nothing | Icons show and apply |
| **Full Moto support** (e.g. Pix Material Expressive) | Works | Unchanged, plus any [custom mappings](#%EF%B8%8F-custom-icon-mappings) you add |

The pack's original icons and `appfilter.xml` are left untouched, so the patched pack keeps working with
Nova, Lawnchair, Action Launcher and other launchers.

---

## 📱 Requirements

- A Motorola phone using **Moto App Launcher** as its home screen.
- A recent version of [**Morphe Manager**](https://morphe.software) on the phone (tested with 2.11.0).
- An icon pack installed from the Play Store (or its APK). Any pack that ships an `appfilter.xml` works,
  which is almost all of them.

---

## 🚀 Quick start

### 1. Add this patch source to Morphe Manager

Tap the **Add to Morphe** button above, or in Morphe Manager go to **Sources → +** and enter:

```
https://github.com/3d33p/moto-iconpack-patches
```

> [!NOTE]
> Moto Launcher support is a *universal* patch: it isn't tied to one app, so it works with any icon pack.
> If it doesn't appear when you pick a pack, check that Morphe Manager is set to show universal patches.

### 2. Patch your icon pack

1. In Morphe Manager, pick your installed icon pack as the app to patch.
2. Select **Moto Launcher support**.
3. Optionally, open the patch's options to change the [background colour, icon size](#%EF%B8%8F-options) or
   add [custom icon mappings](#%EF%B8%8F-custom-icon-mappings).
4. Start patching.

### 3. Install the patched pack

The patched pack is signed with a different key, so Android won't install it over the Play Store version.
Either:

- **uninstall the Play Store version** first, then install the patched one, or
- also select Morphe's **Clone app** patch to install it next to the original
  (see [Keeping the original pack installed](#-keeping-the-original-pack-installed)).

### 4. Apply it in Moto Launcher

Long-press an empty spot on the home screen → **Personalize** → **Icon packs**, select the pack, and tap **Save**.

> [!TIP]
> If your phone's Personalize screen has no *Icon packs* entry, open it directly with an app such as
> [Activity Launcher](https://play.google.com/store/apps/details?id=de.szalkowski.activitylauncher):
> package `com.motorola.personalize`, activity `IconPacksActivity`.

---

## ⚙️ Options

### Why a background plate and an icon inset?

Moto Launcher only draws **adaptive icons**. That's the Android format where every icon is made of two
square layers, a background and a foreground, which the launcher crops to one shared shape (a circle,
for example). The launcher throws away any icon in another format, and plain PNG images, which most packs
use, are one of those formats. This is why converted icons can't keep shapes of their own: every icon
takes the launcher's shape.

To convert a PNG, the patch puts it on top of a solid background layer. That needs two choices:

#### Background plate color

*Default: `#1C1C1E` (dark glass). Presets: dark glass, black, white, material dark grey, or any colour.*

The colour of the bottom layer. It can't be transparent: Moto Launcher paints transparent areas black, so
without a plate, line and translucent icons would sit on black. The plate lets you choose that colour.

| Pack style | Good plate |
|---|---|
| Line or translucent icons (Foxbit, Arcticons, Whicons) | Dark grey or black |
| Icons with dark artwork | White |
| Solid square icons | The icons' own background colour |

#### Icon inset

*Default: 24 %. Range: 5–45 %.*

An adaptive icon's layers are larger than what you see, and the launcher crops their edges away. Placed at
full size, the artwork would be cut off at the edges. The inset shrinks the artwork so it sits inside the
shape. Higher values give smaller icons: raise it if artwork touches or crosses the edge, lower it if
icons look too small.

> [!NOTE]
> Packs whose icons are adaptive already, such as Pix Material Expressive, are left as they are, and these
> two options do nothing for them.

### Hide the pack's app icon

*Default: off.*

Removes the icon pack's own app from the app drawer and home screen, without leaving a placeholder
"App info" icon behind. The icons keep working in Moto Launcher, but you can no longer open the pack's app
(its icon list, wallpapers, icon requests). Patch again with this option off to get the app back.

This works best together with **Clone app**: keep the Play Store version for browsing, and let the hidden
clone supply the icons.

---

## 🗺️ Custom icon mappings

Give any app an icon of your choice from the pack: theme an app the pack doesn't cover, or swap the icon the
pack picked. In the patch's options, type each mapping into **Custom icon mappings** and tap **+**. No file
is needed. Each mapping is:

```
app package = icon name
```

For example:

```
com.whatsapp = whatsapp_alt
com.google.android.gm = gmail_2
com.mobiin.gp = mobile_legends_bang_bang
```

You can add one mapping per entry, or put several in one entry separated by `;` or `,`.

### Finding the app package

- **From the Play Store:** open the app's page and share it. The link ends in `?id=` followed by the
  package, e.g. `…?id=com.whatsapp`.
- **On the phone:** *Settings → Apps → the app → App info*. Some phones show the package at the bottom.
  An app like [App Manager](https://github.com/MuntashirAkon/AppManager) always shows it.

### Finding the icon name

Most icon pack apps list their icons, often with search. The name the app shows is the icon name
in lowercase, with spaces replaced by underscores:

| Shown in the pack app | Icon name to use |
|---|---|
| Gmail 2 | `gmail_2` |
| Gmail Dym | `gmail_dym` |
| Mobile Legends Bang Bang | `mobile_legends_bang_bang` |

If a name is wrong, the patch skips that mapping, applies the rest, and writes a warning to the patch log
listing similar icon names from the pack.

> [!NOTE]
> Mappings can only use icons that the pack contains. If the pack has no icon for an app, pick a generic one,
> such as a wallet icon for a wallet app.

> [!TIP]
> Keep your list of mappings in a note. When the pack updates, you patch it again and can paste the list
> straight back in.

<details>
<summary>Advanced targets</summary>

Moto Launcher matches icons by package, so a package name is all you need. For compatibility, the patch also
accepts `com.example.app/.MainActivity`, `com.example.app/com.example.app.MainActivity` and
`ComponentInfo{com.example.app/com.example.app.MainActivity}` (as icon request tools copy it).

</details>

---

## 👯 Keeping the original pack installed

Combine **Moto Launcher support** with **Clone app**, a universal patch from the official
[Morphe Patches](https://github.com/MorpheApp/morphe-patches) source. Clone app gives the patched pack a new
package name (by default the original with `.morphe` added), so it installs next to the Play Store version:

- The Play Store version keeps its updates and its full app, for browsing icons, wallpapers and icon requests.
- The clone supplies the icons to Moto Launcher. Turn on **Hide the pack's app icon** so you don't get two
  identical icons in your app drawer.

If the original pack already supports Moto Launcher (like Pix), both copies appear in the icon pack picker
under the same name. Pick the one whose preview shows your mapped icons.

---

## 🔧 Troubleshooting

<details>
<summary><b>The pack doesn't appear in Personalize → Icon packs</b></summary>

- Make sure the **patched** pack is the one installed. Check that its app info shows the expected
  package, especially if you used Clone app.
- Restart Moto Launcher: *Settings → Apps → Moto App Launcher → Force stop*, then press Home.

</details>

<details>
<summary><b>The pack appears, but some apps keep their normal icons</b></summary>

The pack has no icon for those apps. Check in the pack's own app, and use a
[custom mapping](#%EF%B8%8F-custom-icon-mappings) to give them any icon the pack does have.

</details>

<details>
<summary><b>Icons sit on a black background, or look too big or too small</b></summary>

Change the [background plate colour and icon inset](#%EF%B8%8F-options) and patch again.

</details>

<details>
<summary><b>A custom mapping didn't apply</b></summary>

Open the patch log in Morphe Manager. Each mapping that applied shows a line like
`Custom mapping: com.whatsapp -> whatsapp_alt`. Each one that was skipped shows a warning with the reason,
such as a wrong icon name, along with similar names to choose from.

</details>

<details>
<summary><b>The pack's own app shows a licence or "activate" message</b></summary>

Patching changes the app's signature, which some paid packs check. This only affects the pack's own app;
the icons still work in Moto Launcher. Use [Clone app](#-keeping-the-original-pack-installed) to keep the
original app for browsing.

</details>

<details>
<summary><b>The source shows a red "!" in Morphe Manager</b></summary>

The bundle failed to load. Update Morphe Manager, refresh the source, and if it persists,
[open an issue](https://github.com/3d33p/moto-iconpack-patches/issues) with Manager's debug log.

</details>

---

## ⚠️ Limitations

- **No automatic updates:** the patched pack doesn't update from the Play Store. Patch the new version when
  the pack updates.
- **Fixed shape:** icons always take Moto Launcher's shape. That's how adaptive icons work.
- **Still clock icons:** converted clock icons stay still. Only packs that ship real animated clock icons
  (like Pix) tick.
- **No new icons:** the patch reuses the pack's icons and can't create icons the pack doesn't have.
- **Large packs patch slower:** packs with tens of thousands of icons take longer to patch.

---

## 🔬 How it works

<details>
<summary>Technical details, for the curious and for icon pack developers</summary>

Everything below comes from Moto App Launcher 17 (`com.android.launcher3.icons.IconPack` and
`ClockDrawableWrapper`).

**Discovery.** The launcher lists packages that have an activity handling
`com.motorola.launcher.ACTION_ICON_PACK`. The patch adds an intent filter with that action, plus
`com.motorola.launcher3.ICON_PACK_CHANGED`, to the pack's launcher activity.

**Icon list.** The launcher reads `icon_config`, then `theme_resources`, then `icons`, from `res/xml` or
`assets`. `icon_config.xml` uses the same `<item component="…" drawable="…"/>` format as `appfilter.xml`.

**Matching.** For an app, the launcher tries:

1. the exact component, compared against lowercased keys (so activity names with capital letters rarely match),
2. `package/`, which it registers for the **first** item of each package,
3. `<item package="…">` entries.

In practice it matches by package, and the first entry for a package wins. Custom mappings therefore remove
the pack's entries for their package and go first, written in both forms 2 and 3. `<calendar>` entries are
checked before all of these.

**Adaptive icons only.** Anything that isn't an `AdaptiveIconDrawable` is discarded, and the launcher fills
the layer canvas with black before drawing. Converted icons are
`<adaptive-icon>` drawables with a solid-colour background and the original artwork, inset, as the foreground.
Calendar day icons are converted too, and their `prefix` is moved to the converted names.

**Clock icons.** The launcher animates the clock app's icon. It treats the foreground as a layer list, reads
the hand layers' positions from the clock app's own metadata, and removes the second hand's layer. So that the
artwork can't be removed, converted clock icons carry it in the background, next to the plate, under a
foreground of empty layers.

**Hiding the app.** Since Android 10, apps without a launcher icon get a placeholder "App info" icon,
unless their manifest declares no launcher entry at all. The option therefore removes the `LAUNCHER` category
from the manifest instead of disabling the activity.

</details>

---

## 🛠 Building from source

This project uses the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
Releases are built by GitHub Actions with semantic-release:

- Commits to `dev` whose messages start with `feat:` or `fix:` publish a **pre-release**.
- Merging `dev` into `main` with a merge commit (not squash) publishes a **stable release**.

To build locally (JDK 21):

```bash
./gradlew :patches:buildAndroid
```

To test with [Morphe CLI](https://github.com/MorpheApp/morphe-cli):

```bash
java -jar morphe-cli-*-all.jar patch -p patches/build/libs/patches-*.mpp --exclusive -e "Moto Launcher support" pack.apk
```

The patch is in
[`patches/src/main/kotlin/app/motoicons/patches/moto/MotoIconPackPatch.kt`](patches/src/main/kotlin/app/motoicons/patches/moto/MotoIconPackPatch.kt).
Issues and pull requests are welcome, especially reports of packs that don't convert well.

---

## ⚖️ Disclaimer

This project exists to make icon packs that you have obtained legitimately work with Motorola's stock launcher.
It is **not** intended for, and does not help with, piracy:

- **No code changes.** The patch only edits the pack's resources and manifest: the icon list
  (`icon_config.xml`), adaptive versions of the icons, and the intent filter Moto Launcher looks for.
  It never modifies the pack's program code.
- **No licence or purchase bypass.** It does not remove, disable or work around licence checks, Google Play
  purchase verification, in-app purchases or premium features. A pack's own app may show a licence or
  "activate" message after patching, because the app's signature changed; the patch deliberately leaves
  that behaviour alone.
- **Bring your own pack.** The patch only works on an icon pack you already have installed. This repository
  doesn't contain or distribute any icon packs, icons or APKs, and patched APKs shouldn't be shared.

Please buy the icon packs you use and support their creators. If you develop an icon pack and have concerns
about this project, [open an issue](https://github.com/3d33p/moto-iconpack-patches/issues).

This project isn't affiliated with or endorsed by Motorola, Lenovo, Morphe or any icon pack developer.
It is provided as is, without warranty; use it at your own risk.

---

## 📜 License and credits

Licensed under **GPLv3**, see [LICENSE](LICENSE).

- Built on [Morphe](https://morphe.software) and its patches template.
- Moto Launcher's icon pack requirements were first documented by
  [moto-iconstudio](https://github.com/chaotic771/moto-iconstudio); this patch is an independent
  reimplementation as a Morphe patch.
