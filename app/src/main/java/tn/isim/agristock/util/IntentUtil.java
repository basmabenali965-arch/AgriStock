package tn.isim.agristock.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import tn.isim.agristock.R;

/** Intents implicites (partage, e-mail, appel) avec gestion de ActivityNotFoundException. */
public final class IntentUtil {
    private IntentUtil() {
    }

    public static void share(Context ctx, String subject, String body) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        i.putExtra(Intent.EXTRA_TEXT, body);
        start(ctx, Intent.createChooser(i, ctx.getString(R.string.share_chooser)));
    }

    public static void email(Context ctx, String subject, String body) {
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        i.putExtra(Intent.EXTRA_TEXT, body);
        start(ctx, Intent.createChooser(i, ctx.getString(R.string.email_chooser)));
    }

    public static void dial(Context ctx, String phone) {
        start(ctx, new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone))));
    }

    private static void start(Context ctx, Intent intent) {
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.no_app_found, Toast.LENGTH_LONG).show();
        }
    }
}
