package com.example.domain

enum class CreatureSpecies(
    val id: String,
    val eggTitlePersian: String,
    val eggHintPersian: String,
    val speciesLabelPersian: String,
    val accentColorHex: Long,
    val secondaryColorHex: Long
) {
    SPARK(
        id = "spark",
        eggTitlePersian = "تخم جرقه",
        eggHintPersian = "این یکی داغه و بی‌قراره... انگار نمی‌تونه یه جا بند بشه.",
        speciesLabelPersian = "روباه آتشیِ جرقه‌ای",
        accentColorHex = 0xFFFF6B35,
        secondaryColorHex = 0xFFFFB703
    ),
    MOSS(
        id = "moss",
        eggTitlePersian = "تخم خزه",
        eggHintPersian = "این یکی آروم و سنگینه... بوی جنگل بعد از بارون می‌ده.",
        speciesLabelPersian = "روح جنگلِ خزه‌ای",
        accentColorHex = 0xFF2D6A4F,
        secondaryColorHex = 0xFF74C69D
    ),
    WAVE(
        id = "wave",
        eggTitlePersian = "تخم موج",
        eggHintPersian = "این یکی خنکه و آرومه... انگار صدای دریا ازش میاد.",
        speciesLabelPersian = "نهنگ‌عروسِ موجی",
        accentColorHex = 0xFF0096C7,
        secondaryColorHex = 0xFF90E0EF
    ),
    STAR(
        id = "star",
        eggTitlePersian = "تخم ستاره",
        eggHintPersian = "این یکی کنجکاوه و پر از سؤاله... می‌درخشه و انگار همه چی رو می‌پرسه.",
        speciesLabelPersian = "گربه‌جغدِ کیهانی",
        accentColorHex = 0xFF6948E8,
        secondaryColorHex = 0xFFFFD166
    ),
    SHADOW(
        id = "shadow",
        eggTitlePersian = "تخم سایه",
        eggHintPersian = "این یکی ساکته و مرموزه... انگار یه چیزی رو پنهون کرده.",
        speciesLabelPersian = "گربه‌شبحِ سایه‌ای",
        accentColorHex = 0xFF4A3F6B,
        secondaryColorHex = 0xFFC77DFF
    );

    companion object {
        fun fromId(id: String?): CreatureSpecies? =
            entries.firstOrNull { it.id == id }
    }
}
