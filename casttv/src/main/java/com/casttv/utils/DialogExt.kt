package com.casttv.utils

import android.app.Dialog
import android.content.res.Resources
import android.util.Log
import android.view.View
import android.view.ViewGroup
import com.casttv.R
import com.google.android.material.bottomsheet.BottomSheetDialog
fun Dialog.setTransparentBackground() {
    if (this is BottomSheetDialog) {
        val bottomSheet = findViewById<View?>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.setBackgroundResource(android.R.color.transparent)
    } else {
        window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
}

fun Dialog.setDefaultLayoutParams() {
    val widthDialog = Resources.getSystem().displayMetrics.widthPixels * 0.9f
    val heightDialog = ViewGroup.LayoutParams.WRAP_CONTENT
    window?.setLayout( widthDialog.toInt(), heightDialog)
}

fun Dialog.showWithTransparentBackground() {
    setTransparentBackground()
    show()
    setDefaultLayoutParams()
}