package com.example.kitapuygulamas;

import android.content.Context;
import android.content.SharedPreferences;

public class ProgressManager {
    private static final String PREFS_NAME = "reading_progress";
    private final SharedPreferences prefs;

    public ProgressManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void savePageProgress(String filePath, int page) {
        prefs.edit().putInt("page_" + filePath, page).apply();
    }

    public int getPageProgress(String filePath) {
        return prefs.getInt("page_" + filePath, 0);
    }

    public void saveScrollProgress(String filePath, int scrollY) {
        prefs.edit().putInt("scroll_" + filePath, scrollY).apply();
    }

    public int getScrollProgress(String filePath) {
        return prefs.getInt("scroll_" + filePath, 0);
    }

    public int getTotalPages(String filePath) {
        return prefs.getInt("total_" + filePath, 0);
    }

    public void saveTotalPages(String filePath, int total) {
        prefs.edit().putInt("total_" + filePath, total).apply();
    }
}
