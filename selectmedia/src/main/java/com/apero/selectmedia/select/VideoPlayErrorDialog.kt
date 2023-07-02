package com.apero.selectmedia.select

import android.app.Dialog
import android.content.Context
import android.view.Window
import com.apero.selectmedia.R
import com.apero.selectmedia.databinding.DialogVideoPlayerErrorBinding

class VideoPlayErrorDialog(
    context: Context,
    onNextVideo: () -> Unit,
    onCancel: () -> Unit
) : Dialog(context, R.style.CustomDialog) {
    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        val binding = DialogVideoPlayerErrorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setCancelable(false)
        binding.btnCancel.setOnClickListener {
            onCancel()
            dismiss()
        }

        binding.btnNextVideo.setOnClickListener {
            onNextVideo()
            dismiss()
        }
    }
}