package app.nabd.news;

/* loaded from: classes.dex */
public class Ui {
    private static android.graphics.Typeface bold;
    private static android.graphics.Typeface regular;

    public static int dp(android.content.Context context, float f) {
        return java.lang.Math.round(f * context.getResources().getDisplayMetrics().density);
    }

    public static android.graphics.Typeface font(android.content.Context context, boolean z) {
        if (z) {
            if (bold == null) {
                bold = load(context, "fonts/Almarai-Bold.ttf", android.graphics.Typeface.DEFAULT_BOLD);
            }
            return bold;
        }
        if (regular == null) {
            regular = load(context, "fonts/Almarai-Regular.ttf", android.graphics.Typeface.DEFAULT);
        }
        return regular;
    }

    private static android.graphics.Typeface load(android.content.Context context, java.lang.String str, android.graphics.Typeface typeface) {
        try {
            return android.graphics.Typeface.createFromAsset(context.getAssets(), str);
        } catch (java.lang.Throwable th) {
            return typeface;
        }
    }

    public static void fonts(android.view.View view, android.content.Context context) {
        if (view == null) {
            return;
        }
        if (view instanceof android.widget.TextView) {
            android.widget.TextView textView = (android.widget.TextView) view;
            android.graphics.Typeface typeface = textView.getTypeface();
            textView.setTypeface(font(context, typeface != null && typeface.isBold()));
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup viewGroup = (android.view.ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                fonts(viewGroup.getChildAt(i), context);
            }
        }
    }

    public static boolean isNight(android.content.Context context) {
        return (context.getResources().getConfiguration().uiMode & 48) == 32;
    }

    public static void toast(android.content.Context context, java.lang.String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        android.widget.Toast.makeText(context, str, 0).show();
    }
}
