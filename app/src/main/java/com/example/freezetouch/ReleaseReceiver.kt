package com.example.freezetouch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReleaseReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        FrameStore.frozen = false
        FrameStore.frozenFrame = null
    }
}
