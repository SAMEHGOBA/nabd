package app.nabd.news;

/* loaded from: classes.dex */
public class Repo {
    public static final java.util.Comparator<app.nabd.news.Article> BY_DATE = new java.util.Comparator<app.nabd.news.Article>() { // from class: app.nabd.news.Repo.1
        @Override // java.util.Comparator
        public int compare(app.nabd.news.Article article, app.nabd.news.Article article2) {
            long j = article.publishedAt;
            long j2 = article2.publishedAt;
            if (j == j2) {
                return 0;
            }
            if (j <= 0) {
                return 1;
            }
            return (j2 > 0 && j < j2) ? 1 : -1;
        }
    };
    private static app.nabd.news.Repo instance;
    private final java.util.List<app.nabd.news.Article> articles;
    private final android.content.Context ctx;
    private java.lang.String lastKey;
    private java.util.List<app.nabd.news.Article> lastResult;
    private volatile boolean loading;
    private final android.os.Handler main;
    private int version;

    public interface Cb {
        void done(boolean z);
    }

    public static synchronized app.nabd.news.Repo get(android.content.Context context) {
        app.nabd.news.Repo repo;
        synchronized (app.nabd.news.Repo.class) {
            if (instance == null) {
                instance = new app.nabd.news.Repo(context.getApplicationContext());
            }
            repo = instance;
        }
        return repo;
    }

