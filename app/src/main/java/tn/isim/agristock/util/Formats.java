package tn.isim.agristock.util;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import tn.isim.agristock.R;

public final class Formats {
    private Formats() {
    }

    public static String date(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(millis));
    }

    /** Texte pour pré-remplir un champ de saisie (point décimal). */
    public static String input(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    public static String money(Context context, double value) {
        return context.getString(R.string.fmt_money, value);
    }
}
