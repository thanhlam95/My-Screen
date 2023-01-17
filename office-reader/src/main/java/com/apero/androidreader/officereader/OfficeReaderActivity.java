package com.apero.androidreader.officereader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.apero.androidreader.R;
import com.apero.androidreader.constant.MainConstant;
import com.apero.androidreader.databinding.ActivityOfficeReaderBinding;

public class OfficeReaderActivity extends AppCompatActivity {
    private ActivityOfficeReaderBinding binding;
    private String filePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOfficeReaderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        filePath = getIntent().getStringExtra(MainConstant.INTENT_FILED_FILE_PATH);
        if (filePath == null || filePath.trim().length() == 0) {
            Toast.makeText(this, R.string.text_msg_pdf_uri_null, Toast.LENGTH_SHORT).show();
        } else {
            //binding.officeView.onOpenFile(filePath);
        }
        setupToolbar();
    }

    private void setupToolbar() {
        /*Toolbar toolbar = binding.officeView.getToolbar();
        toolbar.setNavigationOnClickListener(v -> onBackPressed());*/
    }
}