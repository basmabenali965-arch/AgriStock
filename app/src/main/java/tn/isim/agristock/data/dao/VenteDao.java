package tn.isim.agristock.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import tn.isim.agristock.data.entity.ProduitRevenu;
import tn.isim.agristock.data.entity.Vente;

@Dao
public interface VenteDao {

    @Insert
    long insert(Vente vente);

    @Delete
    void delete(Vente vente);

    @Query("SELECT * FROM vente WHERE produitId = :produitId ORDER BY date DESC")
    LiveData<List<Vente>> byProduit(long produitId);

    @Query("SELECT COALESCE(SUM(quantite * prixUnitaire), 0) FROM vente")
    LiveData<Double> revenuTotal();

    @Query("SELECT COALESCE(SUM(quantite * prixUnitaire), 0) FROM vente WHERE produitId = :produitId")
    LiveData<Double> revenuProduit(long produitId);

    /** Classement : produit au plus grand revenu. */
    @Query("SELECT p.nom AS nom, SUM(v.quantite * v.prixUnitaire) AS total "
            + "FROM vente v INNER JOIN produit p ON p.id = v.produitId "
            + "GROUP BY p.id ORDER BY total DESC LIMIT 1")
    LiveData<ProduitRevenu> meilleurProduit();
}
