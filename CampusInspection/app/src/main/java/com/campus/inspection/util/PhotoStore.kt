package com.campus.inspection.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.util.UUID

object PhotoStore {

    fun createCameraFile(context: Context): File {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        return File(dir, "photo_${System.currentTimeMillis()}.jpg")
    }

    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun importPhoto(context: Context, sourcePath: String): String {
        val source = File(sourcePath)
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val extension = source.extension.ifEmpty { "jpg" }
        val target = File(dir, "${UUID.randomUUID()}.$extension")
        source.copyTo(target, overwrite = true)
        return target.absolutePath
    }

    fun importUri(context: Context, uri: Uri): String {
        val dir = File(context.cacheDir, "picked").apply { mkdirs() }
        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(context.contentResolver.getType(uri))
            ?: "jpg"
        val target = File(dir, "pick_${System.currentTimeMillis()}.$extension")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        return target.absolutePath
    }

    fun decode(path: String, maxSize: Int = 900): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)
        var sample = 1
        while (options.outWidth / sample > maxSize || options.outHeight / sample > maxSize) {
            sample *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, decodeOptions)
    }

    fun decodePaths(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) add(array.getString(i))
            }
        }.getOrDefault(emptyList())
    }

    fun deleteQuietly(path: String) {
        runCatching { File(path).delete() }
    }
}
