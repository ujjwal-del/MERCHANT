package com.hellocaptain.shop.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class SharedPrefrence {
    public static SharedPreferences myPrefs;
    public static SharedPreferences.Editor prefsEditor;

    public static SharedPrefrence myObj;

    private SharedPrefrence() {

    }

    public static SharedPrefrence getInstance(Context ctx) {
        if (myObj == null) {
            myObj = new SharedPrefrence();
            myPrefs = PreferenceManager.getDefaultSharedPreferences(ctx);
            prefsEditor = myPrefs.edit();
        }
        return myObj;
    }
    public void putString(String key, String value) {
        prefsEditor.putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return myPrefs.getString(key, defaultValue);
    }

    public void putInt(String key, int value) {
        prefsEditor.putInt(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return myPrefs.getInt(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        prefsEditor.putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return myPrefs.getBoolean(key, defaultValue);
    }

    public void clearAll() {
        prefsEditor.clear().apply();
    }
}
