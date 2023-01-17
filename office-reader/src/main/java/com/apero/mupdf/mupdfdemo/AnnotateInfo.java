package com.apero.mupdf.mupdfdemo;

public class AnnotateInfo {
    private int page;
    private int index;

    public AnnotateInfo(int page, int index) {
        this.page = page;
        this.index = index;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}
