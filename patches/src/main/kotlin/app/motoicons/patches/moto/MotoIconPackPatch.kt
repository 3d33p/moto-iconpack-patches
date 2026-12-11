package app.motoicons.patches.moto

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.xml.XmlElement
import java.util.logging.Logger

/*
 * Motorola's stock launcher (com.motorola.launcher3) only lists and applies an icon pack when:
 *  1. an activity of the pack declares the com.motorola.launcher.ACTION_ICON_PACK intent action,
 *  2. the pack has res/xml/icon_config.xml (the same item format as appfilter.xml),
 *  3. every icon in that config is an AdaptiveIconDrawable. The launcher fills the layer canvas
 *     with black first, so the artwork gets a solid background plate.
 *
 * This patch works on any icon pack: it needs no bytecode changes, only resources.
 */

private val logger = Logger.getLogger("MotoIconPackPatch")

private const val MOTO_ACTION_ICON_PACK = "com.motorola.launcher.ACTION_ICON_PACK"
private const val MOTO_ACTION_ICON_PACK_CHANGED = "com.motorola.launcher3.ICON_PACK_CHANGED"
private const val PLATE_COLOR_NAME = "moto_icon_plate"
private const val WRAPPER_DIR = "res/drawable-anydpi-v26"

private val CONFIG_SOURCES = listOf("res/xml/icon_config.xml", "assets/appfilter.xml", "res/xml/appfilter.xml")
private val RESOURCE_NAME = Regex("^[a-z_][a-z0-9_]*$")
private val COLOR = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

private val ICON_PACK_ACTIONS = setOf(
    "org.adw.launcher.THEMES",
    "com.novalauncher.THEME",
    "com.teslacoilsw.launcher.THEME",
    "com.gau.go.launcherex.theme",
    "com.anddoes.launcher.THEME",
    "com.fede.launcher.THEME_ICONPACK",
)

private fun String.escapeXml() = replace("&", "&amp;").replace("\"", "&quot;")
    .replace("<", "&lt;").replace(">", "&gt;")

/** An appfilter entry kept as its tag and attributes. */
private class Entry(val tag: String, val attributes: Map<String, String>)

private fun XmlElement.toEntries(): List<Entry> = elements()
    .drop(1)
    .map { element -> Entry(element.tag, element.attributeNames.associateWith { element.attribute(it)!! }) }
    .toList()

private val COMPONENT_INFO = Regex("""^ComponentInfo\{([^/\}]+)/([^\}]*)\}$""")
private val PACKAGE_NAME = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")
private val ACTIVITY_NAME = Regex("^\\.?[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*$")

private fun componentInfo(packageName: String, activity: String) =
    "ComponentInfo{$packageName/${if (activity.startsWith(".")) packageName + activity else activity}}"

private fun String.normalized() = lowercase().filter { it.isLetterOrDigit() }

/** The package of an appfilter item, from its component or package attribute. */
private fun Entry.packageName(): String? {
    val component = attributes["component"]
    if (!component.isNullOrEmpty()) {
        return (COMPONENT_INFO.matchEntire(component)?.groupValues?.get(1) ?: component.substringBefore('/'))
            .ifEmpty { null }
    }
    return attributes["package"]?.removePrefix("PackageInfo{")?.removeSuffix("}")?.ifEmpty { null }
}

/**
 * How Moto Launcher (IconPack.getDrawableName in com.motorola.launcher3) picks an icon for an app:
 *  1. the exact component, compared against lowercased config keys, so it rarely matches CamelCase activities,
 *  2. "package/", which the launcher registers for the FIRST item of each package in the config,
 *  3. <item package="..."> entries.
 * So it effectively matches by package name, and the first item of a package wins. A custom mapping
 * therefore removes every pack item of its package and is written before all other items.
 */
private class CustomMappings(val items: List<Entry>, val packages: Set<String>)

/**
 * Parses the "Custom icon mappings" option. Bad entries are logged and skipped,
 * so one typo does not fail the whole patch.
 */