    private Repo(android.content.Context context) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        this.articles = arrayList;
        this.main = new android.os.Handler(android.os.Looper.getMainLooper());
        this.ctx = context;
        arrayList.addAll(app.nabd.news.Store.loadCache(context));
    }

    public boolean isLoading() {
        return this.loading;
    }

    public java.util.List<app.nabd.news.Article> all() {
        java.util.ArrayList arrayList;
        synchronized (this.articles) {
            arrayList = new java.util.ArrayList(this.articles);
        }
        return arrayList;
    }

    public java.util.List<app.nabd.news.Article> filter(java.lang.String str, java.lang.String str2) {
        java.util.List<app.nabd.news.Article> all = all();
        if (all.isEmpty()) {
            all = app.nabd.news.Store.loadCache(this.ctx);
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        for (app.nabd.news.Article article : all) {
            if (str2 == null || str2.equals(article.sourceId)) {
                if (str == null || app.nabd.news.Catalog.CAT_ALL.equals(str) || str.equals(article.category)) {
                    arrayList.add(article);
                }
            }
        }
        if (!app.nabd.news.Store.dedupe(this.ctx)) {
            return arrayList;
        }
        java.lang.String str3 = this.version + "|" + str + "|" + str2 + "|" + arrayList.size();
        if (str3.equals(this.lastKey) && this.lastResult != null) {
            return new java.util.ArrayList(this.lastResult);
        }
        java.util.List<app.nabd.news.Article> collapse = app.nabd.news.Stories.collapse(this.ctx, arrayList);
        this.lastKey = str3;
        this.lastResult = collapse;
        return new java.util.ArrayList(collapse);
    }

    public int countBySource(java.lang.String str) {
        java.util.Iterator<app.nabd.news.Article> it = all().iterator();
        int i = 0;
        while (it.hasNext()) {
            if (str.equals(it.next().sourceId)) {
                i++;
            }
        }
        return i;
    }

    public void refresh(final app.nabd.news.Repo.Cb cb) {
        if (this.loading) {
            if (cb != null) {
                cb.done(true);
            }
        } else {
            this.loading = true;
            new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.Repo.2
                @Override // java.lang.Runnable
                public void run() {
                    java.util.Set<java.lang.String> enabled = app.nabd.news.Store.enabled(app.nabd.news.Repo.this.ctx);
                    java.util.ArrayList<app.nabd.news.Source> arrayList = new java.util.ArrayList();
                    for (app.nabd.news.Source source : app.nabd.news.Catalog.allSources(app.nabd.news.Repo.this.ctx)) {
                        if (enabled.contains(source.id)) {
                            arrayList.add(source);
                        }
                    }
                    final java.util.List synchronizedList = java.util.Collections.synchronizedList(new java.util.ArrayList());
                    final java.util.Set synchronizedSet = java.util.Collections.synchronizedSet(new java.util.HashSet());
                    if (!arrayList.isEmpty()) {
                        java.util.concurrent.ExecutorService newFixedThreadPool = java.util.concurrent.Executors.newFixedThreadPool(6);
                        java.util.ArrayList arrayList2 = new java.util.ArrayList();
                        for (final app.nabd.news.Source source2 : arrayList) {
                            for (final app.nabd.news.Source.Feed feed : source2.feeds) {
                                arrayList2.add(newFixedThreadPool.submit(new java.lang.Runnable() { // from class: app.nabd.news.Repo.2.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        java.util.List<app.nabd.news.Article> parse;
                                        try {
                                            java.lang.String sectionOf = app.nabd.news.Catalog.sectionOf(app.nabd.news.Repo.this.ctx, source2, feed);
                                            if (!feed.url.startsWith(app.nabd.news.XTimeline.PREFIX)) {
                                                if (feed.url.startsWith(app.nabd.news.HtmlList.PREFIX)) {
                                                    java.lang.String substring = feed.url.substring(app.nabd.news.HtmlList.PREFIX.length());
                                                    parse = app.nabd.news.HtmlList.parse(app.nabd.news.Http.text(substring), source2, sectionOf, substring);
                                                } else {
                                                    parse = app.nabd.news.Rss.parse(app.nabd.news.Http.text(feed.url), source2, sectionOf);
                                                }
                                            } else {
                                                parse = app.nabd.news.XTimeline.fetch(app.nabd.news.XTimeline.handleOf(feed.url), source2, sectionOf);
                                            }
                                            if (!parse.isEmpty()) {
                                                synchronizedList.addAll(parse);
                                            } else {
                                                synchronizedSet.add(source2.id);
                                            }
                                        } catch (java.lang.Throwable th) {
                                            synchronizedSet.add(source2.id);
                                        }
                                    }
                                }));
                            }
                        }
                        newFixedThreadPool.shutdown();
                        try {
                            newFixedThreadPool.awaitTermination(70L, java.util.concurrent.TimeUnit.SECONDS);
                        } catch (java.lang.InterruptedException e) {
                        }
                    }
                    app.nabd.news.Repo.this.merge(synchronizedList, synchronizedSet, cb);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void merge(java.util.List<app.nabd.news.Article> list, java.util.Set<java.lang.String> set, final app.nabd.news.Repo.Cb cb) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        java.util.HashSet hashSet = new java.util.HashSet();
        synchronized (list) {
            for (app.nabd.news.Article article : list) {
                if (hashSet.add(key(article.link))) {
                    arrayList.add(article);
                }
            }
        }
        if (!arrayList.isEmpty()) {
            for (app.nabd.news.Article article2 : app.nabd.news.Store.loadCache(this.ctx)) {
                if (set.contains(article2.sourceId) && hashSet.add(key(article2.link))) {
                    arrayList.add(article2);
                }
            }
            java.util.Collections.sort(arrayList, BY_DATE);
            if (arrayList.size() > 700) {
                arrayList = new java.util.ArrayList(arrayList.subList(0, 700));
            }
            app.nabd.news.Store.saveCache(this.ctx, arrayList);
            app.nabd.news.Store.setLastFetch(this.ctx, java.lang.System.currentTimeMillis());
            synchronized (this.articles) {
                this.articles.clear();
                this.articles.addAll(arrayList);
                this.version++;
            }
        }
        final boolean z = !arrayList.isEmpty();
        this.loading = false;
        this.main.post(new java.lang.Runnable() { // from class: app.nabd.news.Repo.3
            @Override // java.lang.Runnable
            public void run() {
                app.nabd.news.Repo.Cb cb2 = cb;
                if (cb2 != null) {
                    cb2.done(z);
                }
            }
        });
    }

    private static java.lang.String key(java.lang.String str) {
        java.lang.String trim = str == null ? "" : str.trim();
        int indexOf = trim.indexOf(63);
        return indexOf > 0 ? trim.substring(0, indexOf) : trim;
    }
}
