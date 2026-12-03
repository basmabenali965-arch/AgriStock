package tn.isim.agristock.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.agristock.databinding.ActivitySplashBinding;

/** Écran de démarrage : affiche le logo 1,5 s puis ouvre MainActivity. */
public class SplashActivity extends AppCompatActivity {
    private static final long DELAY_MS = 1500;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goNext = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish(); // retirer le Splash de la pile : le retour ne revient pas dessus
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        handler.postDelayed(goNext, DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(goNext); // évite de lancer l'écran si on quitte avant la fin
        super.onDestroy();
    }
}
