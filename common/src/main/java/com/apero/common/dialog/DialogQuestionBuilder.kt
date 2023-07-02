package com.apero.common.dialog

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.Window
import com.apero.common.R
import com.apero.common.databinding.DialogQuestionBinding

class DialogQuestionBuilder(val context: Context) {
    private val dialog: Dialog = Dialog(context, R.style.QuestionDialog)
    private val binding: DialogQuestionBinding
    private var onPositiveClick: () -> Unit = {}
    private var onNegativeClick: () -> Unit = {}

    init {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogQuestionBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.setCancelable(false)
        binding.btnNegative.setOnClickListener {
            onNegativeClick()
            dialog.dismiss()
        }

        binding.btnPositive.setOnClickListener {
            onPositiveClick()
            dialog.dismiss()
        }
    }

    fun setTitle(title: String): DialogQuestionBuilder {
        binding.tvQuestion.text = title
        return this
    }

    fun setTitle(title: Int): DialogQuestionBuilder {
        binding.tvQuestion.text = context.getString(title)
        return this
    }

    fun setPositiveButton(buttonName: Int, onPositiveClick: () -> Unit): DialogQuestionBuilder {
        binding.btnPositive.text = context.getString(buttonName)
        this.onPositiveClick = onPositiveClick
        return this
    }

    fun setPositiveButton(buttonName: String, onPositiveClick: () -> Unit): DialogQuestionBuilder {
        binding.btnPositive.text = buttonName
        this.onPositiveClick = onPositiveClick
        return this
    }

    fun setNegativeButton(buttonName: Int, onNegativeClick: () -> Unit): DialogQuestionBuilder {
        binding.btnNegative.text = context.getString(buttonName)
        this.onNegativeClick = onNegativeClick
        return this
    }

    fun setNegativeButton(buttonName: String, onNegativeClick: () -> Unit): DialogQuestionBuilder {
        binding.btnNegative.text = buttonName
        this.onNegativeClick = onNegativeClick
        return this
    }

    fun setNegativeButton(buttonName: Int): DialogQuestionBuilder {
        binding.btnNegative.text = context.getString(buttonName)
        return this
    }

    fun setNegativeButton(buttonName: String): DialogQuestionBuilder {
        binding.btnNegative.text = buttonName
        return this
    }

    fun build(): Dialog {
        return dialog
    }
}