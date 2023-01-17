package com.apero.androidreader;

public class ReaderConfiguration {
    public static final int PDF_WITHOUT_MU = 0;
    public static final int PDF_WITH_MU = 1;

    private final int typePdfReader;

    public ReaderConfiguration(int typePdfReader) {
        this.typePdfReader = typePdfReader;
    }

    public int getTypePdfReader() {
        return typePdfReader;
    }
}
