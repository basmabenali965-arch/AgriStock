package tn.isim.agristock.util;

import java.util.List;

import tn.isim.agristock.data.entity.Vente;

/** Logique métier : calculs de revenus, moyenne, pourcentage + validation numérique. */
public final class CalcUtil {
    /** En dessous (ou égal) de ce stock, le produit est signalé « stock bas ». */
    public static final double STOCK_BAS = 10.0;

    private CalcUtil() {
    }

    public static double montant(Vente v) {
        return v.quantite * v.prixUnitaire;
    }

    public static double total(List<Vente> ventes) {
        if (ventes == null) return 0;
        double t = 0;
        for (Vente v : ventes) t += montant(v);
        return t;
    }

    /** Moyenne par vente ; 0 si la liste est vide (pas de division par zéro). */
    public static double moyenne(List<Vente> ventes) {
        if (ventes == null || ventes.isEmpty()) return 0;
        return total(ventes) / ventes.size();
    }

    /** Pourcentage part/total ; 0 si le total est nul. */
    public static double pourcentage(double part, double total) {
        if (total <= 0) return 0;
        return part * 100.0 / total;
    }

    public static boolean isStockBas(double stock) {
        return stock <= STOCK_BAS;
    }

    /** Convertit un texte saisi en nombre ; renvoie NaN si vide ou invalide. */
    public static double parse(String s) {
        if (s == null) return Double.NaN;
        String t = s.trim().replace(',', '.');
        if (t.isEmpty()) return Double.NaN;
        try {
            double d = Double.parseDouble(t);
            return (Double.isNaN(d) || Double.isInfinite(d)) ? Double.NaN : d;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
