// 
// Decompiled by Procyon v0.5.36
// 

package com.apero.mupdf.mupdfdemo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.PointF;
import android.util.Log;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.schedulers.Schedulers;

public class MuPDFPageAdapter extends BaseAdapter {
    private final static String TAG = "MuPDFPageAdapter";
    private final Context mContext;
    private final MuPDFCore mCore;
    private final SparseArray<PointF> mPageSizes;
    private Bitmap mSharedHqBm;
    private final CompositeDisposable disposable;

    public MuPDFPageAdapter(final Context c, final MuPDFCore core) {
        this.mPageSizes = new SparseArray<>();
        this.mContext = c;
        this.mCore = core;
        disposable = new CompositeDisposable();
    }

    public int getCount() {
        return this.mCore.countPages();
    }

    public Object getItem(final int position) {
        return null;
    }

    public long getItemId(final int position) {
        return 0L;
    }

    public void releaseBitmaps() {
        if (this.mSharedHqBm != null) {
            this.mSharedHqBm.recycle();
        }
        this.mSharedHqBm = null;
    }

    public View getView(final int position, final View convertView, final ViewGroup parent) {
        MuPDFPageView pageView;
        if (convertView == null) {
            if (this.mSharedHqBm == null || this.mSharedHqBm.getWidth() != parent.getWidth() || this.mSharedHqBm.getHeight() != parent.getHeight()) {
                this.mSharedHqBm = Bitmap.createBitmap(parent.getWidth(), parent.getHeight() + 500, Bitmap.Config.ARGB_8888);
            }
            pageView = new MuPDFPageView(this.mContext, this.mCore, new Point(parent.getWidth(), parent.getHeight() + 500), this.mSharedHqBm);
        } else {
            pageView = (MuPDFPageView) convertView;
        }

        final PointF pageSize = this.mPageSizes.get(position);
        if (pageSize != null) {
            pageView.setPage(position, pageSize);
        } else {
            pageView.blank(position);
            disposable.add(Single.fromCallable(() -> mCore.getPageSize(position))
                    .subscribeOn(Schedulers.newThread())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(pointF -> {
                        MuPDFPageAdapter.this.mPageSizes.put(position, pointF);
                        if (pageView.getPage() == position) {
                            pageView.setPage(position, pointF);
                        }
                    }, throwable -> Log.e(TAG, "getView: ", throwable))
            );
        }
        return pageView;
    }
}
