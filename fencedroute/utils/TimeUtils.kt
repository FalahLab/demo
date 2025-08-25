package com.falahlab.fencedroute.utils

import android.text.format.DateUtils

fun getRelativeTime(timestampMillis: Long): String {
    return DateUtils.getRelativeTimeSpanString(
        timestampMillis,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_RELATIVE
    ).toString()
}
