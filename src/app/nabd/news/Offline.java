package app.nabd.news;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

public class Offline {

    public interface Done {
        void done(boolean ok);
    }

    public static void fetch(final Context context, final Article a, final Done done) {
        final Context app = context.getApplicationContext();
        final boolean dark = Ui.isNight(app);
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    String page = Http.text(a.link);
                    String clean = Extractor.toHtml(page, a.title, a.sourceName, a.link, dark);
                    Store.writeHtml(app, a.link, clean);
                    ok = clean.length() > 800;
                } catch (Throwable ignored) {
                }
                final boolean result = ok;
                if (done != null) {
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            done.done(result);
                        }
                    });
                }
            }
        }).start();
    }
}
