package com.ltl.myscreen.ui.listener

import android.view.View
import com.ltl.myscreen.model.Video
import java.io.File

interface SavedViewAdapterListener {
    fun onVideoClicked(model: Video, pos: Int)
}