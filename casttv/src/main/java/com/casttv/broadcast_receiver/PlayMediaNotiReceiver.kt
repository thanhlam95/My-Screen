package com.casttv.broadcast_receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.casttv.service.ForegroundService

class PlayMediaNotiReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.getIntExtra("play_media_receiver", 0)
        val intentService = Intent(context, ForegroundService::class.java)
        intentService.putExtra("action_service", action)
        context?.startService(intentService)
    }
}