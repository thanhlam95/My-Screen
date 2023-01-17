// 
// Decompiled by Procyon v0.5.36
// 

package com.apero.mupdf.mupdfdemo;

import android.view.MotionEvent;

public interface MuPDFReaderViewListener
{
    void onMoveToChild(final int p0);
    
    void onTapMainDocArea();
    
    void onDocMotion();
    
    void onHit(final Hit p0);

    void onSelectText(MotionEvent eventX, MotionEvent eventY);
}
