package app.nabd.news;

/* loaded from: classes.dex */
public class Source {
    public final int color;
    public final java.util.List<app.nabd.news.Source.Feed> feeds = new java.util.ArrayList();
    public final java.lang.String id;
    public final java.lang.String initial;
    public final java.lang.String name;

    public Source(java.lang.String str, java.lang.String str2, java.lang.String str3, int i) {
        this.id = str;
        this.name = str2;
        this.initial = str3;
        this.color = i;
    }

    public app.nabd.news.Source feed(java.lang.String str, java.lang.String str2) {
        this.feeds.add(new app.nabd.news.Source.Feed(str, str2));
        return this;
    }

    public static class Feed {
        public final java.lang.String category;
        public final java.lang.String url;

        public Feed(java.lang.String str, java.lang.String str2) {
            this.url = str;
            this.category = str2;
        }
    }
}
