package app.nabd.news;

/* loaded from: classes.dex */
public class Row {
    public static final int ARTICLE = 0;
    public static final int HEADER = 1;
    public final app.nabd.news.Article article;
    public final int color;
    public final int count;
    public final java.lang.String initial;
    public final java.lang.String title;
    public final int type;

    private Row(int i, app.nabd.news.Article article, java.lang.String str, java.lang.String str2, int i2, int i3) {
        this.type = i;
        this.article = article;
        this.title = str;
        this.initial = str2;
        this.color = i2;
        this.count = i3;
    }

    public static app.nabd.news.Row of(app.nabd.news.Article article) {
        return new app.nabd.news.Row(0, article, "", "", 0, 0);
    }

    public static app.nabd.news.Row header(java.lang.String str, java.lang.String str2, int i, int i2) {
        return new app.nabd.news.Row(1, null, str, str2, i, i2);
    }
}
