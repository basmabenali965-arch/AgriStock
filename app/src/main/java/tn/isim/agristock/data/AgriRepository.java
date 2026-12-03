package tn.isim.agristock.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.agristock.data.dao.ProduitDao;
import tn.isim.agristock.data.dao.VenteDao;
import tn.isim.agristock.data.database.AppDatabase;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.data.entity.ProduitRevenu;
import tn.isim.agristock.data.entity.Vente;

/** Point d'accès unique aux données : lectures LiveData, écritures en arrière-plan. */
public class AgriRepository {

    private final AppDatabase db;
    private final ProduitDao produitDao;
    private final VenteDao venteDao;

    public AgriRepository(Application app) {
        db = AppDatabase.get(app);
        produitDao = db.produitDao();
        venteDao = db.venteDao();
    }

    // ---------- lectures
    public LiveData<List<Produit>> search(String query, int sort) {
        return produitDao.search(query, sort);
    }

    public LiveData<Produit> produit(long id) {
        return produitDao.observeById(id);
    }

    public LiveData<List<Vente>> ventes(long produitId) {
        return venteDao.byProduit(produitId);
    }

    public LiveData<Double> revenuTotal() {
        return venteDao.revenuTotal();
    }

    public LiveData<Double> revenuProduit(long produitId) {
        return venteDao.revenuProduit(produitId);
    }

    public LiveData<ProduitRevenu> meilleurProduit() {
        return venteDao.meilleurProduit();
    }

    // ---------- écritures (hors thread principal)
    public void insertProduit(Produit p) {
        AppDatabase.WRITE_EXECUTOR.execute(() -> produitDao.insert(p));
    }

    public void updateProduit(Produit p) {
        AppDatabase.WRITE_EXECUTOR.execute(() -> produitDao.update(p));
    }

    /** La suppression du produit supprime ses ventes (ON DELETE CASCADE). */
    public void deleteProduit(Produit p) {
        AppDatabase.WRITE_EXECUTOR.execute(() -> produitDao.delete(p));
    }

    /** Enregistre la vente ET décrémente le stock dans une seule transaction. */
    public void vendre(Vente v) {
        AppDatabase.WRITE_EXECUTOR.execute(() -> db.runInTransaction(() -> {
            Produit p = produitDao.getById(v.produitId);
            if (p == null || v.quantite <= 0 || v.quantite > p.stock) {
                return; // sécurité : jamais de stock négatif
            }
            venteDao.insert(v);
            p.stock -= v.quantite;
            produitDao.update(p);
        }));
    }

    /** Supprime la vente et restitue la quantité au stock (transaction). */
    public void annulerVente(Vente v) {
        AppDatabase.WRITE_EXECUTOR.execute(() -> db.runInTransaction(() -> {
            venteDao.delete(v);
            Produit p = produitDao.getById(v.produitId);
            if (p != null) {
                p.stock += v.quantite;
                produitDao.update(p);
            }
        }));
    }
}
