package com.example.mysmallworld.model

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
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

@RequiresApi(Build.VERSION_CODES.O)
fun getNowTime(): String {
    val current = LocalDateTime.now()

    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
    return current.format(formatter)
}
