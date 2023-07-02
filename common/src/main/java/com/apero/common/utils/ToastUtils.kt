package com.apero.common.utils

import android.content.Context
import android.widget.Toast

object ToastUtils {
    private var toast: Toast? = null

    fun show(context: Context, resStringId: Int, isLongToast: Boolean = false) {
        toast?.cancel()
        toast = Toast.makeText(
            context,
            resStringId,
            if (isLongToast) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        )
        toast!!.show()
    }

    fun show(context: Context, content: String, isLongToast: Boolean = false) {
        toast?.cancel()
        toast = Toast.makeText(
            context,
            content,
            if (isLongToast) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        )
        toast!!.show()
    }
}