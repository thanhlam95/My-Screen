package com.apero.androidreader.pdf;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.apero.androidreader.R;
import com.apero.androidreader.constant.MainConstant;
import com.apero.androidreader.databinding.ActivityPdfViewerBinding;
import com.apero.androidreader.listener.InputDialogOnClickListener;
import com.apero.androidreader.model.Constants;
import com.apero.androidreader.model.FileItemInfo;
import com.apero.androidreader.utils.ReaderUtils;
import com.apero.androidreader.utils.RealPathUtil;
import com.github.barteksc.pdfviewer.PDFView;
import com.github.barteksc.pdfviewer.listener.OnErrorListener;
import com.github.barteksc.pdfviewer.listener.OnLoadCompleteListener;
import com.github.barteksc.pdfviewer.listener.OnPageChangeListener;
import com.github.barteksc.pdfviewer.listener.OnPageErrorListener;
import com.github.barteksc.pdfviewer.scroll.ScrollHandle;
import com.github.barteksc.pdfviewer.util.FitPolicy;
import com.shockwave.pdfium.PdfPasswordException;

import java.io.File;
import java.util.Locale;

public class PdfReaderActivity extends AppCompatActivity
        implements OnPageChangeListener, OnLoadCompleteListener, OnPageErrorListener {
    private final String TAG = "PdfReaderActivity";
    private ActivityPdfViewerBinding binding;

    private boolean isRequestPermissionAndroid11 = false;
    private String filePath = "";
    private String fileName = "";
    private boolean isShowFullScreen = false;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // binding = DataBindingUtil.setContentView(this, R.layout.activity_pdf_viewer);
        binding = ActivityPdfViewerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.imgBack.setOnClickListener(v -> onBackPressed());

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            requestPermissionAndroid11();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!checkPermission(getPermission())) {
                requestPermissions(getPermission(), 1);
            } else {
                initView();
            }
        } else {
            initView();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    private void requestPermissionAndroid11() {
        if (!Environment.isExternalStorageManager()) {
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
            builder.setTitle(getString(R.string.title_request_permission));
            builder.setMessage(getString(R.string.request_permission_all_file));
            builder.setPositiveButton(getString(R.string.ok), (dialog, which) -> {
                isRequestPermissionAndroid11 = true;
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            });
            builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> finish());
            Dialog dialog = builder.create();
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        } else {
            initView();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isRequestPermissionAndroid11) {
            initView();
            isRequestPermissionAndroid11 = false;
        }
    }

    public String[] getPermission() {
        return new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public boolean checkPermission(String[] per) {
        for (String s : per) {
            if (checkSelfPermission(s) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void initView() {
        initData();
        binding.pdfView.setOnClickListener(v -> {
            if (isShowFullScreen) {
                slideDownToolbar();
            } else {
                slideUpToolbar();
            }
        });
        binding.toolbar.txtNameFile.setText(fileName);
        loadFile(null);
    }

    private void slideUpToolbar() {
        View toolbar = binding.toolbar.getRoot();
        if (toolbar.isShown()) {
            isShowFullScreen = true;
            TranslateAnimation animate = new TranslateAnimation(
                    0F,  // fromXDelta
                    0F,  // toXDelta
                    0f,  // fromYDelta
                    -toolbar.getHeight()
            ); // toYDelta
            animate.setDuration(300);
            animate.setFillAfter(true);
            animate.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    toolbar.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            toolbar.startAnimation(animate);
        }
    }

    private void slideDownToolbar() {
        View toolbar = binding.toolbar.getRoot();
        if (!toolbar.isShown()) {
            isShowFullScreen = false;
            toolbar.setVisibility(View.VISIBLE);
            TranslateAnimation animate = new TranslateAnimation(
                    0F,  // fromXDelta
                    0F,  // toXDelta
                    -toolbar.getHeight(),  // fromYDelta
                    0F
            ); // toYDelta
            animate.setDuration(300);
            animate.setFillAfter(true);
            toolbar.startAnimation(animate);
        }
    }

    private void initData() {
        Intent intent = getIntent();
        try {
            if (Intent.ACTION_VIEW.equals(intent.getAction())) {
                Uri fileUri = intent.getData();
                if (fileUri != null) {
                    Log.d("Intent ", "action = " + intent.getAction() + " type = " + intent.getType());
                    Log.d("Intent ", " fileUri = " + fileUri);
                    Log.d("Intent ", " fileUri.getPath = " + fileUri.getPath());
                    filePath = RealPathUtil.getRealPath(this, intent);
                }
            } else {
                fileName = intent.getStringExtra(MainConstant.INTENT_FILED_FILE_NAME);
                filePath = intent.getStringExtra(MainConstant.INTENT_FILED_FILE_PATH);
            }
        } catch (Exception e) {
            Log.e(TAG, "parse path error", e);
        }
        if (TextUtils.isEmpty(filePath) && !TextUtils.isEmpty(intent.getDataString())) {
            filePath = intent.getDataString();
            int index = filePath.indexOf(":");
            if (index > 0) {
                filePath = filePath.substring(index + 3);
            }
            filePath = Uri.decode(filePath);
        }
        if (!TextUtils.isEmpty(filePath) && filePath.contains("/raw:")) {
            filePath = filePath.substring(filePath.indexOf("/raw:") + 5);
        }
        if (TextUtils.isEmpty(fileName) && !TextUtils.isEmpty(filePath)) {
            int index = filePath.lastIndexOf(File.separator);
            if (index > 0) {
                fileName = filePath.substring(index + 1);
            } else {
                fileName = filePath;
            }
        }
    }

    private void loadFile(String password) {
        if (filePath == null) {
            Toast.makeText(this, R.string.text_msg_pdf_uri_null, Toast.LENGTH_SHORT).show();
        } else {
            binding.pdfView.fromFile(new File(filePath))
                    .defaultPage(0)
                    .onPageChange(this)
                    .enableAnnotationRendering(true)
                    .onLoad(this)
                    .pageFitPolicy(FitPolicy.BOTH)
                    .scrollHandle(new ScrollHandle() {

                        @Override
                        public void setScroll(float position) {

                        }

                        @Override
                        public void setupLayout(PDFView pdfView) {

                        }

                        @Override
                        public void destroyLayout() {

                        }

                        @Override
                        public void setPageNum(int pageNum) {

                        }

                        @Override
                        public boolean shown() {
                            slideUpToolbar();
                            return true;
                        }

                        @Override
                        public void show() {

                        }

                        @Override
                        public void hide() {

                        }

                        @Override
                        public void hideDelayed() {

                        }
                    })
                    .onPageError(this)
                    .onError(t -> {
                        if (t instanceof PdfPasswordException) {
                            ReaderUtils.showInputTextDialog(
                                    this,
                                    getString(R.string.input_password),
                                    getString(R.string.type_your_pass_file),
                                    "",
                                    InputType.TYPE_TEXT_VARIATION_PASSWORD,
                                    new InputDialogOnClickListener() {
                                        @Override
                                        public void onOKButtonOnClick(@Nullable String text) {
                                            loadFile(text);
                                        }

                                        @Override
                                        public void onCancelButtonOnClick() {

                                        }
                                    }
                            );
                        } else {
                            Toast.makeText(this, R.string.load_file_error, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .password(password)
                    .load();

            binding.pdfView.setOnClickListener(v -> {
                if (isShowFullScreen) {
                    slideDownToolbar();
                } else {
                    slideUpToolbar();
                }
            });
        }

    }

    @Override
    public void loadComplete(int nbPages) {

    }

    @Override
    public void onPageChanged(int page, int pageCount) {
        binding.tvPdfPageNumbers.setVisibility(View.VISIBLE);
        binding.tvPdfPageNumbers.setText(String.format(Locale.getDefault(), "%d/%d", page + 1, pageCount));
    }

    @Override
    public void onPageError(int page, Throwable t) {
    }
}
