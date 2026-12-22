package com.ariftxn.wetime.data

data class AppIconOption(
    val id: String,
    val emoji: String,
    val label: String,
    val defaultStartHex: Long,
    val defaultEndHex: Long
)

data class AccentPaletteOption(
    val id: String,
    val label: String,
    val startHex: Long,
    val endHex: Long
)

object IconCatalog {
    val icons: List<AppIconOption> = listOf(
        AppIconOption("twk_pillar", "🏛️", "TWK", 0xFF60A5FA, 0xFF7C3AED),
        AppIconOption("tiu_brain", "🧠", "TIU", 0xFFFF56A8, 0xFFA855F7),
        AppIconOption("tkp_hands", "🤝", "TKP", 0xFF34D399, 0xFF06B6D4),
        AppIconOption("skd_trophy", "🏆", "SKD", 0xFFFBBF24, 0xFFFF56A8),
        AppIconOption("timer", "⏱️", "Timer", 0xFFFF56A8, 0xFF9333EA),
        AppIconOption("bell", "🔔", "Alarm", 0xFFF472B6, 0xFFEC4899),
        AppIconOption("book", "📚", "Belajar", 0xFF38BDF8, 0xFF6366F1),
        AppIconOption("target", "🎯", "Target", 0xFFFB7185, 0xFFC026D3),
        AppIconOption("fire", "🔥", "Fokus", 0xFFFB923C, 0xFFE11D48),
        AppIconOption("bolt", "⚡", "Cepat", 0xFFFACC15, 0xFFEC4899),
        AppIconOption("grad", "🎓", "Ujian", 0xFF818CF8, 0xFF9333EA),
        AppIconOption("pencil", "✍️", "Latihan", 0xFF2DD4BF, 0xFF3B82F6),
        AppIconOption("chart", "📊", "Analisis", 0xFF60A5FA, 0xFFA855F7),
        AppIconOption("diamond", "💎", "Premium", 0xFF67E8F9, 0xFFA855F7),
        AppIconOption("star", "⭐", "Favorit", 0xFFFDE047, 0xFFFF56A8),
        AppIconOption("coffee", "☕", "Istirahat", 0xFFD97706, 0xFF9333EA),
        AppIconOption("headphones", "🎧", "Audio", 0xFFE879F9, 0xFF6366F1),
        AppIconOption("rocket", "🚀", "Sprint", 0xFFFF56A8, 0xFF2563EB),
        AppIconOption("shield", "🛡️", "Disiplin", 0xFF4ADE80, 0xFF6366F1),
        AppIconOption("bulb", "💡", "Logika", 0xFFFDE047, 0xFFA855F7),
        AppIconOption("compass", "🧭", "Arah", 0xFF38BDF8, 0xFFEC4899),
        AppIconOption("clock", "🕒", "Sesi", 0xFFC084FC, 0xFFEC4899),
        AppIconOption("medal", "🏅", "Juara", 0xFFF59E0B, 0xFFDB2777),
        AppIconOption("check", "✅", "Tuntas", 0xFF34D399, 0xFF8B5CF6)
    )

    val palettes: List<AccentPaletteOption> = listOf(
        AccentPaletteOption("pink_purple", "Aura Pink", 0xFFFF56A8, 0xFF9333EA),
        AccentPaletteOption("blue_violet", "Biru Ungu", 0xFF60A5FA, 0xFF7C3AED),
        AccentPaletteOption("cyan_indigo", "Cyan Glass", 0xFF22D3EE, 0xFF6366F1),
        AccentPaletteOption("amber_pink", "Emas Rose", 0xFFFBBF24, 0xFFEC4899),
        AccentPaletteOption("emerald_teal", "Hijau Mint", 0xFF34D399, 0xFF06B6D4),
        AccentPaletteOption("sunset_orchid", "Magma Pink", 0xFFFB7185, 0xFFC026D3)
    )

    fun find(id: String): AppIconOption {
        return icons.find { it.id == id } ?: icons.first()
    }
}
