package com.casttv.cast_video_audio

import com.casttv.base.BaseViewModel
import java.util.concurrent.TimeUnit

class CastVideoAudioViewModel : BaseViewModel() {
    //
     fun convertFormat(duration: Int): String{
        return String.format("%02d:%02d",
            TimeUnit.MILLISECONDS.toMinutes(duration.toLong()),
            TimeUnit.MILLISECONDS.toSeconds(duration.toLong())
                - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong())))
    }
    //
}