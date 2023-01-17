// 
// Decompiled by Procyon v0.5.36
// 

package com.apero.mupdf.mupdfdemo;

import android.graphics.RectF;

public class TextWord extends RectF
{
    public String w;
    
    public TextWord() {
        this.w = "";
    }
    
    public void Add(final TextChar tc) {
        super.union(tc);
        this.w = this.w.concat(String.valueOf(tc.c));
    }
}
