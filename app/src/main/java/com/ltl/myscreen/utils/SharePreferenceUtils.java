package com.ltl.myscreen.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SharePreferenceUtils {


    private static final int DEFAULT_TIMEOUT = 6000;

//    public static boolean isRated(Context context) {
//        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
//        int count = pre.getInt("counts", 1);
//        Log.e("BackPress", "cout:" + count);
//        if (count == 1 || count == 2 || count == 3 || count == 4 || count == 6 || count == 8 || count == 10) {
//            return pre.getBoolean("rated", false);
//        }
//        return true;
//    }

    public static void inCreaseCount(Context context) {
        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pre.edit();
        editor.putInt("counts", pre.getInt("counts", 1) + 1);
        editor.apply();
    }

    public static void forceRated(Context context) {
        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pre.edit();
        editor.putBoolean("rated", true);
        editor.apply();
    }



    public static int[] getNumberExitShowRate() {
        String data = "0,1,3,5,7";
        String[] items = data.split(",");
        int[] results = new int[items.length];
        for (int i = 0; i < items.length; i++) {
            try {
                results[i] = Integer.parseInt(items[i]);
            } catch (NumberFormatException nfe) {
                return new int[]{0};
            }
        }
        return results;
    }

    public static boolean isNumberExitShowRate(Context context) {
        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        int count = getCountOpenApp();
        for (int i = 0; i < getNumberExitShowRate().length; i++) {
            if (getNumberExitShowRate()[i] == count)
                return pre.getBoolean("rated", false);
        }
        return true;
    }

    public static int[] getNumberBackFileShowRate() {
        String data =   "0";
        String[] items = data.split(",");
        int[] results = new int[items.length];
        for (int i = 0; i < items.length; i++) {
            try {
                results[i] = Integer.parseInt(items[i]);
            } catch (NumberFormatException nfe) {
                return new int[]{0};
            }
        }
        return results;
    }

    public static void setLanguage(Context context, String language) {
        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pre.edit();
        editor.putString("language_app", language);
        editor.apply();
    }

    public static String getLanguageApp(Context context) {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE).getString("language_app" ,"en");
    }

    public static boolean isNumberBackFileShowRate(Context context) {
        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
        int count = SharePreferencesManager.getInstance().getIntValue("back_file", 0);
        Log.e("TAG", "isNumberBackFileShowRate: " + count);
        for (int i = 0; i < getNumberBackFileShowRate().length; i++) {
            if (getNumberBackFileShowRate()[i] == count)
                return pre.getBoolean("rated", false);
        }
        return true;
    }


    public static int getCountOpenApp(){
        return  SharePreferencesManager.getInstance().getIntValue("open_app", 0);
    }

    public static void setCountOpenApp() {
        int c = SharePreferencesManager.getInstance().getIntValue("open_app", 0);
        SharePreferencesManager.getInstance().setIntValue("open_app", ++c);
    }

    public static void setCoutBackFile() {
        int c = SharePreferencesManager.getInstance().getIntValue("back_file", 0);
        SharePreferencesManager.getInstance().setIntValue("back_file", ++c);
        Log.e("TAG", "setCoutBackFile:" + c);
    }


//    public static void setCountBackFileRate() {
//        int c = SharePreferencesManager.getInstance().getIntValue("back_file", 0);
//        SharePreferencesManager.getInstance().setIntValue("back_file_rate", ++c);
//        Log.e("TAG", "setCoutBackFile: " + c);
//    }
//
//    public static boolean isShowIAPDontShowRate() {
//        int count = SharePreferencesManager.getInstance().getIntValue("back_file_rate", 0);
//
//        for (int i = 0; i < getNumberShowIAPBackFile().length; i++) {
//            if (getNumberShowIAPBackFile()[i] == count)
//                return true;
//        }
//        return false;
//    }
}
