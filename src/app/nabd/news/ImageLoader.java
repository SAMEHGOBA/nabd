package app.nabd.news;

/* loaded from: classes.dex */
public class ImageLoader {
    private static app.nabd.news.ImageLoader instance;
    private final java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(3);
    private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private final android.util.LruCache<java.lang.String, android.graphics.Bitmap> cache = new android.util.LruCache<java.lang.String, android.graphics.Bitmap>(java.lang.Math.max(4096, ((int) (java.lang.Runtime.getRuntime().maxMemory() / 1024)) / 8)) { // from class: app.nabd.news.ImageLoader.1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.util.LruCache
        public int sizeOf(java.lang.String str, android.graphics.Bitmap bitmap) {
            return bitmap.getByteCount() / 1024;
        }
    };

    public static synchronized app.nabd.news.ImageLoader get() {
        app.nabd.news.ImageLoader imageLoader;
        synchronized (app.nabd.news.ImageLoader.class) {
            if (instance == null) {
                instance = new app.nabd.news.ImageLoader();
            }
            imageLoader = instance;
        }
        return imageLoader;
    }

    private ImageLoader() {
    }

    public void load(final java.lang.String str, final android.widget.ImageView imageView) {
        if (str == null || str.length() == 0) {
            imageView.setTag(null);
            imageView.setImageDrawable(null);
            return;
        }
        android.graphics.Bitmap bitmap = this.cache.get(str);
        if (bitmap != null) {
            imageView.setTag(str);
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setTag(str);
            imageView.setImageDrawable(null);
            this.pool.execute(new java.lang.Runnable() { // from class: app.nabd.news.ImageLoader.2
                @Override // java.lang.Runnable
                public void run() {
                    final android.graphics.Bitmap fetch = app.nabd.news.ImageLoader.this.fetch(str);
                    if (fetch != null) {
                        app.nabd.news.ImageLoader.this.cache.put(str, fetch);
                    }
                    app.nabd.news.ImageLoader.this.main.post(new java.lang.Runnable() { // from class: app.nabd.news.ImageLoader.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (!str.equals(imageView.getTag()) || fetch == null) {
                                return;
                            }
                            imageView.setImageBitmap(fetch);
                        }
                    });
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public android.graphics.Bitmap fetch(java.lang.String str) {
        try {
            byte[] bytes = app.nabd.news.Http.bytes(str);
            android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
            int i = 1;
            options.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
            int i2 = options.outWidth;
            while (i2 > 0 && i2 / i > 480) {
                i *= 2;
            }
            android.graphics.BitmapFactory.Options options2 = new android.graphics.BitmapFactory.Options();
            options2.inSampleSize = i;
            options2.inPreferredConfig = android.graphics.Bitmap.Config.RGB_565;
            return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options2);
        } catch (java.lang.Throwable th) {
            return null;
        }
    }
}
