package tn.isim.agristock.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Réglages utilisateur : thème sombre, tri des produits, nom d'utilisateur. */
public class PrefsManager {
    public static final int SORT_NAME = 0;
    public static final int SORT_STOCK = 1;

    private static final String FILE = "agristock_prefs";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_SORT = "sort_order";
    private static final String KEY_NAME = "user_name";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
    }

    public int getSort() {
        return prefs.getInt(KEY_SORT, SORT_NAME);
    }

    public void setSort(int sort) {
        prefs.edit().putInt(KEY_SORT, sort).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_NAME, "");
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public static void applyTheme(boolean dark) {
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
