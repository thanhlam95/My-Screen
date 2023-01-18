package com.ltl.myscreen.ui.viewmodel;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.ltl.myscreen.model.FilePdf;
import com.ltl.myscreen.provider.PdfFileProvider;
import com.ltl.myscreen.ui.base.BaseViewModel;

import java.util.List;

public class LoadFilesViewModel extends BaseViewModel {
    private PdfFileProvider pdfFileProvider = PdfFileProvider.getInstance();

    public LiveData<List<FilePdf>> getPdfFileListLiveData() {
        return pdfFileProvider.getPdfFileListLiveData();
    }
    public LiveData<List<FilePdf>> getAllFileListLiveData() {
        return pdfFileProvider.getAllFileListLiveData();
    }

    public void loadAllPdfFiles(Context context, int type) {
        pdfFileProvider.loadAllPdfFiles(context,type);
    }
}
