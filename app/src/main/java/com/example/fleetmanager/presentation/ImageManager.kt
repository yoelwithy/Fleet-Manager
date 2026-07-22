package com.example.fleetmanager.presentation
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ImageManager {
    // Guarda un Bitmap desde la cámara en el almacenamiento interno de la App
    fun saveImageFromUri(context: Context, uri: Uri): String {
        val fileName = "vehiculo_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output) // Esto copia los bytes originales, calidad 100%
            }
        }
        return file.absolutePath
    }
    // Para obtener la imagen guardada y mostrarla después
    fun loadBitmapFromPath(path: String): File? {
        val file = File(path)
        return if (file.exists()) file else null
    }
    // Para mejorar la imagen
    fun getTmpFileUri(context: Context): Uri {
        val tmpFile = File.createTempFile("temp_image_high_res", ".jpg", context.cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", tmpFile)
    }
}