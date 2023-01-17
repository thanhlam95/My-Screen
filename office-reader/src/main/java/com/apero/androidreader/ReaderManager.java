package com.apero.androidreader;

import android.content.Context;
import android.content.Intent;

import com.apero.androidreader.constant.MainConstant;
import com.apero.androidreader.officereader.DocxReaderActivity;
import com.apero.androidreader.officereader.ExcelReaderActivity;
import com.apero.androidreader.officereader.PowerPointReaderActivity;
import com.apero.androidreader.officereader.TxtReaderActivity;
import com.apero.androidreader.pdf.PdfReaderActivity;
import com.apero.androidreader.utils.ReaderUtils;

public class ReaderManager {
    private static volatile ReaderManager INSTANCE;

    private ReaderConfiguration readerConfiguration;

    public static synchronized ReaderManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ReaderManager();
        }
        return INSTANCE;
    }

    public ReaderConfiguration getReaderConfiguration() {
        return readerConfiguration;
    }

    public void init(ReaderConfiguration readerConfiguration) {
        if (readerConfiguration == null) {
            throw new RuntimeException("cant not set ReaderConfiguration null");
        }
        this.readerConfiguration = readerConfiguration;
    }

    public Intent getReaderActivityIntent(Context context, String path, boolean isClearTask) {
        Intent intent;
        switch (ReaderUtils.getFileFormat(path)) {
            case ReaderUtils.FILE_PDF:
                intent = new Intent(context, PdfReaderActivity.class);
                break;
            case ReaderUtils.FILE_DOC:
                intent = new Intent(context, DocxReaderActivity.class);
                break;
            case ReaderUtils.FILE_EXCEL:
                intent = new Intent(context, ExcelReaderActivity.class);
                break;
            case ReaderUtils.FILE_PPT:
                intent = new Intent(context, PowerPointReaderActivity.class);
                break;
            case ReaderUtils.FILE_TXT:
                intent = new Intent(context, TxtReaderActivity.class);
                break;
            default:
                intent = null;
        }
        if (intent != null) {
            intent.putExtra(MainConstant.INTENT_FILED_FILE_PATH, path);
            if (isClearTask) {
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            }
        }
        return intent;
    }
}
