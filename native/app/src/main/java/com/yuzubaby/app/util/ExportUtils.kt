package com.yuzubaby.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import com.yuzubaby.app.data.model.BabyInfo

object ExportUtils {

    data class ExportData(
        val babyInfo: BabyInfo,
        val records: List<BabyCareRecordEntity>,
        val exportTime: String
    )

    fun buildExportJson(babyInfo: BabyInfo, records: List<BabyCareRecordEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("{")
        sb.appendLine("  \"babyInfo\": {")
        sb.appendLine("    \"name\": \"${escapeJson(babyInfo.name)}\",")
        sb.appendLine("    \"birthDate\": ${babyInfo.birthDate ?: "null"}")
        sb.appendLine("  },")
        sb.appendLine("  \"records\": [")
        records.forEachIndexed { index, record ->
            sb.appendLine("    {")
            sb.appendLine("      \"id\": \"${record.id}\",")
            sb.appendLine("      \"type\": \"${record.type}\",")
            sb.appendLine("      \"startTime\": ${record.startTime},")
            sb.appendLine("      \"endTime\": ${record.endTime ?: "null"},")
            sb.appendLine("      \"note\": ${if (record.note != null) "\"${escapeJson(record.note)}\"" else "null"},")
            sb.appendLine("      \"amount\": ${record.amount ?: "null"},")
            sb.appendLine("      \"diaperType\": ${if (record.diaperType != null) "\"${record.diaperType}\"" else "null"},")
            sb.appendLine("      \"side\": ${if (record.side != null) "\"${record.side}\"" else "null"},")
            sb.appendLine("      \"createdAt\": ${record.createdAt},")
            sb.appendLine("      \"updatedAt\": ${record.updatedAt}")
            sb.append(if (index < records.lastIndex) "    },\n" else "    }\n")
        }
        sb.appendLine("  ]")
        sb.append("}")
        return sb.toString()
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("柚子宝宝数据", text)
        clipboard.setPrimaryClip(clip)
    }

    private fun escapeJson(s: String): String {
        return s.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
