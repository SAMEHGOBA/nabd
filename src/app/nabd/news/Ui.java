package app.nabd.news;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

public class Ui {

    private static Typeface regular;
    private static Typeface bold;

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static Typeface font(Context c, boolean isBold) {
        if (isBold) {
            if (bold == null) bold = load(c, "fonts/Almarai-Bold.ttf", Typeface.DEFAULT_BOLD);
            return bold;
        }
        if (regular == null) regular = load(c, "fonts/Almarai-Regular.ttf", Typeface.DEFAULT);
        return regular;
    }

    private static Typeface load(Context c, String path, Typeface fallback) {
        try {
            return Typeface.createFromAsset(c.getAssets(), path);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static void fonts(View root, Context c) {
        if (root == null) return;
        if (root instanceof TextView) {
            TextView t = (TextView) root;
            Typeface cur = t.getTypeface();
            boolean isBold = cur != null && cur.isBold();
            t.setTypeface(font(c, isBold));
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) fonts(g.getChildAt(i), c);
        }
    }

    public static boolean isNight(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void toast(Context c, String msg) {
        if (msg == null || msg.length() == 0) return;
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }
}
