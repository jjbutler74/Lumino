package com.lumino.app.ui.gratitude

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.lumino.app.data.db.GratitudeEntryEntity
import java.io.File

fun shareGratitudeCsv(context: Context, entries: List<GratitudeEntryEntity>) {
    val csv = buildString {
        appendLine("date,text")
        entries.forEach { entry ->
            // RFC 4180: wrap in quotes and escape internal quotes by doubling them.
            appendLine("${entry.date},\"${entry.text.replace("\"", "\"\"")}\"")
        }
    }

    val file = File(context.cacheDir, "gratitude_export.csv")
    file.writeText(csv, Charsets.UTF_8)

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Export gratitude journal"))
}
