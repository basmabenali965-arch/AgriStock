package tn.isim.agristock.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entité enfant : une vente liée à un produit (relation 1-N).
 * Clé étrangère produitId avec suppression en CASCADE : supprimer un produit supprime ses ventes.
 */
@Entity(
        tableName = "vente",
        foreignKeys = @ForeignKey(
                entity = Produit.class,
                parentColumns = "id",
                childColumns = "produitId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("produitId")})
public class Vente {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long produitId;
    public double quantite;
    /** Prix au moment de la vente (peut différer du prix actuel du produit). */
    public double prixUnitaire;
    public String client = "";
    public String telephone = "";
    public long date;
}
