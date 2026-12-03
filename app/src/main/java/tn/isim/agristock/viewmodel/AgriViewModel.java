package tn.isim.agristock.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import tn.isim.agristock.data.AgriRepository;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.data.entity.ProduitRevenu;
import tn.isim.agristock.data.entity.Vente;

public class AgriViewModel extends AndroidViewModel {

    /** Filtre courant de la liste : texte de recherche + critère de tri. */
    private static class Filter {
        final String query;
        final int sort;

        Filter(String query, int sort) {
            this.query = query;
            this.sort = sort;
        }
    }

    private final AgriRepository repo;
    private final MutableLiveData<Filter> filter = new MutableLiveData<>(new Filter("", 0));
    private final LiveData<List<Produit>> produits;

    public AgriViewModel(@NonNull Application app) {
        super(app);
        repo = new AgriRepository(app);
        produits = Transformations.switchMap(filter, f -> repo.search(f.query, f.sort));
    }

    public LiveData<List<Produit>> getProduits() {
        return produits;
    }

    public void setQuery(String query) {
        Filter f = filter.getValue();
        if (f != null && f.query.equals(query)) return;
        filter.setValue(new Filter(query, f == null ? 0 : f.sort));
    }

    public void setSort(int sort) {
        Filter f = filter.getValue();
        if (f != null && f.sort == sort) return;
        filter.setValue(new Filter(f == null ? "" : f.query, sort));
    }

    public LiveData<Produit> produit(long id) {
        return repo.produit(id);
    }

    public LiveData<List<Vente>> ventes(long produitId) {
        return repo.ventes(produitId);
    }

    public LiveData<Double> getRevenuTotal() {
        return repo.revenuTotal();
    }

    public LiveData<Double> revenuProduit(long produitId) {
        return repo.revenuProduit(produitId);
    }

    public LiveData<ProduitRevenu> getMeilleurProduit() {
        return repo.meilleurProduit();
    }

    public void insertProduit(Produit p) {
        repo.insertProduit(p);
    }

    public void updateProduit(Produit p) {
        repo.updateProduit(p);
    }

    public void deleteProduit(Produit p) {
        repo.deleteProduit(p);
    }

    public void vendre(Vente v) {
        repo.vendre(v);
    }

    public void annulerVente(Vente v) {
        repo.annulerVente(v);
    }
}
