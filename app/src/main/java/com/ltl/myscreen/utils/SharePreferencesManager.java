package com.ltl.myscreen.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by ThanhLam on 1/12/2018.
 */
public class SharePreferencesManager {
    public static final String PREF_NAME = "ceo_integration";

    private static SharePreferencesManager sInstance;
    private final SharedPreferences mPref;

    private SharePreferencesManager(Context context) {
        mPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

    }

    public static synchronized void initializeInstance(Context context) {
        if (sInstance == null) {
            sInstance = new SharePreferencesManager(context);
        }
    }

    public static synchronized  SharePreferencesManager getInstance() {
        if (sInstance == null) {
            throw new IllegalStateException(SharePreferencesManager.class.getSimpleName() +
                    " is not initialized, call initializeInstance(..) method first.");
        }
        return sInstance;
    }

    public void setValue(String key, String value) {
        mPref.edit()
                .putString(key, value)
                .apply();
    }

    public String getValue(String key, String defau) {
        return mPref.getString(key, defau);
    }


    public String getValue(String key) {
        return mPref.getString(key, "");
    }


    public void setIntValue(String key,int value){
        mPref.edit()
                .putInt(key,value)
                .apply();
    }

    public int getIntValue(String key){
        return mPref.getInt(key,0);
    }
    public int getIntValue(String key, int defaultValue){
        return mPref.getInt(key,defaultValue);
    }

    public void setValueBool(String key, boolean value) {
        mPref.edit()
                .putBoolean(key, value)
                .apply();
    }

    public boolean getValueBool(String key) {
        return mPref.getBoolean(key, false);
    }

    public boolean getValueBool(String key, boolean defaultValue) {
        return mPref.getBoolean(key, defaultValue);
    }

    public void remove(String key) {
        mPref.edit()
                .remove(key)
                .apply();
    }

    public boolean clear() {
        return mPref.edit()
                .clear()
                .commit();
    }

}
