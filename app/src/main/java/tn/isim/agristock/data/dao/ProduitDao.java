package tn.isim.agristock.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.agristock.data.entity.Produit;

@Dao
public interface ProduitDao {

    @Insert
    long insert(Produit produit);

    @Update
    void update(Produit produit);

    @Delete
    void delete(Produit produit);

    @Query("SELECT * FROM produit WHERE id = :id")
    LiveData<Produit> observeById(long id);

    @Query("SELECT * FROM produit WHERE id = :id")
    Produit getById(long id);

    /** Requête paramétrée : recherche par nom + tri (0 = par nom, 1 = par stock croissant). */
    @Query("SELECT * FROM produit WHERE nom LIKE '%' || :query || '%' "
            + "ORDER BY CASE WHEN :sort = 1 THEN stock END ASC, nom COLLATE NOCASE ASC")
    LiveData<List<Produit>> search(String query, int sort);

    @Query("SELECT COUNT(*) FROM produit")
    LiveData<Integer> count();
}
