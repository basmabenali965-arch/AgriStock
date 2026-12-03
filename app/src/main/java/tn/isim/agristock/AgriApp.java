package tn.isim.agristock;

import android.app.Application;

import tn.isim.agristock.util.PrefsManager;

/** Applique le thème (clair/sombre) enregistré dès le démarrage du processus. */
public class AgriApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PrefsManager.applyTheme(new PrefsManager(this).isDarkMode());
    }
}
