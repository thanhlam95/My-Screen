package com.apero.androidreader.utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.apero.androidreader.R;
import com.apero.androidreader.listener.InputDialogOnClickListener;

import java.io.File;

public class ReaderUtils {
    public static final String FILE_PDF = "pdf";
    public static final String FILE_DOC = "doc";
    public static final String FILE_EXCEL = "excel";
    public static final String FILE_PPT = "ppt";
    public static final String FILE_TXT = "txt";
    public static final String FILE_NONE = "none";
    public static final String FILE_ALL = "all";

    public static String getFileFormat(String path) {
        File file = new File(path);
        String fileName = file.getName();
        if (fileName.endsWith(".txt")) {
            return FILE_TXT;
        } else if (fileName.endsWith(".pdf")) {
            return FILE_PDF;
        } else if (fileName.endsWith(".doc")
                || fileName.endsWith(".docx")
        ) {
            return FILE_DOC;
        } else if (fileName.endsWith(".xls")
                || fileName.endsWith(".xlsx")
                || fileName.endsWith(".xlsm")
        ) {
            return FILE_EXCEL;
        } else if (fileName.endsWith(".ppt")
                || fileName.endsWith(".pptx")
        ) {
            return FILE_PPT;
        } else {
            return FILE_NONE;
        }
    }

    public static void showInputTextDialog(
            Activity activity,
            String toast,
            String title,
            String textContent,
            int inputType,
            InputDialogOnClickListener onClickListener
    ) {
        if (!TextUtils.isEmpty(toast)) {
            Toast.makeText(activity, toast, Toast.LENGTH_SHORT).show();
        }
        AlertDialog.Builder inputDialog =
                createInputDialog(activity, title, textContent, onClickListener, inputType);
        inputDialog.show();
    }

    private static AlertDialog.Builder createInputDialog(
            Activity activity,
            String title,
            String textContent,
            InputDialogOnClickListener onInputDialogListener,
            int inputType
    ) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity).setTitle(title);
        View dialog = activity.getLayoutInflater().inflate(R.layout.view_dialog_input_pass, null);
        dialog.requestFocus();
        EditText editText = dialog.findViewById(R.id.edt_input);
        editText.setInputType(inputType);
        editText.setText(textContent);
        builder.setView(dialog);

        // Set up the buttons
        builder.setPositiveButton(R.string.ok, (dialog1, which) -> {
        });
        builder.setPositiveButton(activity.getString(R.string.ok), (dialog12, which) -> {
            Utils.hideKeyBoard(activity, editText);
            dialog12.dismiss();
            onInputDialogListener.onOKButtonOnClick(editText.getText().toString());
        });
        builder.setNegativeButton(activity.getString(R.string.cancel), (dialog13, which) -> {
            Utils.hideKeyBoard(activity, editText);
            dialog13.dismiss();
            onInputDialogListener.onCancelButtonOnClick();
        });
        return builder;
    }
}
