package com.brechq.voicely.core.models

data class LanguageOption(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val isQuickChip: Boolean = false,
)

/**
 * Official 99 languages supported by OpenAI Whisper multilingual models plus auto-detection.
 */
object WhisperLanguages {
    val AUTO = LanguageOption(
        code = "auto",
        displayName = "Multilingual (Auto)",
        shortLabel = "AUTO",
    )

    val ALL: List<LanguageOption> = listOf(
        // Quick chip languages (exact order matching Voicely design reference)
        LanguageOption("en", "English", "EN", isQuickChip = true),
        LanguageOption("ms", "Bahasa Melayu", "MS", isQuickChip = true),
        LanguageOption("id", "Indonesian", "ID", isQuickChip = true),
        LanguageOption("ja", "Japanese", "JA", isQuickChip = true),
        LanguageOption("zh", "Mandarin", "ZH", isQuickChip = true),
        LanguageOption("es", "Spanish", "ES", isQuickChip = true),
        LanguageOption("ar", "Arabic", "AR", isQuickChip = true),
        LanguageOption("ko", "Korean", "KO", isQuickChip = true),
        // Remaining 91 Whisper languages (alphabetical)
        LanguageOption("af", "Afrikaans", "AF"),
        LanguageOption("sq", "Albanian", "SQ"),
        LanguageOption("am", "Amharic", "AM"),
        LanguageOption("hy", "Armenian", "HY"),
        LanguageOption("as", "Assamese", "AS"),
        LanguageOption("az", "Azerbaijani", "AZ"),
        LanguageOption("ba", "Bashkir", "BA"),
        LanguageOption("eu", "Basque", "EU"),
        LanguageOption("be", "Belarusian", "BE"),
        LanguageOption("bn", "Bengali", "BN"),
        LanguageOption("bs", "Bosnian", "BS"),
        LanguageOption("br", "Breton", "BR"),
        LanguageOption("bg", "Bulgarian", "BG"),
        LanguageOption("ca", "Catalan", "CA"),
        LanguageOption("hr", "Croatian", "HR"),
        LanguageOption("cs", "Czech", "CS"),
        LanguageOption("da", "Danish", "DA"),
        LanguageOption("nl", "Dutch", "NL"),
        LanguageOption("et", "Estonian", "ET"),
        LanguageOption("fo", "Faroese", "FO"),
        LanguageOption("fi", "Finnish", "FI"),
        LanguageOption("fr", "French", "FR"),
        LanguageOption("gl", "Galician", "GL"),
        LanguageOption("ka", "Georgian", "KA"),
        LanguageOption("de", "German", "DE"),
        LanguageOption("el", "Greek", "EL"),
        LanguageOption("gu", "Gujarati", "GU"),
        LanguageOption("ht", "Haitian Creole", "HT"),
        LanguageOption("ha", "Hausa", "HA"),
        LanguageOption("haw", "Hawaiian", "HAW"),
        LanguageOption("he", "Hebrew", "HE"),
        LanguageOption("hi", "Hindi", "HI"),
        LanguageOption("hu", "Hungarian", "HU"),
        LanguageOption("is", "Icelandic", "IS"),
        LanguageOption("it", "Italian", "IT"),
        LanguageOption("jw", "Javanese", "JW"),
        LanguageOption("kn", "Kannada", "KN"),
        LanguageOption("kk", "Kazakh", "KK"),
        LanguageOption("km", "Khmer", "KM"),
        LanguageOption("lo", "Lao", "LO"),
        LanguageOption("la", "Latin", "LA"),
        LanguageOption("lv", "Latvian", "LV"),
        LanguageOption("ln", "Lingala", "LN"),
        LanguageOption("lt", "Lithuanian", "LT"),
        LanguageOption("lb", "Luxembourgish", "LB"),
        LanguageOption("mk", "Macedonian", "MK"),
        LanguageOption("mg", "Malagasy", "MG"),
        LanguageOption("ml", "Malayalam", "ML"),
        LanguageOption("mt", "Maltese", "MT"),
        LanguageOption("mi", "Maori", "MI"),
        LanguageOption("mr", "Marathi", "MR"),
        LanguageOption("mn", "Mongolian", "MN"),
        LanguageOption("my", "Myanmar", "MY"),
        LanguageOption("ne", "Nepali", "NE"),
        LanguageOption("no", "Norwegian", "NO"),
        LanguageOption("nn", "Nynorsk", "NN"),
        LanguageOption("oc", "Occitan", "OC"),
        LanguageOption("ps", "Pashto", "PS"),
        LanguageOption("fa", "Persian", "FA"),
        LanguageOption("pl", "Polish", "PL"),
        LanguageOption("pt", "Portuguese", "PT"),
        LanguageOption("pa", "Punjabi", "PA"),
        LanguageOption("ro", "Romanian", "RO"),
        LanguageOption("ru", "Russian", "RU"),
        LanguageOption("sa", "Sanskrit", "SA"),
        LanguageOption("sr", "Serbian", "SR"),
        LanguageOption("sn", "Shona", "SN"),
        LanguageOption("sd", "Sindhi", "SD"),
        LanguageOption("si", "Sinhala", "SI"),
        LanguageOption("sk", "Slovak", "SK"),
        LanguageOption("sl", "Slovenian", "SL"),
        LanguageOption("so", "Somali", "SO"),
        LanguageOption("su", "Sundanese", "SU"),
        LanguageOption("sw", "Swahili", "SW"),
        LanguageOption("sv", "Swedish", "SV"),
        LanguageOption("tl", "Tagalog", "TL"),
        LanguageOption("tg", "Tajik", "TG"),
        LanguageOption("ta", "Tamil", "TA"),
        LanguageOption("tt", "Tatar", "TT"),
        LanguageOption("te", "Telugu", "TE"),
        LanguageOption("th", "Thai", "TH"),
        LanguageOption("bo", "Tibetan", "BO"),
        LanguageOption("tr", "Turkish", "TR"),
        LanguageOption("tk", "Turkmen", "TK"),
        LanguageOption("uk", "Ukrainian", "UK"),
        LanguageOption("ur", "Urdu", "UR"),
        LanguageOption("uz", "Uzbek", "UZ"),
        LanguageOption("vi", "Vietnamese", "VI"),
        LanguageOption("cy", "Welsh", "CY"),
        LanguageOption("yi", "Yiddish", "YI"),
        LanguageOption("yo", "Yoruba", "YO"),
    )

    val QUICK_CHIPS: List<LanguageOption> = ALL.filter { it.isQuickChip }

    val REMAINING_COUNT: Int = (ALL.size - QUICK_CHIPS.size).coerceAtLeast(0)

    fun byCode(code: String): LanguageOption =
        if (code == AUTO.code) AUTO else ALL.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AUTO

    fun filterLabel(code: String): String =
        if (code == AUTO.code) "Multilingual" else byCode(code).displayName

    fun search(query: String): List<LanguageOption> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return ALL
        return ALL.filter {
            it.displayName.contains(trimmed, ignoreCase = true) ||
                it.code.equals(trimmed, ignoreCase = true) ||
                it.shortLabel.equals(trimmed, ignoreCase = true)
        }
    }
}
