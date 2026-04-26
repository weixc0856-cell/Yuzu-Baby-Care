package com.yuzubaby.app.data.model

enum class RecordType(val label: String, val emoji: String, val unit: String = "") {
    FEED("母乳", "🍼"),
    BOTTLE("奶瓶", "🍼", "ml"),
    DIAPER("尿布", "💩"),
    SLEEP("睡觉", "💤", "h"),
    BATH("洗澡", "🛀"),
    PUMP("吸奶", "🍼", "ml"),
    MEDICINE("喂药", "💊"),
    NOTE("备忘", "📝");

    companion object {
        fun fromName(name: String): RecordType =
            entries.first { it.name == name }
    }
}