private fun parseCustomMappings(text: String?, drawables: Set<String>): CustomMappings {
    val items = mutableListOf<Entry>()
    val packages = mutableSetOf<String>()
    if (text.isNullOrBlank()) return CustomMappings(items, packages)

    text.split('\n', ';').map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { line ->
        val parts = line.split('=', limit = 2).map { it.trim() }
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            logger.warning("Custom mapping skipped, expected package=icon_name: $line")
            return@forEach
        }
        val (target, drawable) = parts

        if (drawable !in drawables) {
            val wanted = drawable.normalized()
            val similar = drawables.filter { wanted.isNotEmpty() && wanted in it.normalized() }.sorted().take(10)
            logger.warning(
                "Custom mapping skipped, the pack has no icon named \"$drawable\": $line" +
                    if (similar.isEmpty()) "" else ". Similar icons: ${similar.joinToString()}"
            )
            return@forEach
        }

        val componentMatch = COMPONENT_INFO.matchEntire(target)
        val (packageName, activity) = when {
            componentMatch != null -> componentMatch.groupValues[1] to componentMatch.groupValues[2].ifEmpty { null }
            '/' in target -> target.substringBefore('/') to target.substringAfter('/').ifEmpty { null }
            else -> target to null
        }
        if (!PACKAGE_NAME.matches(packageName) || (activity != null && !ACTIVITY_NAME.matches(activity))) {
            logger.warning("Custom mapping skipped, not a valid package or activity name: $line")
            return@forEach
        }
        if (!packages.add(packageName.lowercase())) {
            logger.warning("Custom mapping skipped, $packageName is already mapped by an earlier entry: $line")
            return@forEach
        }

        // An activity, if given, is kept for other tools reading the config. The package entries do the matching:
        // "ComponentInfo{package/}" is registered as "package/" (lowercased), and package="..." keeps the case.
        if (activity != null) {
            items += Entry("item", mapOf("component" to componentInfo(packageName, activity), "drawable" to drawable))
        }
        items += Entry("item", mapOf("component" to "ComponentInfo{$packageName/}", "drawable" to drawable))
        items += Entry("item", mapOf("package" to packageName, "drawable" to drawable))
        logger.info("Custom mapping: $packageName -> $drawable")
    }
    return CustomMappings(items, packages)
}

