package com.apero.androidreader.wp.view;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.apero.androidreader.R;
import com.apero.androidreader.common.IOfficeToPicture;
import com.apero.androidreader.res.ResKit;
import com.apero.androidreader.system.IMainFrame;
import com.apero.androidreader.system.MainControl;

import java.io.File;
import java.util.List;

public class DocumentView extends LinearLayout implements IMainFrame {
    private static final String TAG = "OfficeView";

    // application activity control
    private MainControl control;

    public MainControl getControl() {
        return control;
    }

    private View gapView;
    private DocumentViewListener listener;

    //whether write log to temporary file
    private boolean writeLog = true;

    public void setListener(DocumentViewListener listener) {
        this.listener = listener;
        control.setDocumentViewListener(this.listener);
    }

    public DocumentView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        initReaderView();
    }

    public DocumentView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        initReaderView();
    }

    private void initReaderView() {
        control = new MainControl(this);
        control.setOffictToPicture(new IOfficeToPicture() {
            private Bitmap bitmap;

            public Bitmap getBitmap(int componentWidth, int componentHeight) {
                if (componentWidth == 0 || componentHeight == 0) {
                    return null;
                }
                if (bitmap == null
                        || bitmap.getWidth() != componentWidth
                        || bitmap.getHeight() != componentHeight) {
                    // custom picture size
                    if (bitmap != null) {
                        bitmap.recycle();
                    }
                    //bitmap = Bitmap.createBitmap(800, 600,  Config.ARGB_8888);
                    bitmap = Bitmap.createBitmap((int) (componentWidth), (int) (componentHeight), Bitmap.Config.ARGB_8888);
                }
                return bitmap;
            }

            public void callBack(Bitmap bitmap) {
                // saveBitmapToFile(bitmap);
            }

            @Override
            public void setModeType(byte modeType) {
                // TODO Auto-generated method stub

            }

            @Override
            public byte getModeType() {
                // TODO Auto-generated method stub
                return VIEW_CHANGE_END;
            }

            @Override
            public boolean isZoom() {
                // TODO Auto-generated method stub
                return false;
            }

            @Override
            public void dispose() {
                // TODO Auto-generated method stub

            }
        });
    }

    public Boolean onOpenFile(String path) {
        return control.openFile(path);
    }

    @Override
    public Activity getActivity() {
        return (Activity) getContext();
    }

    @Override
    public boolean doActionEvent(int actionID, Object obj) {
        return false;
    }

    @Override
    public void openFileFinish() {
        // Add a grey line separating it from the app view
        gapView = new View(getContext());
        gapView.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.black_overlay));
        addView(gapView, new LayoutParams(LayoutParams.MATCH_PARENT, 1));
        View app = control.getView();
        app.setBackground(AppCompatResources.getDrawable(getContext(), R.color.white));
        app.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(app);
    }

    @Override
    public void updateToolbarStatus() {

    }

    @Override
    public void setFindBackForwardState(boolean state) {

    }

    @Override
    public int getBottomBarHeight() {
        return 0;
    }

    @Override
    public int getTopBarHeight() {
        return 0;
    }

    @Override
    public String getAppName() {
        return null;
    }

    @Override
    public File getTemporaryDirectory() {
        // Get path for the file on external storage.  If external
        // storage is not currently mounted this will fail.
        File file = getContext().getExternalFilesDir(null);
        if (file != null) {
            return file;
        } else {
            return getContext().getFilesDir();
        }
    }

    @Override
    public boolean onEventMethod(View v, MotionEvent e1, MotionEvent e2, float xValue, float yValue, byte eventMethodType) {
        if (eventMethodType == IMainFrame.ON_SINGLE_TAP_UP) {
            if (listener != null) {
                listener.onSingleTapUp();
            }
        }
        if (eventMethodType == IMainFrame.ON_SCROLL) {
            if (listener != null) {
                listener.onScrolling();
            }
        }
        return false;
    }

    @Override
    public boolean isDrawPageNumber() {
        return true;
    }

    @Override
    public boolean isShowZoomingMsg() {
        return false;
    }

    @Override
    public boolean isPopUpErrorDlg() {
        return true;
    }

    @Override
    public boolean isShowPasswordDlg() {
        return false;
    }

    @Override
    public boolean isShowProgressBar() {
        return false;
    }

    @Override
    public boolean isShowFindDlg() {
        return false;
    }

    @Override
    public boolean isShowTXTEncodeDlg() {
        return false;
    }

    @Override
    public String getTXTDefaultEncode() {
        return null;
    }

    @Override
    public boolean isTouchZoom() {
        return true;
    }

    @Override
    public boolean isZoomAfterLayoutForWord() {
        return false;
    }

    @Override
    public byte getWordDefaultView() {
        return 0;
    }

    @Override
    public String getLocalString(String resName) {
        return ResKit.instance().getLocalString(resName);
    }

    @Override
    public void changeZoom() {

    }

    @Override
    public void changePage() {

    }

    @Override
    public void completeLayout() {

    }

    @Override
    public void error(int errorCode) {

    }

    @Override
    public void fullScreen(boolean fullscreen) {
        if (fullscreen) {
            gapView.setVisibility(View.GONE);
        } else {
            gapView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void showProgressBar(boolean visible) {

    }

    @Override
    public void updateViewImages(List<Integer> viewList) {

    }

    @Override
    public boolean isChangePage() {
        return false;
    }

    @Override
    public void setWriteLog(boolean saveLog) {
        this.writeLog = saveLog;
    }

    @Override
    public boolean isWriteLog() {
        return writeLog;
    }

    @Override
    public void setThumbnail(boolean isThumbnail) {

    }

    @Override
    public boolean isThumbnail() {
        return false;
    }

    @Override
    public Object getViewBackground() {
        return null;
    }

    @Override
    public void setIgnoreOriginalSize(boolean ignoreOriginalSize) {

    }

    @Override
    public boolean isIgnoreOriginalSize() {
        return false;
    }

    @Override
    public byte getPageListViewMovingPosition() {
        return 0;
    }

    @Override
    public void dispose() {
        if (control != null) {
            control.dispose();
            control = null;
        }
    }
}
