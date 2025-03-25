package com.ltl.myscreen.utils

import android.content.Context
import android.util.Log

object SharePreferenceUtils {

    const val DEFAULT_TIMEOUT: Int = 6000


    //    public static boolean isRated(Context context) {
    //        SharedPreferences pre = context.getSharedPreferences("data", Context.MODE_PRIVATE);
    //        int count = pre.getInt("counts", 1);
    //        Log.e("BackPress", "cout:" + count);
    //        if (count == 1 || count == 2 || count == 3 || count == 4 || count == 6 || count == 8 || count == 10) {
    //            return pre.getBoolean("rated", false);
    //        }
    //        return true;
    //    }
    fun inCreaseCount(context: Context) {
        val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val editor = pre.edit()
        editor.putInt("counts", pre.getInt("counts", 1) + 1)
        editor.apply()
    }

    fun forceRated(context: Context) {
        val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val editor = pre.edit()
        editor.putBoolean("rated", true)
        editor.apply()
    }


    fun getNumberExitShowRate(): IntArray {
        val data = "0,1,3,5,7"
        val items = data.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val results = IntArray(items.size)
        for (i in items.indices) {
            try {
                results[i] = items[i].toInt()
            } catch (nfe: NumberFormatException) {
                return intArrayOf(0)
            }
        }
        return results
    }

    fun isNumberExitShowRate(context: Context): Boolean {
        val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val count = getCountOpenApp()
        for (i in getNumberExitShowRate().indices) {
            if (getNumberExitShowRate()[i] == count) return pre.getBoolean("rated", false)
        }
        return true
    }

    fun getNumberBackFileShowRate(): IntArray {
        val data = "0"
        val items = data.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val results = IntArray(items.size)
        for (i in items.indices) {
            try {
                results[i] = items[i].toInt()
            } catch (nfe: NumberFormatException) {
                return intArrayOf(0)
            }
        }
        return results
    }

    fun setLanguage(context: Context, language: String?) {
        val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val editor = pre.edit()
        editor.putString("language_app", language)
        editor.apply()
    }

    fun getLanguageApp(context: Context): String? {
        return context.getSharedPreferences("data", Context.MODE_PRIVATE)
            .getString("language_app", "en")
    }

    fun isNumberBackFileShowRate(context: Context): Boolean {
        val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
        val count = SharePreferencesManager.getInstance().getIntValue("back_file", 0)
        Log.e("TAG", "isNumberBackFileShowRate: $count")
        for (i in getNumberBackFileShowRate().indices) {
            if (getNumberBackFileShowRate()[i] == count) return pre.getBoolean("rated", false)
        }
        return true
    }
    var isFirstOpenApp: Boolean
        get() = SharePreferencesManager.getInstance().getValueBool("APP_FIRST_OPEN", true)
        set(isFirstOpenApp) = SharePreferencesManager.getInstance().setValueBool("APP_FIRST_OPEN", isFirstOpenApp)


    fun getCountOpenApp(): Int {
        return SharePreferencesManager.getInstance().getIntValue("open_app", 0)
    }

    fun setCountOpenApp() {
        var c = SharePreferencesManager.getInstance().getIntValue("open_app", 0)
        SharePreferencesManager.getInstance().setIntValue("open_app", ++c)
    }

    fun setCoutBackFile() {
        var c = SharePreferencesManager.getInstance().getIntValue("back_file", 0)
        SharePreferencesManager.getInstance().setIntValue("back_file", ++c)
        Log.e("TAG", "setCoutBackFile:$c")
    } //    public static void setCountBackFileRate() {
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