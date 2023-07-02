package com.apero.common.dialog

import android.app.Dialog
import android.content.Context
import android.view.Window
import com.apero.common.R
import com.apero.common.databinding.DialogLoadingFullScreenBinding

class LoadingDialog(
    context: Context,
    textLoading: String,
    theme: Int = R.style.Theme_Dialog_FullScreen
) : Dialog(context, theme) {
    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        val binding = DialogLoadingFullScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.txtLoading.text = textLoading
    }
}