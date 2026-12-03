package tn.isim.agristock.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Entité parent : un produit agricole (tomates, olives, lait...). */
@Entity(tableName = "produit")
public class Produit {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull
    public String nom = "";
    public String categorie = "";
    @NonNull
    public String unite = "kg";
    public double prixUnitaire;
    public double stock;
}
