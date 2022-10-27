package com.ltl.myscreen.ui.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.ltl.myscreen.R
import com.ltl.myscreen.ui.viewmodel.VideoViewModel
import com.ltl.myscreen.utils.observe

class ListVideoActivity : AppCompatActivity() {
    private val viewModel = VideoViewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_video)
        observe(viewModel.listVideoLiveData) { videoList ->
            Log.e("TAG", "onCreate: ${videoList.size}")
        }
        viewModel.queryAllSavedRecordVideo(this)
    }
}