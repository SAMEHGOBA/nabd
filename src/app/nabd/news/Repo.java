package app.nabd.news;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Repo {

    public interface Cb {
        void done(boolean ok);
    }

    public static final Comparator<Article> BY_DATE = new Comparator<Article>() {
        @Override
        public int compare(Article x, Article y) {
            long a = x.publishedAt;
            long b = y.publishedAt;
            if (a == b) return 0;
            if (a <= 0) return 1;
            if (b <= 0) return -1;
            return a < b ? 1 : -1;
        }
    };

    private static Repo instance;

    public static synchronized Repo get(Context c) {
        if (instance == null) instance = new Repo(c.getApplicationContext());
        return instance;
    }

    private final Context ctx;
    private final List<Article> articles = new ArrayList<>();
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean loading;

    private Repo(Context c) {
        ctx = c;
        articles.addAll(Store.loadCache(c));
    }

    public boolean isLoading() {
        return loading;
    }

    public List<Article> all() {
        synchronized (articles) {
            return new ArrayList<>(articles);
        }
    }

    public List<Article> filter(String category, String sourceId) {
        List<Article> src = all();
        if (src.isEmpty()) src = Store.loadCache(ctx);
        List<Article> out = new ArrayList<>();
        for (Article a : src) {
            if (sourceId != null && !sourceId.equals(a.sourceId)) continue;
            if (category != null && !Catalog.CAT_ALL.equals(category) && !category.equals(a.category)) continue;
            out.add(a);
        }
        return out;
    }

    public int countBySource(String sourceId) {
        int n = 0;
        for (Article a : all()) if (sourceId.equals(a.sourceId)) n++;
        return n;
    }

    public void refresh(final Cb cb) {
        if (loading) {
            if (cb != null) cb.done(true);
            return;
        }
        loading = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                Set<String> enabled = Store.enabled(ctx);
                List<Source> wanted = new ArrayList<>();
                for (Source s : Catalog.sources()) if (enabled.contains(s.id)) wanted.add(s);

                final List<Article> fresh = Collections.synchronizedList(new ArrayList<Article>());
                final Set<String> failed = Collections.synchronizedSet(new HashSet<String>());

                if (!wanted.isEmpty()) {
                    ExecutorService pool = Executors.newFixedThreadPool(6);
                    List<Future<?>> jobs = new ArrayList<>();
                    for (final Source s : wanted) {
                        for (final Source.Feed f : s.feeds) {
                            jobs.add(pool.submit(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        String xml = Http.text(f.url);
                                        List<Article> got = Rss.parse(xml, s, f.category);
                                        if (got.isEmpty()) failed.add(s.id);
                                        else fresh.addAll(got);
                                    } catch (Throwable t) {
                                        failed.add(s.id);
                                    }
                                }
                            }));
                        }
                    }
                    pool.shutdown();
                    try {
                        pool.awaitTermination(70, TimeUnit.SECONDS);
                    } catch (InterruptedException ignored) {
                    }
                }
                merge(fresh, failed, cb);
            }
        }).start();
    }

    private void merge(List<Article> fresh, Set<String> failed, Cb cb) {
        List<Article> merged = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        synchronized (fresh) {
            for (Article a : fresh) if (seen.add(key(a.link))) merged.add(a);
        }
        if (!merged.isEmpty()) {
            for (Article a : Store.loadCache(ctx)) {
                if (failed.contains(a.sourceId) && seen.add(key(a.link))) merged.add(a);
            }
            Collections.sort(merged, BY_DATE);
            if (merged.size() > 700) merged = new ArrayList<>(merged.subList(0, 700));
            Store.saveCache(ctx, merged);
            Store.setLastFetch(ctx, System.currentTimeMillis());
            synchronized (articles) {
                articles.clear();
                articles.addAll(merged);
            }
        }
        final boolean ok = !merged.isEmpty();
        loading = false;
        main.post(new Runnable() {
            @Override
            public void run() {
                if (cb != null) cb.done(ok);
            }
        });
    }

    private static String key(String link) {
        String k = link == null ? "" : link.trim();
        int q = k.indexOf('?');
        if (q > 0) k = k.substring(0, q);
        return k;
    }
}
