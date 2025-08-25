package com.falahlab.fencedroute.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

fun Context.fixImageOrientation(uri: Uri): Bitmap? {
    val inputStream = contentResolver.openInputStream(uri) ?: return null
    val exif = ExifInterface(inputStream)

    val rotation = when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }

    val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(uri))
    return if (rotation != 0 && bitmap != null) {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } else {
        bitmap
    }
}


fun createBitmapFromText(context: Context, text: String, bgColor: Int, fontSizeSp: Float): Bitmap {
    Log.d("BannerBitmap", "Creating TextView with fontSizeSp=$fontSizeSp")
    val textView = TextView(context).apply {
        this.text = text
        this.setTextColor(Color.BLACK)
        this.textSize = fontSizeSp
        this.setPadding(24, 24, 24, 24)
        this.setBackgroundColor(bgColor)
        this.setTypeface(typeface, Typeface.BOLD)
        this.gravity = Gravity.CENTER
        this.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    val spec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.AT_MOST)
    textView.measure(spec, spec)
    textView.layout(0, 0, textView.measuredWidth, textView.measuredHeight)

    val width = textView.measuredWidth
    val height = textView.measuredHeight

    Log.d("BannerBitmap", "Measured TextView: width=$width, height=$height")

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    textView.draw(canvas)

    Log.d("BannerBitmap", "Bitmap drawn successfully")

    return bitmap
}



 fun saveBitmapToDownloads(context: Context, bitmap: Bitmap) {
    try {
        val filename = "banner_${System.currentTimeMillis()}.jpg"
        val fos = context.openFileOutput(filename, Context.MODE_PRIVATE)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
        fos.close()

        Toast.makeText(context, "Banner saved as $filename", Toast.LENGTH_SHORT).show()
        Log.d("BannerBitmap", "Banner image saved as: $filename")
    } catch (e: Exception) {
        Log.e("BannerBitmap", "Failed to save bitmap", e)
        Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
    }
}
