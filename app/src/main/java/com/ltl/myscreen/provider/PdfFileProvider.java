package com.ltl.myscreen.provider;


import static com.ltl.myscreen.utils.FileUtils.FILE_DOC;
import static com.ltl.myscreen.utils.FileUtils.FILE_EXCEL;
import static com.ltl.myscreen.utils.FileUtils.FILE_PDF;
import static com.ltl.myscreen.utils.FileUtils.FILE_PPT;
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

    public void loadAllPdfFiles(Context context, int type) {
        Log.d(TAG, "loadAllPdfFiles");
        filePdfs.clear();
        Disposable disposable = Observable.fromCallable(() -> {
                    try {
                        //                walkDir(Environment.getExternalStorageDirectory());
                        switch (type) {
                            case FILE_PDF:
                                loadAllPDF(context);
                                break;
                            case FILE_DOC:
                                loadAllDoc(context);
                                break;
                            case FILE_EXCEL:
                                loadAllXLS(context);
                                break;
                            case FILE_PPT:
                                loadAllPPT(context);
                                break;
                        }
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

    private void loadAllPDF(Context context) {
        allFile.clear();
        getExternalFileList(context, "pdf");
        getExternalFileList(context, "PDF");
    }

    private void loadAllDoc(Context context) {
        allFile.clear();
        getExternalFileList(context, "txt");
        getExternalFileList(context, "doc");
        getExternalFileList(context, "docx");
    }

    private void loadAllPPT(Context context) {
        allFile.clear();
        getExternalFileList(context, "ppt");
        getExternalFileList(context, "pptx");
    }

    private void loadAllXLS(Context context) {
        allFile.clear();
        getExternalFileList(context, "xls");
        getExternalFileList(context, "xlsx");
        getExternalFileList(context, "xlsm");
    }

    private void getExternalFileList(Context context, String mineType) {

        ContentResolver cr = context.getContentResolver();
        Uri uri = MediaStore.Files.getContentUri("external");

        String[] projection = {MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.DISPLAY_NAME, MediaStore.Audio.Media.DATA, MediaStore.Audio.Media.DATE_MODIFIED};
        String selection = MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                + MediaStore.Files.FileColumns.MEDIA_TYPE;
        String[] selectionArgs = null;
        String selectionMimeType = MediaStore.Files.FileColumns.MIME_TYPE + "=?";
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(mineType);
        String[] selectionArgsPdf = new String[]{mimeType};

        Cursor cursor = cr.query(uri, projection, selectionMimeType, selectionArgsPdf, null);

        assert cursor != null;
        ArrayList<FilePdf> uriList = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            int columnIndex = cursor.getColumnIndex(projection[0]);
            long fileId = cursor.getLong(columnIndex);
            int dataColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
            int dateColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED);

            String path = cursor.getString(dataColumn);
            long date = cursor.getLong(dateColumn);
            Uri fileUri = Uri.parse(uri.toString() + "/" + fileId);
            String displayName = cursor.getString(cursor.getColumnIndex(projection[1]));

            Log.e(TAG, "getExternalPDFFileList: " + path);
            allFile.add(new FilePdf(displayName, path, date * 1000, fileUri));
        }

        cursor.close();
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
                        filePdfs.add(new FilePdf(file.getName(), file.getAbsolutePath(), file.lastModified(), Uri.fromFile(file)));
                    }
                    if (FileUtils.INSTANCE.isDocumentFile(filename)) {
                        File file = listFile[i];
                        Log.e(TAG, "walkDir: " + file.getAbsolutePath());
                        allFile.add(new FilePdf(file.getName(), file.getAbsolutePath(), file.lastModified(), Uri.fromFile(file)));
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
