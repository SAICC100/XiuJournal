package com.saicc.xiujournal.domain.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

/**
 * 文集（分类标签），用户可自定义创建
 * 默认文集：【手帐】，具有时间/地点/花费等扩展字段
 */
data class JournalCollection(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val DEFAULT_ID = "default_journal"
        val DEFAULT = JournalCollection(
            id = DEFAULT_ID,
            name = "手帐",
            isDefault = true,
            sortOrder = 0
        )
    }
}

/**
 * Tag（自定义颜色+名称）
 */
data class JournalTag(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: String = "FF6B6B",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toComposeColor(): Color {
        return try {
            Color(android.graphics.Color.parseColor("#$colorHex"))
        } catch (e: Exception) {
            Color(0xFFFF6B6B)
        }
    }
}

/**
 * 附件类型
 */
enum class AttachmentType {
    IMAGE, FILE
}

/**
 * 附件
 */
data class JournalAttachment(
    val id: String = UUID.randomUUID().toString(),
    val type: AttachmentType,
    val uri: String,
    val fileName: String = "",
    val fileSizeBytes: Long = 0L
)

/**
 * 手帐条目
 */
data class JournalEntry(
    val id: String = UUID.randomUUID().toString(),
    val collectionId: String = JournalCollection.DEFAULT_ID,
    val content: String = "",
    val attachments: List<JournalAttachment> = emptyList(),
    val tags: List<JournalTag> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),

    // ---- 【手帐】文集专属字段 ----
    val entryTime: Long? = null,
    val location: String? = null,
    val expense: Double = 0.0
) {
    val isHandZhang: Boolean get() = collectionId == JournalCollection.DEFAULT_ID

    val images: List<JournalAttachment> get() = attachments.filter { it.type == AttachmentType.IMAGE }
    val files: List<JournalAttachment> get() = attachments.filter { it.type == AttachmentType.FILE }
    val displayTime: Long get() = entryTime ?: createdAt
}

/**
 * 地点访问统计
 */
data class LocationStat(
    val location: String,
    val count: Int
)

/**
 * Tag 花费统计
 */
data class TagExpenseStat(
    val tag: JournalTag,
    val totalExpense: Double,
    val entryCount: Int
)
