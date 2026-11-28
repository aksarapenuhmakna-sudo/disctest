package com.example.disctest.pdf

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.disctest.R
import com.example.disctest.data.DiscResult
import com.example.disctest.data.Participant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    /** Membuat PDF dan menyimpannya ke folder Download (MediaStore, tanpa izin tambahan). */
    fun saveToDownloads(context: Context, participant: Participant, result: DiscResult): Uri {
        val resolver = context.contentResolver
        val safeName = participant.name.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifEmpty { "Peserta" }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val fileName = "Hasil_DISC_${safeName}_$stamp.pdf"

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Tidak dapat membuat file di folder Download")
        try {
            resolver.openOutputStream(uri)?.use { out ->
                val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_disc)
                PdfReport(participant, result, logo).write(out)
            } ?: error("Tidak dapat menulis file")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return uri
    }

    fun open(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi pembaca PDF. File ada di folder Download.", Toast.LENGTH_LONG).show()
        }
    }

    fun share(context: Context, uri: Uri) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Hasil Tes Kepribadian D.I.S.C")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Bagikan hasil tes").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
