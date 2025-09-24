/*
@Author: Khristian Geminiano
@Date: 12/9/2024
 */

package com.hellocaptain.shop.utils;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.hellocaptain.shop.constants.Constant;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class Language {

    private static final String TAG = "Language"; // For logging

    private static Map<String, String> languageMap = new HashMap<>();

    private static Language instance; // Singleton instance

    private Language() {} // Private constructor for singleton pattern

    public static synchronized Language getInstance(@NonNull Context context) {
        if (instance == null) {
            instance = new Language();
            instance.init(context.getApplicationContext());
        }
        return instance;
    }

    private void init(Context context) {
        SharedPrefrence preference = SharedPrefrence.getInstance(context);

        String langJson = preference.getString(Constant.language_json, "");

        if (!langJson.isEmpty()) {
            try {
                Gson gson = new Gson();
                Type mapType = new TypeToken<Map<String, String>>() {}.getType();
                languageMap = gson.fromJson(langJson, mapType);
            } catch (JsonSyntaxException e) {
                Log.e(TAG, "Error parsing language JSON: " + e.getMessage()); // More informative logging
            }
        } else {
            if (!languageMap.isEmpty())
                languageMap.clear();
        }
    }

    public void reset() {
        instance = null;
    }

    @Nullable
    public String get(String key, @NonNull String defaultText) {
        if (languageMap.isEmpty()) {
            return defaultText;
        }

        String value = languageMap.get(key);
        return value != null ? value : defaultText;
    }

    @Nullable
    public String translate(String text) {
        if (languageMap.isEmpty()) {
            return text;
        }

        String value = languageMap.get(text);
        return value != null ? value : text;
    }
}