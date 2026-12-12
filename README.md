# 🎨 Moto Icon Pack Patches

Use icon packs from the Play Store with **Motorola's stock launcher** (Moto App Launcher, `com.motorola.launcher3`).

Moto Launcher has its own icon pack picker, but it only accepts packs built in a Motorola-specific way, so
almost every pack on the Play Store is either missing from the picker or does nothing when you apply it.
This repository has one [Morphe](https://morphe.software) patch, **Moto Launcher support**, that converts
an icon pack you already have so Moto Launcher can use it. No root is needed, and the launcher is not modified.

<a href="https://morphe.software/add-source?github=3d33p/moto-iconpack-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!NOTE]
> The patch only changes how an icon pack you already have presents its icons to Moto Launcher. Everything
> else about the pack stays as it is; see the [disclaimer](#%EF%B8%8F-disclaimer).


## 📸 Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/lena-white-applied.webp" alt="Lena White applied in Moto Launcher" width="250"></td>
    <td align="center"><img src="docs/screenshots/pix-applied.webp" alt="Pix Material Expressive applied in Moto Launcher" width="250"></td>
    <td align="center"><img src="docs/screenshots/moto-icon-pack-picker.webp" alt="Moto Launcher's icon pack picker" width="250"></td>
  </tr>
  <tr>
    <td align="center"><b>Lena White</b><br><sub>PNG icons, converted by the patch</sub></td>
    <td align="center"><b>Pix Material Expressive</b><br><sub>Adaptive icons, plus custom mappings</sub></td>
    <td align="center"><b>Moto Launcher's icon pack picker</b><br><sub>Patched packs with icon previews</sub></td>
  </tr>
</table>

---

## 📋 Contents

- [Screenshots](#-screenshots)
- [What it does](#-what-it-does)
- [Requirements](#-requirements)
- [Tested with](#-tested-with)
- [Step-by-step guide](#-step-by-step-guide)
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
- A recent version of [**Morphe Manager**](https://morphe.software) on the phone (tested with 2.11.0),
  with **Expert mode** turned on.
- An icon pack installed from the Play Store (or its APK). Any pack that ships an `appfilter.xml` works,
  which is almost all of them.

---

## ✅ Tested with

| Icon pack | Version | Kind of pack | Result |
|---|---|---|---|
| [Pix Material Expressive](https://play.google.com/store/apps/details?id=com.pashapuma.pix.material.you.iconpack) | 12.2.0 | Full Moto support, adaptive icons | ✅ Unchanged, custom mappings work |
| [Lena White](https://play.google.com/store/apps/details?id=one4studio.iconpack.lenawhite) | 2.4.0 | Lists Moto support, PNG icons | ✅ Icons show and apply |
| [Foxbit](https://play.google.com/store/apps/details?id=com.edzondm.foxbit) | 1.2.2 | No Moto support, PNG icons | ✅ Appears and applies |

On a **motorola edge 70 max** (Android 17) with **Moto App Launcher 17** and **Morphe Manager 2.11.0**.

Tried another pack or phone? Let others know by
[opening an issue](https://github.com/3d33p/moto-iconpack-patches/issues) with the pack, its version, your
phone and the result.

---

## 🚀 Step-by-step guide

### Step 1: Turn on Expert mode in Morphe Manager

Moto Launcher support is a *universal* patch: it isn't tied to one app, so it works with any icon pack.
Patching an app that isn't in Morphe's app list, and changing patch options, both need **Expert mode**.

1. Open **Morphe Manager** and go to **Settings → Advanced**.
2. Turn on **Expert mode** and confirm.

### Step 2: Add this patch source

Tap the **Add to Morphe** button at the top of this page on your phone. Or, in Morphe Manager, open the
**Sources** tab, tap **+**, and enter:

```
https://github.com/3d33p/moto-iconpack-patches
```

**Moto Icon Pack Patches** now appears in your sources.

> [!TIP]
> To keep the original pack installed next to the patched one (recommended, see
> [Keeping the original pack installed](#-keeping-the-original-pack-installed)), also make sure the official
> **Morphe Patches** source is added. It provides the **Clone app** patch.

### Step 3: Choose your icon pack

1. On Morphe Manager's home screen, tap **Other apps** (*Select other apps*).
2. Choose **Use installed app** and pick your icon pack from the list.
   If you have the pack as a file instead, choose the file option to open an APK, APKM, APKS or XAPK.

### Step 4: Select the patch and set its options

1. In the list of patches, find **Moto Launcher support** under **Universal patches** and tick it.
   Leave other universal patches unticked unless you need them: they aren't made to be combined.
2. *Recommended:* also tick **Clone app** (from Morphe Patches), so the patched pack installs next to the
   original instead of replacing it.
3. Tap **Moto Launcher support** to open its options:
   - **Background plate color** and **Icon inset**: only matter for packs with PNG icons. The defaults are
     fine to start with; see [Options](#%EF%B8%8F-options).
   - **Icon pack name**: a different name for the patched pack, handy with Clone app.
   - **Hide the pack's app icon**: turn on if you don't want a second copy of the pack in your app drawer.
   - **Custom icon mappings**: add any icons you want to assign yourself; see
     [Custom icon mappings](#%EF%B8%8F-custom-icon-mappings).

<p align="center">
  <img src="docs/screenshots/morphe-patch-selection.webp" alt="Moto Launcher support selected under Universal patches" width="220">
  <img src="docs/screenshots/morphe-patch-options.webp" alt="Moto Launcher support options" width="220">
</p>

### Step 5: Patch and install

1. Start patching. It takes a few seconds for most packs and longer for very large ones.
2. When it finishes, tap **Install**.
   - If you used **Clone app**, the patched pack installs next to the original.
   - If you didn't, Android refuses to install it over the Play Store version, because the patched pack is
     signed with a different key. Uninstall the original pack first, then install.
3. If something fails, the patch log shows why. See [Troubleshooting](#-troubleshooting).

### Step 6: Apply the icon pack in Moto Launcher

You apply the pack from **Moto Launcher's own settings**, not from inside the icon pack's app. This works the
same whether or not the pack's app icon is hidden.

1. Long-press an empty spot on the home screen and tap **Personalize** (or open *Settings → Personalize*).
2. Open **Icon packs**.
3. Select the patched pack. The preview shows a few of its icons.
4. Tap **Save**.

<p align="center">
  <img src="docs/screenshots/moto-icon-pack-picker.webp" alt="Moto Launcher icon pack picker" width="220">
</p>

> [!NOTE]
> Many icon pack apps have an **Apply** button with a Motorola option. You don't need it: Moto Launcher only
> reads the pack itself, and the patched pack works without opening its app. If you hid the pack's app icon,
> Moto Launcher's *Icon packs* screen is the only way to apply it.

### Can't find "Icon packs"?

On some phones and regions the **Icon packs** entry is hidden from the Personalize menu, although the screen
itself works. You can open it directly:

1. Install [Activity Launcher](https://play.google.com/store/apps/details?id=de.szalkowski.activitylauncher)
   (or a similar app, such as Shortcut Maker).
2. Search for **Personalize** (package `com.motorola.personalize`) and expand it.
3. Tap **IconPacksActivity**. Moto Launcher's *Icon packs* screen opens; continue from step 6.3.
4. *Optional:* long-press **IconPacksActivity** and create a home screen shortcut, so you can switch
   packs in one tap later.

With a computer and [adb](https://developer.android.com/tools/adb), this lists the screen's exact name
on your phone, which you can then open with `adb shell am start -n <name>`:

```bash
adb shell dumpsys package com.motorola.personalize | grep -i iconpack
```

### Step 7: Fine-tune (optional)

- **Icon shape:** *Personalize → Styles → Icon shape*. Every icon takes this shape. A squircle or rounded
  square usually fits converted artwork best.
- **Icons too big, too small or on the wrong colour:** patch again with a different
  [plate colour or inset](#%EF%B8%8F-options).
- **Apps without a themed icon:** give them one with [custom icon mappings](#%EF%B8%8F-custom-icon-mappings),
  then patch and install again. Re-select the pack in *Icon packs* if the changes don't show right away.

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

### Icon pack name

*Default: empty (keep the pack's own name).*

Renames the pack in Moto Launcher's *Icon packs* picker and in the app drawer, e.g. `Pix (custom)`. Use it
to tell copies apart when the same pack is installed twice with
[Clone app](#-keeping-the-original-pack-installed): the original and the clone otherwise have the same name.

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

<p align="center">
  <img src="docs/screenshots/custom-mappings.webp" alt="Custom icon mappings entered in Morphe Manager" width="220">
</p>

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
under the same name, unless you give the clone its own with the
[Icon pack name](#icon-pack-name) option.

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

This project makes icon packs you already own work with Motorola's stock launcher. It changes only what
Moto Launcher needs:

- **Resources and manifest only.** The patch edits the pack's icon list (`icon_config.xml`), adds adaptive
  versions of its icons and the intent filter Moto Launcher looks for. It doesn't modify the pack's code.
- **Everything else stays the same.** Licence checks, Google Play purchases and premium features are left
  as they are. Some pack apps show a licence message after patching because the app's signature changed;
  [Clone app](#-keeping-the-original-pack-installed) lets you keep the original app for those features.
- **Bring your own pack.** This repository doesn't include any icon packs, icons or APKs. Please don't share
  patched APKs.

Icon packs take a lot of work, so please support their creators by buying the packs you use. If you make an
icon pack and have questions about this project, feel free to
[open an issue](https://github.com/3d33p/moto-iconpack-patches/issues).

This project isn't affiliated with or endorsed by Motorola, Lenovo, Morphe or any icon pack developer, and is
provided as is, without warranty.

---

## 📜 License and credits

Licensed under **GPLv3**, see [LICENSE](LICENSE).

- Built on [Morphe](https://morphe.software) and its patches template.
- Moto Launcher's icon pack requirements were first documented by
  [moto-iconstudio](https://github.com/chaotic771/moto-iconstudio); this patch is an independent
  reimplementation as a Morphe patch.
