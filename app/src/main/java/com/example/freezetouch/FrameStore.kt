package com.example.freezetouch

import android.graphics.Bitmap

object FrameStore {
    @Volatile var frozenFrame: Bitmap? = null
    @Volatile var frozen: Boolean = false
}
