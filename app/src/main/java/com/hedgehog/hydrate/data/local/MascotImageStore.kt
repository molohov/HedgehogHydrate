package com.hedgehog.hydrate.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MascotImageStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val mascotDir: File
        get() = File(context.filesDir, "mascot").also { it.mkdirs() }

    private val customFile: File
        get() = File(mascotDir, CUSTOM_FILENAME)

    fun absolutePathIfExists(): String? {
        return customFile.takeIf { it.exists() }?.absolutePath
    }

    suspend fun saveFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bitmap = BitmapFactory.decodeStream(input)
                ?: error("Could not decode image")
            val scaled = scaleDown(bitmap, MAX_DIMENSION)
            FileOutputStream(customFile).use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
            if (scaled !== bitmap) scaled.recycle()
            bitmap.recycle()
        } ?: error("Could not open image")
        customFile.absolutePath
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        if (customFile.exists()) {
            customFile.delete()
        }
    }

    private fun scaleDown(source: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(source.width, source.height)
        if (largest <= maxDimension) return source
        val scale = maxDimension.toFloat() / largest.toFloat()
        val width = (source.width * scale).toInt().coerceAtLeast(1)
        val height = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    companion object {
        private const val CUSTOM_FILENAME = "custom_hedgehog.jpg"
        private const val MAX_DIMENSION = 1024
    }
}
