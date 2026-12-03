package tn.isim.agristock.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.agristock.data.dao.ProduitDao;
import tn.isim.agristock.data.dao.VenteDao;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.data.entity.Vente;

@Database(entities = {Produit.class, Vente.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProduitDao produitDao();

    public abstract VenteDao venteDao();

    private static volatile AppDatabase instance;

    /** Toutes les écritures passent par cet executor (jamais sur le thread principal). */
    public static final ExecutorService WRITE_EXECUTOR = Executors.newSingleThreadExecutor();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(), AppDatabase.class, "agristock.db").build();
                }
            }
        }
        return instance;
    }
}
