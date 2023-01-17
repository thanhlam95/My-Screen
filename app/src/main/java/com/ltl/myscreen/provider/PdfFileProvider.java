package com.ltl.myscreen.provider;


import static io.reactivex.rxjava3.schedulers.Schedulers.newThread;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.MimeTypeMap;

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

    public void loadAllPdfFiles(Context context) {
        Log.d(TAG, "loadAllPdfFiles" + getExternalPDFFileList(context).size());
        filePdfs.clear();
        Disposable disposable = Observable.fromCallable(() -> {
            try {
                getExternalPDFFileList(context);
//                walkDir(Environment.getExternalStorageDirectory());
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

    private ArrayList<FilePdf> getExternalPDFFileList(Context context) {

        ContentResolver cr =context.getContentResolver();
        Uri uri = MediaStore.Files.getContentUri("external");

        String[] projection = {MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.DISPLAY_NAME};
        String selection = MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                + MediaStore.Files.FileColumns.MEDIA_TYPE;
        String[] selectionArgs = null;
        String selectionMimeType = MediaStore.Files.FileColumns.MIME_TYPE + "=?";
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension("pdf");
        String mimeType2 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("PDF");
        String mimeType3 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("xls");
        String mimeType4 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("ppt");
        String mimeType5 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("pptx");
        String mimeType6 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("xls");
//        String mimeType7 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("xlsm");
//        String mimeType8 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("xlsx");
//        String mimeType9 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("doc");
//        String mimeType10 = MimeTypeMap.getSingleton().getMimeTypeFromExtension("docx");
//        String[] selectionArgsPdf = new String[]{mimeType,mimeType2,mimeType3,mimeType4,mimeType5,mimeType6,mimeType7,mimeType8,mimeType9,mimeType10};
        String[] selectionArgsPdf = new String[]{mimeType,mimeType2,mimeType3,mimeType4,mimeType5,mimeType6 };

        Cursor cursor = cr.query(uri, projection, selectionMimeType, selectionArgsPdf, null);

        assert cursor != null;
        ArrayList<FilePdf> uriList = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            int columnIndex = cursor.getColumnIndex(projection[0]);
            long fileId = cursor.getLong(columnIndex);
            Uri fileUri = Uri.parse(uri.toString() + "/" + fileId);
            String displayName = cursor.getString(cursor.getColumnIndex(projection[1]));
            uriList.add(new FilePdf(displayName, fileUri ));
        }
        allFile = uriList;
        cursor.close();
        return uriList;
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
