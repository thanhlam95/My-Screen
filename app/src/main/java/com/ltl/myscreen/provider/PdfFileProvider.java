package com.ltl.myscreen.provider;


import static io.reactivex.rxjava3.schedulers.Schedulers.newThread;

import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


import com.ltl.myscreen.model.FilePdf;
import com.ltl.myscreen.utils.FileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;

public class PdfFileProvider {
    private static final String TAG = "PdfFileProvider";
    private static volatile PdfFileProvider INSTANCE;
    private final MutableLiveData<List<FilePdf>> pdfFileListLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<FilePdf>> allFileListLiveData = new MutableLiveData<>(new ArrayList<>());
    private List<FilePdf> filePdfs = new ArrayList<>();
    private List<FilePdf> allFile = new ArrayList<>();

    public LiveData<List<FilePdf>> getPdfFileListLiveData() {
        Log.d(TAG, "getPdfFileListLiveData: " + pdfFileListLiveData.getValue().size());
        return pdfFileListLiveData;
    }
    public LiveData<List<FilePdf>> getAllFileListLiveData() {
        Log.d(TAG, "getAllFileListLiveData: " + allFileListLiveData.getValue().size());
        return allFileListLiveData;
    }

    private PdfFileProvider() {
    }

    public static synchronized PdfFileProvider getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new PdfFileProvider();
        }
        return INSTANCE;
    }

    public void loadAllPdfFiles() {
        Log.d(TAG, "loadAllPdfFiles");
        filePdfs.clear();
        Disposable disposable = Observable.fromCallable(() -> {
            try {
                walkDir(Environment.getExternalStorageDirectory());
            } finally {
                Objects.requireNonNull(allFileListLiveData.getValue()).clear();
                Objects.requireNonNull(pdfFileListLiveData.getValue()).clear();
                pdfFileListLiveData.getValue().addAll(filePdfs);
                pdfFileListLiveData.postValue(pdfFileListLiveData.getValue());
                allFileListLiveData.getValue().addAll(allFile);
                allFileListLiveData.postValue(allFileListLiveData.getValue());
            }
            return true;
        }).subscribeOn(newThread())
                .subscribe(res -> Log.d(TAG, "loadAllPdfFiles: " + res),
                        Throwable::printStackTrace);
    }

    private void walkDir(File dir) {
        File[] listFile = dir.listFiles();
        if (listFile != null) {
            for (int i = 0; i < listFile.length; i++) {
                if (listFile[i].isDirectory()) {
                    walkDir(listFile[i]);
                } else {
                    String filename = listFile[i].getName();
                    if (filename == null) {
                        continue;
                    }
                    if (filename.endsWith(".pdf") || filename.endsWith(".PDF")) {
//                        pdfFileListLiveData.getValue().add(new FilePdf(listFile[i].getName(), listFile[i].getAbsolutePath()));
                        File file = listFile[i];
                        filePdfs.add(new FilePdf(file.getName(), file.getAbsolutePath(),  file.lastModified() , Uri.fromFile(file)));
                    }
                    if (FileUtils.INSTANCE.isDocumentFile(filename)){
                        File file = listFile[i];
                        Log.e(TAG, "walkDir: " + file.getAbsolutePath() );
                        allFile.add(new FilePdf(file.getName(), file.getAbsolutePath(), file.lastModified()  , Uri.fromFile(file)));
                    }
                }
            }

        }
    }
    private void walkDirAllFile(File dir) {
        File[] listFile = dir.listFiles();
        if (listFile != null) {
            for (int i = 0; i < listFile.length; i++) {
                if (listFile[i].isDirectory()) {
                    walkDir(listFile[i]);
                } else {
                    String filename = listFile[i].getName();
                    if (filename == null) {
                        continue;
                    }
                    if (filename.endsWith(".pdf") || filename.endsWith(".PDF")) {
                        File file = listFile[i];
                        filePdfs.add(new FilePdf(file.getName(), file.getAbsolutePath(), (int) (file.lastModified() / 1000), Uri.fromFile(file)));
                    }
                }
            }

        }
    }

}
