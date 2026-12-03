package tn.isim.agristock.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.data.entity.Vente;
import tn.isim.agristock.databinding.ActivityVenteFormBinding;
import tn.isim.agristock.util.CalcUtil;
import tn.isim.agristock.util.Formats;
import tn.isim.agristock.viewmodel.AgriViewModel;

/** Enregistre une vente pour un produit ; contrôle quantité, prix et stock disponible. */
public class VenteFormActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUIT_ID = "produit_id";

    private ActivityVenteFormBinding b;
    private AgriViewModel vm;
    private long produitId;
    private Produit produit;
    private boolean priceFilled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        produitId = getIntent().getLongExtra(EXTRA_PRODUIT_ID, -1);
        if (produitId < 0) {
            finish();
            return;
        }
        b = ActivityVenteFormBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        vm = new ViewModelProvider(this).get(AgriViewModel.class);
        vm.produit(produitId).observe(this, p -> {
            if (p == null) {
                finish();
                return;
            }
            produit = p;
            b.tvProduit.setText(getString(R.string.sale_product, p.nom));
            b.tvDisponible.setText(getString(R.string.sale_available, p.stock, p.unite));
            // Prix proposé = prix du produit, uniquement au premier affichage (pas après rotation).
            if (!priceFilled && savedInstanceState == null) {
                b.etPrix.setText(Formats.input(p.prixUnitaire));
            }
            priceFilled = true;
        });

        TextWatcher totalWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateTotal();
            }
        };
        b.etQuantite.addTextChangedListener(totalWatcher);
        b.etPrix.addTextChangedListener(totalWatcher);
        updateTotal();

        b.btnSave.setOnClickListener(v -> save());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void updateTotal() {
        double q = CalcUtil.parse(text(b.etQuantite));
        double pr = CalcUtil.parse(text(b.etPrix));
        double total = (Double.isNaN(q) || Double.isNaN(pr)) ? 0 : q * pr;
        b.tvTotal.setText(getString(R.string.sale_total_preview, Formats.money(this, total)));
    }

    private void save() {
        if (produit == null) return;
        double q = CalcUtil.parse(text(b.etQuantite));
        double pr = CalcUtil.parse(text(b.etPrix));
        String client = text(b.etClient);
        String tel = text(b.etTel);

        b.tilQuantite.setError(null);
        b.tilPrix.setError(null);
        b.tilTel.setError(null);

        boolean ok = true;
        if (Double.isNaN(q) || q <= 0) {
            b.tilQuantite.setError(getString(R.string.error_qty_positive));
            ok = false;
        } else if (q > produit.stock) {
            b.tilQuantite.setError(getString(R.string.error_qty_exceeds, produit.stock));
            ok = false;
        }
        if (Double.isNaN(pr) || pr <= 0 || pr > 100000) {
            b.tilPrix.setError(getString(R.string.error_price));
            ok = false;
        }
        if (!tel.isEmpty() && !tel.matches("^[+0-9 ]{8,15}$")) {
            b.tilTel.setError(getString(R.string.error_phone));
            ok = false;
        }
        if (!ok) return;

        Vente v = new Vente();
        v.produitId = produitId;
        v.quantite = q;
        v.prixUnitaire = pr;
        v.client = client;
        v.telephone = tel;
        v.date = System.currentTimeMillis();
        vm.vendre(v);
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
