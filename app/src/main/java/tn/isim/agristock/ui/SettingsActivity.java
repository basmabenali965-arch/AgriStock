package tn.isim.agristock.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.agristock.R;
import tn.isim.agristock.databinding.ActivitySettingsBinding;
import tn.isim.agristock.util.PrefsManager;

/** Réglages : thème sombre, tri des produits, nom d'utilisateur (SharedPreferences + apply()). */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding b;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = new PrefsManager(this);

        // Valeurs initiales AVANT d'attacher les listeners (sinon ils se déclenchent tout de suite).
        b.switchDark.setChecked(prefs.isDarkMode());
        b.rgSort.check(prefs.getSort() == PrefsManager.SORT_STOCK ? R.id.rbStock : R.id.rbName);
        if (savedInstanceState == null) b.etNom.setText(prefs.getUserName());

        b.switchDark.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setDarkMode(checked);
            PrefsManager.applyTheme(checked); // recrée les activités avec le nouveau thème
        });
        b.rgSort.setOnCheckedChangeListener((group, checkedId) ->
                prefs.setSort(checkedId == R.id.rbStock ? PrefsManager.SORT_STOCK : PrefsManager.SORT_NAME));

        b.btnSave.setOnClickListener(v -> {
            String name = b.etNom.getText() == null ? "" : b.etNom.getText().toString().trim();
            prefs.setUserName(name);
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
