// 
// Decompiled by Procyon v0.5.36
// 

package com.apero.mupdf.mupdfdemo;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.RectF;
import android.net.Uri;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.widget.EditText;

import com.apero.androidreader.R;

import java.util.ArrayList;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.schedulers.Schedulers;

public class MuPDFPageView extends PageView implements MuPDFView {
    private final static String TAG = "MuPDFPageView";

    private final MuPDFCore mCore;
    private RectF[] mWidgetAreas;
    private Annotation[] mAnnotations;
    private int mSelectedAnnotationIndex;
    private final AlertDialog.Builder mChoiceEntryBuilder;
    private final AlertDialog.Builder mSigningDialogBuilder;
    private final AlertDialog.Builder mSignatureReportBuilder;
    private final EditText mPasswordText;
    private final AlertDialog mTextEntry;
    private final AlertDialog mPasswordEntry;
    private final EditText mEditText;
    private Runnable changeReporter;
    private final CompositeDisposable disposable = new CompositeDisposable();

    private String textSelect= "";

    public String getTextSelect() {
        return textSelect;
    }

    public void setTextSelect(String textSelect) {
        this.textSelect = textSelect;
    }

    public MuPDFPageView(final Context c, final MuPDFCore core, final Point parentSize, final Bitmap sharedHqBm) {
        super(c, parentSize, sharedHqBm);
        this.mSelectedAnnotationIndex = -1;
        this.mCore = core;
        AlertDialog.Builder mTextEntryBuilder;
        (mTextEntryBuilder = new AlertDialog.Builder(c)).setTitle(this.getContext().getString(R.string.fill_out_text_field));
        final LayoutInflater inflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.mEditText = (EditText) inflater.inflate(R.layout.edittext_entry, null);
        mTextEntryBuilder.setView(this.mEditText);
        mTextEntryBuilder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
        mTextEntryBuilder.setPositiveButton(R.string.ok, (dialog, which) ->
                disposable.add(
                        Single.fromCallable(
                                        () -> mCore.setFocusedWidgetText(mPageNumber, mEditText.getText().toString())
                                ).subscribeOn(Schedulers.newThread())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    changeReporter.run();
                                    if (!result) {
                                        invokeTextDialog(mEditText.getText().toString());
                                    }
                                }, throwable -> Log.e(TAG, "MuPDFPageView: ", throwable))
                ));
        this.mTextEntry = mTextEntryBuilder.create();
        (this.mChoiceEntryBuilder = new AlertDialog.Builder(c)).setTitle(this.getContext().getString(R.string.choose_value));
        (this.mSigningDialogBuilder = new AlertDialog.Builder(c)).setTitle(this.getContext().getString(R.string.select_certificate_and_sign));
        this.mSigningDialogBuilder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
        this.mSigningDialogBuilder.setPositiveButton(R.string.ok, (dialog, which) -> {
        });
        (this.mSignatureReportBuilder = new AlertDialog.Builder(c)).setTitle(this.getContext().getString(R.string.signature_checked));
        this.mSignatureReportBuilder.setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss());
        (this.mPasswordText = new EditText(c)).setInputType(128);
        this.mPasswordText.setTransformationMethod(new PasswordTransformationMethod());
        AlertDialog.Builder mPasswordEntryBuilder;
        (mPasswordEntryBuilder = new AlertDialog.Builder(c)).setTitle(R.string.input_password);
        mPasswordEntryBuilder.setView(this.mPasswordText);
        mPasswordEntryBuilder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
        this.mPasswordEntry = mPasswordEntryBuilder.create();
    }

    private void signWithKeyFile(final Uri uri) {
        this.mPasswordEntry.getWindow().setSoftInputMode(5);
        this.mPasswordEntry.setButton(-1, "Sign", (dialog, which) -> {
            dialog.dismiss();
            MuPDFPageView.this.signWithKeyFileAndPassword(uri, MuPDFPageView.this.mPasswordText.getText().toString());
        });
        this.mPasswordEntry.show();
    }

    private void signWithKeyFileAndPassword(final Uri uri, final String password) {
        disposable.add(
                Single.fromCallable(
                                () -> mCore.signFocusedSignature(Uri.decode(uri.getEncodedPath()), password)
                        ).subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(result -> {
                            if (result) {
                                MuPDFPageView.this.changeReporter.run();
                            } else {
                                MuPDFPageView.this.mPasswordText.setText("");
                                MuPDFPageView.this.signWithKeyFile(uri);
                            }
                        }, throwable -> Log.e(TAG, "signWithKeyFileAndPassword: ", throwable))
        );
    }

    @Override
    public LinkInfo hitLink(final float x, final float y) {
        final float scale = this.mSourceScale * this.getWidth() / this.mSize.x;
        final float docRelX = (x - this.getLeft()) / scale;
        final float docRelY = (y - this.getTop()) / scale;
        for (final LinkInfo l : this.mLinks) {
            if (l.rect.contains(docRelX, docRelY)) {
                return l;
            }
        }
        return null;
    }

    private void invokeTextDialog(final String text) {
        this.mEditText.setText(text);
        this.mTextEntry.getWindow().setSoftInputMode(5);
        this.mTextEntry.show();
    }

    private void invokeChoiceDialog(final String[] options) {
        this.mChoiceEntryBuilder.setItems(options, (dialog, which) ->
                disposable.add(
                        Single.fromCallable(
                                        () -> {
                                            mCore.setFocusedWidgetChoiceSelected(
                                                    new String[]{options[which]}
                                            );
                                            return true;
                                        }
                                ).subscribeOn(Schedulers.newThread())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(
                                        o -> changeReporter.run(),
                                        throwable -> Log.e(TAG, "invokeChoiceDialog: ", throwable)
                                )
                ));

        final AlertDialog dialog = this.mChoiceEntryBuilder.create();
        dialog.show();
    }

    private void invokeSignatureCheckingDialog() {
        disposable.add(
                Single.fromCallable(mCore::checkFocusedSignature)
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(Schedulers.newThread())
                        .subscribe(s -> {
                            final AlertDialog report = mSignatureReportBuilder.create();
                            report.setMessage(s);
                            report.show();
                        }, throwable -> Log.e(TAG, "invokeSignatureCheckingDialog: ", throwable))
        );
    }

    private void invokeSigningDialog() {
        final AlertDialog dialog = this.mSigningDialogBuilder.create();
        dialog.show();
    }

    private void warnNoSignatureSupport() {
        final AlertDialog dialog = this.mSignatureReportBuilder.create();
        dialog.setTitle("App built with no signature support");
        dialog.show();
    }

    @Override
    public void setChangeReporter(final Runnable reporter) {
        this.changeReporter = reporter;
    }

    @Override
    public Hit passClickEvent(final float x, final float y) {
        final float scale = this.mSourceScale * this.getWidth() / this.mSize.x;
        final float docRelX = (x - this.getLeft()) / scale;
        final float docRelY = (y - this.getTop()) / scale;
        boolean hit = false;
        if (this.mAnnotations != null) {
            int i;
            for (i = 0; i < this.mAnnotations.length; ++i) {
                if (this.mAnnotations[i].contains(docRelX, docRelY)) {
                    hit = true;
                    break;
                }
            }
            if (hit) {
                switch (this.mAnnotations[i].type) {
                    case HIGHLIGHT:
                    case UNDERLINE:
                    case SQUIGGLY:
                    case STRIKEOUT:
                    case INK: {
                        this.mSelectedAnnotationIndex = i;
                        this.setItemSelectBox(this.mAnnotations[i]);
                        return Hit.Annotation;
                    }
                }
            }
        }
        this.mSelectedAnnotationIndex = -1;
        this.setItemSelectBox(null);
        if (!this.mCore.javascriptSupported()) {
            return Hit.Nothing;
        }
        if (this.mWidgetAreas != null) {
            for (int i = 0; i < this.mWidgetAreas.length && !hit; ++i) {
                if (this.mWidgetAreas[i].contains(docRelX, docRelY)) {
                    hit = true;
                }
            }
        }
        if (hit) {
            disposable.add(
                    Single.fromCallable(
                                    () -> mCore.passClickEvent(mPageNumber, docRelX, docRelY)
                            ).subscribeOn(Schedulers.newThread())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(passClickResult -> {
                                if (passClickResult.changed) {
                                    MuPDFPageView.this.changeReporter.run();
                                }
                                passClickResult.acceptVisitor(new PassClickResultVisitor() {
                                    @Override
                                    public void visitText(final PassClickResultText result) {
                                        MuPDFPageView.this.invokeTextDialog(result.text);
                                    }

                                    @Override
                                    public void visitChoice(final PassClickResultChoice result) {
                                        MuPDFPageView.this.invokeChoiceDialog(result.options);
                                    }

                                    @Override
                                    public void visitSignature(final PassClickResultSignature result) {
                                        switch (result.state) {
                                            case NoSupport: {
                                                MuPDFPageView.this.warnNoSignatureSupport();
                                                break;
                                            }
                                            case Unsigned: {
                                                MuPDFPageView.this.invokeSigningDialog();
                                                break;
                                            }
                                            case Signed: {
                                                MuPDFPageView.this.invokeSignatureCheckingDialog();
                                                break;
                                            }
                                        }
                                    }
                                });
                            }, throwable -> Log.e(TAG, "passClickEvent: ", throwable))
            );
            return Hit.Widget;
        }
        return Hit.Nothing;
    }

    @Override
    public boolean copySelection() {
        final StringBuilder text = new StringBuilder();
        this.processSelectedText(new TextProcessor() {
            StringBuilder line;

            @Override
            public void onStartLine() {
                this.line = new StringBuilder();
            }

            @Override
            public void onWord(final TextWord word) {
                if (this.line.length() > 0) {
                    this.line.append(' ');
                }
                this.line.append(word.w);
            }

            @Override
            public void onEndLine() {
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(this.line);
            }
        });
        if (text.length() == 0) {
            return false;
        }
        setTextSelect(text.toString());
        //this.deselectText();
        return true;
    }

    @Override
    public boolean markupSelection(final Annotation.Type type) {
        final ArrayList<PointF> quadPoints = new ArrayList<PointF>();
        this.processSelectedText(new TextProcessor() {
            RectF rect;

            @Override
            public void onStartLine() {
                this.rect = new RectF();
            }

            @Override
            public void onWord(final TextWord word) {
                this.rect.union(word);
            }

            @Override
            public void onEndLine() {
                if (!this.rect.isEmpty()) {
                    quadPoints.add(new PointF(this.rect.left, this.rect.bottom));
                    quadPoints.add(new PointF(this.rect.right, this.rect.bottom));
                    quadPoints.add(new PointF(this.rect.right, this.rect.top));
                    quadPoints.add(new PointF(this.rect.left, this.rect.top));
                }
            }
        });
        if (quadPoints.size() == 0) {
            return false;
        }
        disposable.add(
                Single.fromCallable(
                                () -> {
                                    PointF[][] pointFS = new PointF[][]{quadPoints.toArray(new PointF[0])};
                                    addMarkup(pointFS[0], type);
                                    return true;
                                }
                        ).subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(o -> {
                            loadAnnotations();
                            update();
                        }, throwable -> Log.e(TAG, "markupSelection: ", throwable))
        );
        this.deselectText();
        return true;
    }

    @Override
    public void deleteAnnotation(int pageNumber, int annotateIndex) {
        disposable.add(Single.fromCallable(() -> {
                            mCore.deleteAnnotation(pageNumber, annotateIndex);
                            return true;
                        })
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(o -> {
                            loadAnnotations();
                            update();
                        }, throwable -> Log.e(TAG, "deleteAnnotation: ", throwable))
        );
        this.mSelectedAnnotationIndex = -1;
        this.setItemSelectBox(null);
    }

    @Override
    public void deleteSelectedAnnotation() {
        if (this.mSelectedAnnotationIndex != -1) {
            deleteAnnotation(mPageNumber, mSelectedAnnotationIndex);
        }
    }

    @Override
    public void deselectAnnotation() {
        this.mSelectedAnnotationIndex = -1;
        this.setItemSelectBox(null);
    }

    @Override
    public boolean saveDraw() {
        final PointF[][] path = this.getDraw();
        if (path == null) {
            return false;
        }
        disposable.add(
                Single.fromCallable(
                                () -> {
                                    mCore.addInkAnnotation(mPageNumber, path, this.getColor(), this.getInkThickness());
                                    return true;
                                }
                        ).subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(o -> {
                            loadAnnotations();
                            update();
                        }, Throwable::printStackTrace)
        );
        this.cancelDraw();
        return true;
    }

    @Override
    protected CancellableTaskDefinition<Void, Void> getDrawPageTask(final Bitmap bm, final int sizeX, final int sizeY, final int patchX, final int patchY, final int patchWidth, final int patchHeight) {
        return new MuPDFCancellableTaskDefinition<Void, Void>(this.mCore) {
            @Override
            public Void doInBackground(final MuPDFCore.Cookie cookie, final Void... params) {
                MuPDFPageView.this.mCore.drawPage(bm, MuPDFPageView.this.mPageNumber, sizeX, sizeY, patchX, patchY, patchWidth, patchHeight, cookie);
                return null;
            }
        };
    }

    @Override
    protected CancellableTaskDefinition<Void, Void> getUpdatePageTask(final Bitmap bm, final int sizeX, final int sizeY, final int patchX, final int patchY, final int patchWidth, final int patchHeight) {
        return new MuPDFCancellableTaskDefinition<Void, Void>(this.mCore) {
            @Override
            public Void doInBackground(final MuPDFCore.Cookie cookie, final Void... params) {
                MuPDFPageView.this.mCore.updatePage(bm, MuPDFPageView.this.mPageNumber, sizeX, sizeY, patchX, patchY, patchWidth, patchHeight, cookie);
                return null;
            }
        };
    }

    @Override
    protected LinkInfo[] getLinkInfo() {
        return this.mCore.getPageLinks(this.mPageNumber);
    }

    @Override
    protected TextWord[][] getText() {
        return this.mCore.textLines(this.mPageNumber);
    }

    @Override
    protected void addMarkup(final PointF[] quadPoints, final Annotation.Type type) {
        this.mCore.addMarkupAnnotation(this.mPageNumber, quadPoints, type);
    }

    private void loadAnnotations() {
        this.mAnnotations = null;
        disposable.add(
                Single.fromCallable(
                                () -> mCore.getAnnoations(MuPDFPageView.this.mPageNumber)
                        ).subscribeOn(Schedulers.newThread())
                        .observeOn(Schedulers.newThread())
                        .subscribe(
                                annotations -> this.mAnnotations = annotations,
                                throwable -> Log.e(TAG, "loadAnnotations: ", throwable))
        );
    }

    @Override
    public void setPage(final int page, final PointF size) {
        this.loadAnnotations();
        disposable.add(
                Single.fromCallable(
                                () -> mCore.getWidgetAreas(page)
                        ).subscribeOn(Schedulers.newThread())
                        .observeOn(Schedulers.newThread())
                        .subscribe(
                                rectFS -> mWidgetAreas = rectFS,
                                throwable -> Log.e(TAG, "setPage: ", throwable))
        );
        super.setPage(page, size);
    }

    @Override
    public void setScale(final float scale) {
    }

    @Override
    public void releaseResources() {
        disposable.clear();
        super.releaseResources();
    }

    @Override
    public void undoAnnotation() {
        deselectAnnotation();
        mSelectedAnnotationIndex = mAnnotations.length - 1;
        deleteSelectedAnnotation();
    }

    @Override
    public int getAnnotateSize() {
        if (this.mAnnotations == null) {
            return -1;
        }
        return this.mAnnotations.length;
    }
}
