package com.example.rentdrive.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

data class DocumentImageMeta(
    val fileName: String?,
    val mimeType: String?,
    val sizeBytes: Long?
)

object DocumentFileValidator {

    fun inspect(context: Context, uri: Uri): DocumentImageMeta {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)?.lowercase()
        var displayName: String? = null
        var sizeBytes: Long? = null

        runCatching {
            resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        }

        val resolvedMime = mimeType ?: inferMimeFromFileName(displayName)
        return DocumentImageMeta(
            fileName = displayName,
            mimeType = resolvedMime,
            sizeBytes = sizeBytes
        )
    }

    fun validateUri(context: Context, uri: Uri, documentLabel: String): String? {
        val meta = inspect(context, uri)
        return Validators.validateDocumentImage(
            mimeType = meta.mimeType,
            sizeBytes = meta.sizeBytes,
            documentLabel = documentLabel
        )
    }

    private fun inferMimeFromFileName(fileName: String?): String? {
        val lower = fileName?.trim()?.lowercase() ?: return null
        return when {
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".png") -> "image/png"
            else -> null
        }
    }
}
