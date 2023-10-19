package com.casttv.utils

import android.app.Activity
import android.app.Dialog
import android.view.View
import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.casttv.R
import com.casttv.databinding.DialogConnectingDeviceBinding
import com.casttv.databinding.LayoutDialogConnectStatusBinding
import com.casttv.databinding.LayoutInformationDialogBinding


object DialogUtils {

    const val STATUS_CONNECT_SUCCESS = 1
    const val STATUS_CONNECT_ERROR = 2
    const val STATUS_NO_INTERNET = 3

    fun showInformationDialog(
        activity: Activity,
        title: String,
        content: String,
        @DrawableRes imageResource: Int? = null,
        isShowLotti: Boolean = false,
        confirm: String = activity.getString(R.string.ok),
        onConfirmClick: (() -> Unit)? = null,
    ): Dialog {
        val dialog = Dialog(activity)
        val binding: LayoutInformationDialogBinding =
            LayoutInformationDialogBinding.inflate(activity.layoutInflater)
        dialog.setContentView(binding.root)

        if (imageResource != null) {
            binding.ctlIcon.toVisible()
            binding.imgInformation.apply {
                toVisible()
                setImageResource(imageResource)
            }
            if (isShowLotti) {
                binding.lottieLoading.toVisible()
            } else {
                binding.lottieLoading.toGone()
            }
        }

        binding.apply {
            txtTitle.text = title
            txtContent.text = content
        }

        binding.txtConfirm.apply {
            text = confirm
            setOnClickListener {
                dialog.dismiss()
                onConfirmClick?.invoke()
            }
        }
        dialog.setCancelable(false)
        dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, activity) }
        dialog.showWithTransparentBackground()
        return dialog
    }

