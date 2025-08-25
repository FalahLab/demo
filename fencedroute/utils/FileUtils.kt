package com.falahlab.fencedroute.utils

import android.content.Context
import android.net.Uri

fun isUriAccessible(context: Context, uri: Uri): Boolean {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        inputStream?.close()
        true
    } catch (e: Exception) {
        false
    }
}