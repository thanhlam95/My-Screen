package com.casttv.broadcast_receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import com.casttv.service.ForegroundService

import com.casttv.modle.TypeModel

class PlayMediaAppReceiver : BroadcastReceiver() {
    private var typeModel: TypeModel? = null
    private var isPlaying = false
    override fun onReceive(context: Context?, intent: Intent?) {
        typeModel = intent?.getParcelableExtra("typeModel")
        isPlaying = intent?.getBooleanExtra("isPlaying", false) == true
        when (intent?.getIntExtra("action", 0)) {
            ForegroundService.ACTION_PLAY -> {
                //img_play_or_pause.setImageResource(R.drawable.ic_pause_cast_photo)
            }
            ForegroundService.ACTION_PAUSE -> {
                //img_play_or_pause.setImageResource(R.drawable.ic_play_cast_photo)
            }
            ForegroundService.ACTION_STOP -> {
                //rl_play_service.visibility = View.GONE
            }
            ForegroundService.ACTION_START -> {
                //MainActivity.rl.visibility = View.VISIBLE
                /*rl_play_service.visibility = View.VISIBLE
                if (isPlaying) {
                    mDataBinding.imgPlayOrPause.tap {
                        img_play_or_pause.setImageResource(R.drawable.ic_pause_cast_photo)
                        sendActionToService(ForegroundService.ACTION_PAUSE)
                    }
                } else if (!isPlaying) {
                    mDataBinding.imgPlayOrPause.tap {
                        img_play_or_pause.setImageResource(R.drawable.ic_play_cast_photo)
                        sendActionToService(ForegroundService.ACTION_PLAY)
                    }
                }
                mDataBinding.imgStop.tap {
                    sendActionToService(ForegroundService.ACTION_STOP)
                }*/
            }
        }
    }
}