//    fun showConfirmDialog(
//        activity: Activity,
//        description: String,
//        content: String,
//        negative: String = activity.getString(R.string.cancel),
//        onNegativeClick: (() -> Unit)? = null,
//        positive: String = activity.getString(R.string.disconnect),
//        onPositive: (() -> Unit)? = null
//    ) {
//        val dialog = Dialog(activity)
//        val binding: LayoutConfirmDialogBinding =
//            LayoutConfirmDialogBinding.inflate(activity.layoutInflater)
//
//        dialog.setContentView(binding.root)
//
//        binding.apply {
//            txtContent.text = content
//            txtDescription.text = description
//            txtPositive.text = positive
//            txtPositive.setOnClickListener {
//                dialog.dismiss()
//                onPositive?.invoke()
//            }
//            txtNegative.text = negative
//            txtNegative.setOnClickListener {
//                dialog.dismiss()
//                onNegativeClick?.invoke()
//            }
//        }
//        dialog.showWithTransparentBackground()
//    }
//
//    fun showInputDialog(
//        activity: Activity,
//        title: String,
//        hintText: String,
//        content: String = "",
//        description: String? = null,
//        onAfterTextChanged: ((String) -> Unit)? = null,
//        checkInputFormat: ((String) -> Boolean)? = null,
//        submitText: String = activity.getString(R.string.ok),
//        onSubmit: ((String) -> Unit)? = null,
//        cancelText: String = activity.getString(R.string.cancel),
//        onCancel: (() -> Unit)? = null,
//        inputType: InputTypeEdittext? = null
//    ) {
//        val dialog = Dialog(activity)
//        val binding = LayoutInputDialogReskinBinding.inflate(activity.layoutInflater)
//        dialog.setContentView(binding.root)
//        var textInput = ""
//        binding.apply {
//            txtTitle.text = title
//            if (content.isNotEmpty()) {
//                edtInput.setText(content)
//            }
//            txtDescription.isVisible = !description.isNullOrEmpty()
//            txtDescription.text = description
//            edtInput.hint = hintText
//            inputType?.apply {
//                this.length?.let { edtInput.filters = arrayOf<InputFilter>(LengthFilter(it)) }
//                this.type?.let { edtInput.inputType = it }
//                this.digits.let {
//                    if (it.isNotEmpty()) edtInput.keyListener = DigitsKeyListener.getInstance(it)
//                }
//            }
//            edtInput.doAfterTextChanged { text ->
//                textInput = text.toString()
//                onAfterTextChanged?.invoke(textInput)
//                // check input format
//                checkInputFormat?.let {
//                    if (!checkInputFormat(textInput)) {
//                        txtError.toVisible()
//                    } else if (txtError.isVisible) {
//                        txtError.toGone()
//                    }
//                }
//            }
//            edtInput.requestFocus()
//            dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
//
//
//            txtPositive.text = submitText
//            txtPositive.setOnClickListener {
//                // check input format before submit
//                if (checkInputFormat != null && !checkInputFormat(textInput)) {
//                    return@setOnClickListener
//                }
//                dialog.dismiss()
//                onSubmit?.invoke(textInput)
//            }
//
//            txtNegative.text = cancelText
//            txtNegative.setOnClickListener {
//                dialog.dismiss()
//                onCancel?.invoke()
//            }
//        }
//        dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, activity) }
//        dialog.showWithTransparentBackground()
//    }
//
//    fun showWaitForAllowConnectTVDialog(
//        activity: Activity,
//        onConfirmClick: (() -> Unit)? = null,
//    ) {
//        val dialog = Dialog(activity)
//        val binding: LayoutInformationDialogBinding =
//            LayoutInformationDialogBinding.inflate(activity.layoutInflater)
//        dialog.setContentView(binding.root)
//
//        binding.apply {
//            flLottieConnect.toVisible()
//            txtTitle.text = activity.getString(R.string.wait_for_allowance)
//            txtContent.text = activity.getString(R.string.allow_connect_TV)
//            txtConfirm.setOnClickListener {
//                dialog.dismiss()
//                onConfirmClick?.invoke()
//            }
//        }
//        dialog.showWithTransparentBackground()
//    }
//
//    fun showVoiceDialog(
//        activity: Activity,
//        voiceStatus: LiveData<VoiceStatus>,
//        onTryAgain: () -> Unit,
//    ) {
//        val dialog = Dialog(activity)
//        val binding = LayoutVoiceDialogBinding.inflate(activity.layoutInflater)
//        dialog.setContentView(binding.root)
//        binding.txtTryAgain.setOnClickListener {
//            onTryAgain()
//        }
//
//        val observerVoiceStatusChange = Observer<VoiceStatus> {
//            when (it) {
//                VoiceStatus.PREPARE -> {
//                    binding.rlPrepareGroup.toVisible()
//                    binding.rlListeningGroup.toGone()
//                    binding.rlErrorGroup.toGone()
//                }
//
//                VoiceStatus.LISTENING -> {
//                    binding.rlPrepareGroup.toGone()
//                    binding.rlListeningGroup.toVisible()
//                    binding.rlErrorGroup.toGone()
//                }
//
//                VoiceStatus.ERROR -> {
//                    binding.rlPrepareGroup.toGone()
//                    binding.rlListeningGroup.toGone()
//                    binding.rlErrorGroup.toVisible()
//                }
//            }
//        }
//        // only observer when dialog show
//        voiceStatus.observeForever(observerVoiceStatusChange)
//
//        dialog.setOnDismissListener {
//            voiceStatus.removeObserver(observerVoiceStatusChange)
//        }
//
//        dialog.showWithTransparentBackground()
//    }
//
//    fun showItemMoreInforPopupWindow(
//        anchor: View,
//        isConnected: Boolean,
//        onItemClick: (Int) -> Unit
//    ) {
//        val binding = LayoutPopupMoreItemBinding.inflate(LayoutInflater.from(anchor.context))
//        val width = Resources.getSystem().displayMetrics.widthPixels * 0.45f
//        val height = ViewGroup.LayoutParams.WRAP_CONTENT
//        val popupWindow = PopupWindow(binding.root, width.toInt(), height, true)
//        if (isConnected) {
//            binding.txtDelete.isEnabled = false
//            binding.txtDelete.setTextColor(ContextCompat.getColor(anchor.context, R.color.grey_7F))
//        }
//        binding.onItemClick = View.OnClickListener {
//            popupWindow.dismiss()
//            onItemClick(it.id)
//        }
//        popupWindow.showAsDropDown(anchor, -anchor.width / 2, 0, Gravity.END)
//    }
//
    fun showStatusDialog(
    activity: Activity,
    status: Int,
    content: String,
    onConfirmClick: (() -> kotlin.Unit)? = null,
    onRetryClick: (() -> kotlin.Unit)? = null
    ): Dialog {
        val dialog = Dialog(activity)
        val binding: LayoutDialogConnectStatusBinding =
            LayoutDialogConnectStatusBinding.inflate(activity.layoutInflater)
        dialog.setContentView(binding.root)
        binding.txtOk.setOnClickListener {
            onConfirmClick?.invoke()
            dialog.dismiss()
        }
        when (status) {
            STATUS_CONNECT_SUCCESS -> {
                binding.txtTitle.text = activity.getString(R.string.successfully)
                binding.txtContent.text = content
                binding.imgStatus.setImageResource(R.drawable.ic_connect_success)
            }

            STATUS_CONNECT_ERROR, STATUS_NO_INTERNET -> {
                binding.txtTitle.text = if (status == STATUS_CONNECT_ERROR) {
                    binding.txtContent.text = content
                    activity.getString(R.string.connect_error)
                } else {
                    binding.txtContent.text = activity.getString(R.string.connect_again)
                    activity.getString(R.string.no_internet_connection)
                }
                binding.imgStatus.setImageResource(R.drawable.ic_connect_error)
                binding.txtOk.visibility = View.GONE
                binding.llRetry.visibility = View.VISIBLE
                binding.txtRetry.setOnClickListener {
                    onRetryClick?.invoke()
                    dialog.dismiss()
                }
                binding.txtCancel.setOnClickListener {
                    onConfirmClick?.invoke()
                    dialog.dismiss()
                }
            }
        }
        dialog.setCancelable(false)
        dialog.showWithTransparentBackground()
        dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, activity) }
        return dialog
    }

    fun createDialogConnecting(activity: Activity, onCancel: (() -> kotlin.Unit?)? = null): Dialog {
        val dialog = Dialog(activity)
        val binding: DialogConnectingDeviceBinding =
            DialogConnectingDeviceBinding.inflate(activity.layoutInflater)
        binding.txtCancel.setOnClickListener {
            onCancel?.invoke()
            dialog.dismiss()
        }
        dialog.setContentView(binding.root)
        dialog.setTransparentBackground()
        dialog.setDefaultLayoutParams()
        dialog.setCancelable(false)
        dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, activity) }
        return dialog
    }
