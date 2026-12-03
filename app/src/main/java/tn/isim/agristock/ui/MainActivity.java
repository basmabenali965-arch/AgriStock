package tn.isim.agristock.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.databinding.ActivityMainBinding;
import tn.isim.agristock.util.Formats;
import tn.isim.agristock.util.IntentUtil;
import tn.isim.agristock.util.PrefsManager;
import tn.isim.agristock.viewmodel.AgriViewModel;

/** Accueil : résumé des revenus + liste des produits (recherche, tri selon les réglages). */
public class MainActivity extends AppCompatActivity implements ProduitAdapter.OnProduitClickListener {

    private ActivityMainBinding b;
    private AgriViewModel vm;
    private PrefsManager prefs;
    private ProduitAdapter adapter;
    private double revenuTotal = 0;
    private int nbProduits = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);

        prefs = new PrefsManager(this);
        vm = new ViewModelProvider(this).get(AgriViewModel.class);

        adapter = new ProduitAdapter(this);
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        vm.getProduits().observe(this, list -> {
            adapter.submitList(list);
            nbProduits = list == null ? 0 : list.size();
            boolean empty = list == null || list.isEmpty();
            b.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
        vm.getRevenuTotal().observe(this, total -> {
            revenuTotal = total == null ? 0 : total;
            b.tvRevenuTotal.setText(Formats.money(this, revenuTotal));
        });
        vm.getMeilleurProduit().observe(this, best -> b.tvMeilleur.setText(best == null
                ? getString(R.string.best_product_none)
                : getString(R.string.best_product, best.nom, Formats.money(this, best.total))));

        b.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                vm.setQuery(s.toString().trim());
            }
        });

        b.fabAdd.setOnClickListener(v -> startActivity(new Intent(this, ProduitFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Les réglages peuvent avoir changé dans SettingsActivity.
        vm.setSort(prefs.getSort());
        String name = prefs.getUserName();
        b.tvGreeting.setText(name.isEmpty()
                ? getString(R.string.greeting_anonymous)
                : getString(R.string.greeting_named, name));
    }

    @Override
    public void onProduitClick(Produit produit) {
        Intent i = new Intent(this, ProduitDetailActivity.class);
        i.putExtra(ProduitDetailActivity.EXTRA_PRODUIT_ID, produit.id);
        startActivity(i);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_share) {
            IntentUtil.share(this,
                    getString(R.string.share_subject),
                    getString(R.string.share_body, nbProduits, Formats.money(this, revenuTotal)));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
