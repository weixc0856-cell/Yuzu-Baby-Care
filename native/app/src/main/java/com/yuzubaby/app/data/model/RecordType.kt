package com.yuzubaby.app.data.model

enum class RecordType(
    val label: String,
    val emoji: String,
    val unit: String = "",
    val colorHex: Long
) {
    FEED("母乳", "🤱", colorHex = 0xFFFFB5C2),
    BOTTLE("奶瓶", "🍼", "ml", 0xFFB5D8FF),
    DIAPER("尿布", "💩", colorHex = 0xFFB5FFC8),
    SLEEP("睡觉", "💤", "h", 0xFFD5B5FF),
    BATH("洗澡", "🛀", colorHex = 0xFFFFD5B5),
    PUMP("吸奶", "🍼", "ml", 0xFFFFF3B5),
    MEDICINE("喂药", "💊", colorHex = 0xFFB5FFEA),
    NOTE("备忘", "📝", colorHex = 0xFFE8D5FF);

    companion object {
        fun fromName(name: String): RecordType? =
            entries.find { it.name == name }
    }
}
