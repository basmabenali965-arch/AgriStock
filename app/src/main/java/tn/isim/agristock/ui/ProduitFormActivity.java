package tn.isim.agristock.ui;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.databinding.ActivityProduitFormBinding;
import tn.isim.agristock.util.CalcUtil;
import tn.isim.agristock.util.Formats;
import tn.isim.agristock.viewmodel.AgriViewModel;

/** Ajout ou modification d'un produit (mode édition si EXTRA_PRODUIT_ID est fourni). */
public class ProduitFormActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUIT_ID = "produit_id";

    private ActivityProduitFormBinding b;
    private AgriViewModel vm;
    private long produitId = -1;
    private Produit current;
    private boolean filled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProduitFormBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        vm = new ViewModelProvider(this).get(AgriViewModel.class);
        produitId = getIntent().getLongExtra(EXTRA_PRODUIT_ID, -1);
        setTitle(produitId < 0 ? R.string.form_title_add : R.string.form_title_edit);

        if (produitId >= 0) {
            vm.produit(produitId).observe(this, p -> {
                if (p == null) return;
                current = p;
                // On ne pré-remplit qu'une fois et jamais après une rotation :
                // sinon on écraserait la saisie restaurée par le système.
                if (!filled && savedInstanceState == null) {
                    b.etNom.setText(p.nom);
                    b.etCategorie.setText(p.categorie);
                    b.etUnite.setText(p.unite);
                    b.etPrix.setText(Formats.input(p.prixUnitaire));
                    b.etStock.setText(Formats.input(p.stock));
                }
                filled = true;
            });
        } else if (savedInstanceState == null) {
            b.etUnite.setText(R.string.default_unit);
        }

        b.btnSave.setOnClickListener(v -> save());
    }

    private String text(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void save() {
        String nom = text(b.etNom);
        String categorie = text(b.etCategorie);
        String unite = text(b.etUnite);
        double prix = CalcUtil.parse(text(b.etPrix));
        double stock = CalcUtil.parse(text(b.etStock));

        b.tilNom.setError(null);
        b.tilUnite.setError(null);
        b.tilPrix.setError(null);
        b.tilStock.setError(null);

        boolean ok = true;
        if (nom.isEmpty()) {
            b.tilNom.setError(getString(R.string.error_required));
            ok = false;
        }
        if (unite.isEmpty()) {
            b.tilUnite.setError(getString(R.string.error_required));
            ok = false;
        }
        if (Double.isNaN(prix) || prix <= 0 || prix > 100000) {
            b.tilPrix.setError(getString(R.string.error_price));
            ok = false;
        }
        if (Double.isNaN(stock) || stock < 0 || stock > 1000000) {
            b.tilStock.setError(getString(R.string.error_stock));
            ok = false;
        }
        if (!ok) return;
        if (produitId >= 0 && current == null) return; // produit pas encore chargé

        Produit p = (produitId >= 0) ? current : new Produit();
        p.nom = nom;
        p.categorie = categorie;
        p.unite = unite;
        p.prixUnitaire = prix;
        p.stock = stock;

        if (produitId >= 0) vm.updateProduit(p);
        else vm.insertProduit(p);
        finish();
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