//
//    fun showNoInternetDialog(
//        activity: Activity,
//        onRetryClick: () -> Unit,
//        onCancelClick: () -> Unit,
//    ): Dialog {
//        val dialog = Dialog(activity)
//        val binding: LayoutNoInternetDialogBinding =
//            LayoutNoInternetDialogBinding.inflate(activity.layoutInflater)
//        dialog.setContentView(binding.root)
//
//        binding.txtRetry.setOnClickListener {
//            dialog.dismiss()
//            onRetryClick()
//        }
//
//        binding.txtCancel.setOnClickListener {
//            dialog.dismiss()
//            onCancelClick()
//        }
//
//        dialog.setCancelable(false)
//        dialog.showWithTransparentBackground()
//        return dialog
//    }
//
//    fun showNewInformationDialog(
//        activity: Activity,
//        onNegativeClick: () -> Unit,
//        onPositive: () -> Unit,
//        title: String? = null,
//        description: String? = null,
//        positive: String? = null,
//        negative: String? = null,
//    ): Dialog {
//        val dialog = Dialog(activity)
//        val binding: LayoutNewInformationDialogBinding =
//            LayoutNewInformationDialogBinding.inflate(activity.layoutInflater)
//        dialog.setContentView(binding.root)
//        binding.apply {
//            title?.let { txtTitle.text = it }
//            description?.let { txtDescription.text = it }
//            positive?.let { txtPositive.text = it }
//            negative?.let { txtPositive.text = it }
//            txtPositive.setOnClickListener {
//                dialog.dismiss()
//                onPositive()
//            }
//            txtNegative.setOnClickListener {
//                dialog.dismiss()
//                onNegativeClick()
//            }
//        }
//
//        dialog.setCancelable(false)
//        dialog.showWithTransparentBackground()
//        return dialog
//    }
}