@Suppress("unused")
val motoIconPackPatch = patch(
    name = "Moto Launcher support",
    description = "Makes an icon pack show up in and work with Motorola's stock launcher (Personalize → Icon packs). " +
        "Adds the Motorola intent filter, an icon_config.xml generated from appfilter.xml and adaptive-icon " +
        "wrappers for icons that are not adaptive. The pack keeps working with other launchers.",
    default = false,
) {
    // No compatibleWith(): a universal patch that can be applied to any icon pack.

    val plateColor by stringOption(
        key = "plateColor",
        default = "#1C1C1E",
        values = mapOf(
            "Dark glass" to "#1C1C1E",
            "Black" to "#000000",
            "White" to "#FFFFFF",
            "Material dark grey" to "#303030",
        ),
        title = "Background plate color",
        description = "Color behind icons that are not adaptive. Moto Launcher draws transparent areas as black, " +
            "so a solid plate keeps line and translucent icons readable. Use #RRGGBB or #AARRGGBB.",
        required = true,
    ) { it != null && COLOR.matches(it) }

    val inset by intOption(
        key = "inset",
        default = 24,
        values = mapOf("Small icons (30%)" to 30, "Default (24%)" to 24, "Large icons (16%)" to 16),
        title = "Icon inset",
        description = "How far, in percent from 5 to 45, the artwork is shrunk inside the adaptive icon. " +
            "Larger values give smaller icons; about 24% keeps square artwork inside circle masks.",
        required = true,
    ) { it != null && it in 5..45 }

    val customMappings by stringOption(
        key = "customMappings",
        title = "Custom icon mappings",
        description = """
            Pick icons of this pack for any app, or replace the icon it picks.
            Separate entries with ; or new lines. Each entry is package=icon_name, where icon_name
            is the drawable name of an icon in the pack (shown in most icon pack dashboards).
            Moto Launcher matches icons by package, so the package name is all you need.
            com.example.app/.MainActivity and ComponentInfo{...} targets are accepted too.

            Example: com.whatsapp=whatsapp_alt; org.example.notes=notes
        """.trimIndent(),
    )

    execute {
        // 1. Read the icon mapping from whichever source maps the most apps.
        val sources = CONFIG_SOURCES.filter { listDecodableFiles(it).isNotEmpty() }
        val (source, entries) = sources.map { path ->
            val entries = try {
                if (path.startsWith("assets/")) {
                    resourceFile(path).inputStream().use { readXml(it) }.use { it.root.toEntries() }
                } else {
                    resourceXml(path).use { it.root.toEntries() }
                }
            } catch (e: Exception) {
                logger.warning("Could not read $path: ${e.message}")
                emptyList()
            }
            path to entries
        }.maxByOrNull { (_, entries) -> entries.count { it.tag == "item" } }
            ?: throw PatchException("This app has no appfilter.xml, so it is not an icon pack this patch can convert.")

        val packItems = entries.filter {
            it.tag == "item" && !it.attributes["drawable"].isNullOrEmpty() &&
                (!it.attributes["component"].isNullOrEmpty() || !it.attributes["package"].isNullOrEmpty())
        }
        if (packItems.isEmpty()) throw PatchException("$source maps no apps to icons.")
        logger.info("Icon mapping read from $source: ${packItems.size} items")

        // 2. Find the drawables of the pack and which of them are adaptive icons already.
        val drawableFiles = listDecodableFiles("res/drawable*")
        val drawables = drawableFiles.map { it.substringAfterLast('/').substringBefore('.') }.toSet()

        // User mappings come first and replace every mapping the pack has for the same package.
        val custom = parseCustomMappings(customMappings, drawables)
        val items = custom.items + packItems.filter { it.packageName()?.lowercase() !in custom.packages }

        val referenced = items.mapNotNull { it.attributes["drawable"] }.toMutableSet()
        // Moto checks calendar entries before anything else, so a custom mapping drops them for its package.
        val calendars = entries.filter { it.tag == "calendar" && it.packageName()?.lowercase() !in custom.packages }
        if (calendars.isNotEmpty() && "calendar" in drawables) referenced += "calendar"

        val adaptive = drawableFiles
            .filter { it.endsWith(".xml") && it.substringAfterLast('/').removeSuffix(".xml") in referenced }
            .filter { path ->
                try {
                    resourceXml(path).use { it.root.tag == "adaptive-icon" }
                } catch (e: Exception) {
                    false
                }
            }
            .map { it.substringAfterLast('/').removeSuffix(".xml") }
            .toSet()

        val toWrap = referenced.filter { it in drawables && it !in adaptive && RESOURCE_NAME.matches(it) }.toSet()
        var suffix = "_moto"
        while (toWrap.any { it + suffix in drawables }) suffix += "_moto"
        fun mapped(name: String) = if (name in toWrap) name + suffix else name

        // 3. Plate color and adaptive-icon wrappers.
        resourceXml("res/values/colors.xml", copy = false).use { colors ->
            colors.root.appendChild("color") {
                setAttribute("name", PLATE_COLOR_NAME)
                text = plateColor!!
            }
        }

        toWrap.forEach { name ->
            resourceFile("$WRAPPER_DIR/${name}$suffix.xml", copy = false).writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@color/$PLATE_COLOR_NAME" />
                    <foreground>
                        <inset android:drawable="@drawable/$name" android:inset="${inset!!}%" />
                    </foreground>
                </adaptive-icon>
                """.trimIndent() + "\n"
            )
        }
        logger.info("Wrapped ${toWrap.size} icons, ${adaptive.size} were adaptive already")

        // 4. icon_config.xml in the item format of appfilter.xml, pointing at adaptive drawables.
        val config = buildString {
            appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
            appendLine("<resources>")
            appendLine("    <version>1</version>")
            items.forEach { item ->
                val drawable = mapped(item.attributes["drawable"]!!).escapeXml()
                val component = item.attributes["component"]
                val target = if (!component.isNullOrEmpty()) {
                    "component=\"${component.escapeXml()}\""
                } else {
                    "package=\"${item.attributes["package"].orEmpty().escapeXml()}\""
                }
                appendLine("""    <item $target drawable="$drawable" />""")
            }
            calendars.forEach { calendar ->
                val component = calendar.attributes["component"].orEmpty()
                val prefix = calendar.attributes["prefix"].orEmpty()
                appendLine("""    <calendar component="${component.escapeXml()}" prefix="${prefix.escapeXml()}" />""")
                // A static fallback for the calendar app.
                if (component.isNotEmpty() && "calendar" in drawables) {
                    appendLine("""    <item component="${component.escapeXml()}" drawable="${mapped("calendar")}" />""")
                }
            }
            entries.filter { it.tag !in setOf("item", "calendar", "resources", "version") }.forEach { extra ->
                val attributes = extra.attributes.entries.joinToString(" ") { (k, v) -> "$k=\"${v.escapeXml()}\"" }
                appendLine("    <${extra.tag} $attributes />")
            }
            appendLine("</resources>")
        }
        resourceFile("res/xml/icon_config.xml", copy = false).writeText(config)

        // Moto reads theme_resources.xml only when icon_config.xml is missing, so other files are left alone.

        // 5. Make the pack discoverable by Moto Launcher.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val activities = (manifest.elements("activity") + manifest.elements("activity-alias")).toList()
            fun actionsOf(activity: XmlElement) = activity.children("intent-filter")
                .flatMap { it.children("action") }
                .mapNotNull { it.attribute("android:name") }

            if (activities.any { MOTO_ACTION_ICON_PACK in actionsOf(it) }) {
                logger.info("Moto intent filter already present")
                return@use
            }

            val target = activities.firstOrNull { activity ->
                val filters = activity.children("intent-filter")
                filters.any { filter ->
                    filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                        filter.children("category").any {
                            it.attribute("android:name") == "android.intent.category.LAUNCHER"
                        }
                }
            } ?: activities.firstOrNull { activity -> actionsOf(activity).any { it in ICON_PACK_ACTIONS } }
            ?: activities.firstOrNull()
            ?: throw PatchException("The manifest has no activity to add the Moto intent filter to.")

            if (target.attribute("android:exported") == "false") target.setAttribute("android:exported", "true")

            target.appendChild("intent-filter") {
                appendChild("action") { setAttribute("android:name", MOTO_ACTION_ICON_PACK) }
                appendChild("action") { setAttribute("android:name", MOTO_ACTION_ICON_PACK_CHANGED) }
                appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
            }
            logger.info("Added the Moto intent filter to ${target.attribute("android:name")}")
        }
    }
}
