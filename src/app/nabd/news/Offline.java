package app.nabd.news;

/* loaded from: classes.dex */
public class Offline {

    public interface Done {
        void done(boolean z);
    }

    public static void fetch(android.content.Context context, final app.nabd.news.Article article, final app.nabd.news.Offline.Done done) {
        final android.content.Context applicationContext = context.getApplicationContext();
        final boolean isNight = app.nabd.news.Ui.isNight(applicationContext);
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.Offline.1
            @Override // java.lang.Runnable
            public void run() {
                final boolean z = false;
                try {
                    java.lang.String html = app.nabd.news.Extractor.toHtml(app.nabd.news.Http.text(app.nabd.news.Article.this.link), app.nabd.news.Article.this.title, app.nabd.news.Article.this.sourceName, app.nabd.news.Article.this.link, isNight);
                    app.nabd.news.Store.writeHtml(applicationContext, app.nabd.news.Article.this.link, html);
                    if (html.length() > 800) {
                        z = true;
                    }
                } catch (java.lang.Throwable th) {
                }
                if (done != null) {
                    handler.post(new java.lang.Runnable() { // from class: app.nabd.news.Offline.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            done.done(z);
                        }
                    });
                }
            }
        }).start();
    }
}
