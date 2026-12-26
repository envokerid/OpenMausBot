package com.openmausbot.companion.ui

/**
 * The named desktop skins, mirrored here so the companion keeps the same
 * palette rather than reducing the choice to a light/dark switch.
 */
enum class AppearanceSkin(
    val wireValue: String,
    val label: String,
    val isDark: Boolean,
    val colors: SkinColors,
) {
    MIDNIGHT(
        "midnight", "Midnight", true,
        SkinColors(
            app = "171717", panel = "0E0E0E", raised = "202020", raisedPressed = "2C2C2C", card = "1F1F1F", inset = "1B1B1B",
            control = "282828", outline = "383838", ink = "F5F5F5", secondaryInk = "FCFCFC99", tertiaryInk = "F5F5F591", accent = "1084FE",
            accentText = "7FC0FF", accentInk = "FFFFFF", success = "38D591", danger = "FF5667", dangerInk = "FFFFFF", warning = "FF9800", neutralPrimary = true,
        ),
    ),
    ATELIER(
        "atelier", "Atelier", false,
        SkinColors(
            app = "F5F1EB", panel = "FBF8F2", raised = "FFFFFF", raisedPressed = "F2E9DC", card = "FFFFFF", inset = "F5F1EB",
            control = "ECE4D6", outline = "C8BDA8", ink = "1A1A18", secondaryInk = "6B6559", tertiaryInk = "6D685C", accent = "A05F25",
            accentText = "96551F", accentInk = "FFFFFF", success = "3F6B47", danger = "A33A32", dangerInk = "FFFFFF", warning = "7A5F31",
        ),
    ),
    FOUNDRY(
        "foundry", "Foundry", true,
        SkinColors(
            app = "100E0B", panel = "171410", raised = "262019", raisedPressed = "322B21", card = "1E1A14", inset = "0B0A08",
            control = "262019", outline = "3D3529", ink = "F4EFE4", secondaryInk = "B0A696", tertiaryInk = "9C9384", accent = "D99A3E",
            accentText = "E0A44C", accentInk = "1C150C", success = "57B078", danger = "E0685E", dangerInk = "1C0D0B", warning = "DFA441",
        ),
    ),
    LAGOON(
        "lagoon", "Lagoon", false,
        SkinColors(
            app = "DFECEB", panel = "ECF4F3", raised = "FFFFFF", raisedPressed = "CFE4E1", card = "FFFFFF", inset = "D5E8E5",
            control = "C3DCD9", outline = "AEBFBD", ink = "14201F", secondaryInk = "4D5C5B", tertiaryInk = "566564", accent = "11736D",
            accentText = "0D5F5A", accentInk = "FFFFFF", success = "2F6B4F", danger = "A8382F", dangerInk = "FFFFFF", warning = "7A5A2A",
        ),
    ),
    GRAPHITE(
        "graphite", "Graphite", true,
        SkinColors(
            app = "111214", panel = "181A1D", raised = "2A2D32", raisedPressed = "353941", card = "22252A", inset = "0D0E10",
            control = "2A2D32", outline = "3B4048", ink = "F2F4F7", secondaryInk = "B3B8C2", tertiaryInk = "9FA4AD", accent = "4F75A2",
            accentText = "8FB4DF", accentInk = "FFFFFF", success = "63B58A", danger = "DD6B73", dangerInk = "1E0B0E", warning = "D3A150",
        ),
    ),
    LINEN(
        "linen", "Linen", false,
        SkinColors(
            app = "ECEFF3", panel = "F5F6F8", raised = "FFFFFF", raisedPressed = "E1E6ED", card = "FFFFFF", inset = "E6E9EE",
            control = "D3D9E1", outline = "B4BBC5", ink = "1D2229", secondaryInk = "59616C", tertiaryInk = "5F6671", accent = "355F8A",
            accentText = "2C5680", accentInk = "FFFFFF", success = "2F704F", danger = "A83D48", dangerInk = "FFFFFF", warning = "765B2B",
        ),
    ),
    DUSK(
        "dusk", "Dusk", true,
        SkinColors(
            app = "121014", panel = "19161C", raised = "2B2630", raisedPressed = "37303D", card = "231F27", inset = "0D0B0F",
            control = "2B2630", outline = "403847", ink = "F4EFF6", secondaryInk = "B9AFBD", tertiaryInk = "A199A5", accent = "765683",
            accentText = "C49BD2", accentInk = "FFFFFF", success = "6FAD83", danger = "DB727A", dangerInk = "210C10", warning = "D0A35D",
        ),
    ),
    DAYLIGHT(
        "daylight", "Daylight", false,
        SkinColors(
            app = "FFFFFF", panel = "F2F1EE", raised = "FFFFFF", raisedPressed = "D6D5CF", card = "F4F3F0", inset = "E6E5E1",
            control = "E0DFDA", outline = "0B0B0C3D", ink = "0B0B0C", secondaryInk = "0B0B0CA3", tertiaryInk = "0B0B0C99", accent = "126FD4",
            accentText = "0B69CC", accentInk = "FFFFFF", success = "007A44", danger = "CD2834", dangerInk = "FFFFFF", warning = "9C5B00", neutralPrimary = true,
        ),
    ),
    ;

    companion object {
        /** Matches the desktop picker on a fresh install and for invalid old values. */
        val DEFAULT = MIDNIGHT

        fun fromWire(value: String?): AppearanceSkin =
            entries.firstOrNull { it.wireValue == value } ?: DEFAULT
    }
}

data class SkinColors(
    val app: String,
    val panel: String,
    val raised: String,
    val raisedPressed: String,
    val card: String,
    val inset: String,
    val control: String,
    val outline: String,
    val ink: String,
    val secondaryInk: String,
    val tertiaryInk: String,
    val accent: String,
    val accentText: String,
    val accentInk: String,
    val success: String,
    val danger: String,
    val dangerInk: String,
    val warning: String,
    val neutralPrimary: Boolean = false,
)
