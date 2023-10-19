package com.casttv.base

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

interface ActivityView {
    fun requestPermission()

    fun showToast(message : Int, isLong: Boolean = false)
    fun showToast(message : String, isLong : Boolean = false)

    fun addFragment(container : Int, fragment : Fragment, tag : String, bundle: Bundle)
    fun findFragmentByTag(tag : String) : Fragment?

    fun goToActivity(activityOld : Activity,
                     intent : Intent,
                     isFinish : Boolean = false,
                     typeAnimationHorizontal : Boolean = true)
    fun overridePendingSlideFromLeftToRight()
    fun overridePendingSlideFromRightToLeft()

    fun hideSoftKeyBoard(view : View?)
    fun hideSoftKeyBoard()

    fun showAlertPopup(title : String, message: String,
                       positiveButton : String, negativeButton : String,
                       positiveCallback : () -> Unit,
                       negativeCallback : () -> Unit)

    fun showAlertPopup(title : Int, message: Int,
                       positiveButton : Int, negativeButton : Int,
                       positiveCallback : () -> Unit,
                       negativeCallback : () -> Unit)

    fun showInputPopup(title : String? = null, inputHint: String? = null, prefix : String? = null,
                       positiveButton : String, negativeButton : String,
                       positiveCallback : () -> Unit,
                       negativeCallback : () -> Unit)

    fun showInputPopup(title : Int? = null, inputHint: Int? = null, prefix: Int? = null,
                       positiveButton : Int, negativeButton : Int,
                       positiveCallback : () -> Unit,
                       negativeCallback : () -> Unit)
}