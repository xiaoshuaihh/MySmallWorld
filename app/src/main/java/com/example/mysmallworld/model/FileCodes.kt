package com.example.mysmallworld.model

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

fun bitmapToFile(bitmap: Bitmap, context: Context): File? {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val filesDir: File = context.filesDir
    val imageFile = File(filesDir, "temp_file_ $timeStamp.jpg")
    val os: OutputStream
    return try {
        os = FileOutputStream(imageFile)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os)
        os.flush()
        os.close()
        Log.i("====","imageFile: $imageFile")
        imageFile
    } catch (e: java.lang.Exception) {
        Log.e("ERROR", "Error writing bitmap", e)
        imageFile
    }
}
