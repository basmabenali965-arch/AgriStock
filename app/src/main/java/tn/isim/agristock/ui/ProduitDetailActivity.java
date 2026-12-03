package tn.isim.agristock.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.data.entity.Vente;
import tn.isim.agristock.databinding.ActivityProduitDetailBinding;
import tn.isim.agristock.util.CalcUtil;
import tn.isim.agristock.util.Formats;
import tn.isim.agristock.util.IntentUtil;
import tn.isim.agristock.viewmodel.AgriViewModel;

/** Détail d'un produit : ventes liées (1-N), revenu, moyenne, part du revenu total. */
public class ProduitDetailActivity extends AppCompatActivity implements VenteAdapter.OnVenteClickListener {

    public static final String EXTRA_PRODUIT_ID = "produit_id";

    private ActivityProduitDetailBinding b;
    private AgriViewModel vm;
    private VenteAdapter adapter;
    private long produitId;
    private Produit produit;
    private List<Vente> ventes = new ArrayList<>();
    private double revenuProduit = 0;
    private double revenuTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        produitId = getIntent().getLongExtra(EXTRA_PRODUIT_ID, -1);
        if (produitId < 0) { // extra manquant : rien à afficher
            finish();
            return;
        }
        b = ActivityProduitDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        vm = new ViewModelProvider(this).get(AgriViewModel.class);
        adapter = new VenteAdapter(this);
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        vm.produit(produitId).observe(this, p -> {
            if (p == null) { // produit supprimé
                finish();
                return;
            }
            produit = p;
            b.tvNom.setText(p.nom);
            b.tvCategorie.setText(p.categorie);
            b.tvCategorie.setVisibility(p.categorie == null || p.categorie.isEmpty() ? View.GONE : View.VISIBLE);
            b.tvPrix.setText(getString(R.string.product_price, p.prixUnitaire, p.unite));
            b.tvStock.setText(getString(R.string.product_stock, p.stock, p.unite));
            updateStats();
        });
        vm.ventes(produitId).observe(this, list -> {
            ventes = list == null ? new ArrayList<>() : list;
            adapter.submitList(ventes);
            b.tvEmpty.setVisibility(ventes.isEmpty() ? View.VISIBLE : View.GONE);
            updateStats();
        });
        vm.revenuProduit(produitId).observe(this, r -> {
            revenuProduit = r == null ? 0 : r;
            updateStats();
        });
        vm.getRevenuTotal().observe(this, r -> {
            revenuTotal = r == null ? 0 : r;
            updateStats();
        });

        b.btnVendre.setOnClickListener(v -> {
            Intent i = new Intent(this, VenteFormActivity.class);
            i.putExtra(VenteFormActivity.EXTRA_PRODUIT_ID, produitId);
            startActivity(i);
        });
        b.btnModifier.setOnClickListener(v -> {
            Intent i = new Intent(this, ProduitFormActivity.class);
            i.putExtra(ProduitFormActivity.EXTRA_PRODUIT_ID, produitId);
            startActivity(i);
        });
        b.btnEmail.setOnClickListener(v -> sendReport());
        b.btnSupprimer.setOnClickListener(v -> confirmDeleteProduit());
    }

    /** Calculs métier : nombre de ventes, revenu, moyenne par vente, part du revenu total. */
    private void updateStats() {
        b.tvNbVentes.setText(getString(R.string.detail_sales_count, ventes.size()));
        b.tvRevenu.setText(getString(R.string.detail_revenue, Formats.money(this, revenuProduit)));
        b.tvMoyenne.setText(getString(R.string.detail_average, Formats.money(this, CalcUtil.moyenne(ventes))));
        b.tvPart.setText(getString(R.string.detail_share, CalcUtil.pourcentage(revenuProduit, revenuTotal)));
    }

    private void sendReport() {
        if (produit == null) return;
        String subject = getString(R.string.email_subject, produit.nom);
        String body = getString(R.string.email_body,
                produit.nom,
                ventes.size(),
                Formats.money(this, revenuProduit),
                Formats.money(this, CalcUtil.moyenne(ventes)),
                produit.stock,
                produit.unite);
        IntentUtil.email(this, subject, body);
    }

    private void confirmDeleteProduit() {
        if (produit == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_product_title)
                .setMessage(R.string.dialog_delete_product_msg)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_confirm, (d, w) -> vm.deleteProduit(produit))
                .show();
    }

    @Override
    public void onCall(Vente vente) {
        IntentUtil.dial(this, vente.telephone);
    }

    @Override
    public void onDelete(Vente vente) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_sale_title)
                .setMessage(R.string.dialog_delete_sale_msg)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_confirm, (d, w) -> vm.annulerVente(vente))
                .show();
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
