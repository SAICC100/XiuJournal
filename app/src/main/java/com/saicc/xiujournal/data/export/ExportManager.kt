package com.saicc.xiujournal.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * 导出管理器（手帐简化版）
 */
class ExportManager(private val context: Context) {

    fun saveTextToFile(content: String, fileName: String): Uri? {
        return try {
            val file = File(context.cacheDir, "$fileName.txt")
            file.writeText(content)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareContent(uri: Uri, mimeType: String = "*/*", title: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
