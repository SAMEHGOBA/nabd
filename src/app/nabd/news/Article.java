package app.nabd.news;

/* loaded from: classes.dex */
public class Article {
    public java.lang.String id = "";
    public java.lang.String title = "";
    public java.lang.String link = "";
    public java.lang.String summary = "";
    public java.lang.String imageUrl = "";
    public java.lang.String sourceId = "";
    public java.lang.String sourceName = "";
    public java.lang.String category = "";
    public long publishedAt = 0;
    public int alsoCount = 0;
    public java.lang.String alsoNames = "";

    public org.json.JSONObject toJson() {
        org.json.JSONObject jSONObject = new org.json.JSONObject();
        try {
            jSONObject.put("id", this.id);
            jSONObject.put("title", this.title);
            jSONObject.put("link", this.link);
            jSONObject.put("summary", this.summary);
            jSONObject.put("image", this.imageUrl);
            jSONObject.put("sid", this.sourceId);
            jSONObject.put("sname", this.sourceName);
            jSONObject.put("cat", this.category);
            jSONObject.put("ts", this.publishedAt);
        } catch (java.lang.Exception e) {
        }
        return jSONObject;
    }

    public app.nabd.news.Article copy() {
        app.nabd.news.Article article = new app.nabd.news.Article();
        article.id = this.id;
        article.title = this.title;
        article.link = this.link;
        article.summary = this.summary;
        article.imageUrl = this.imageUrl;
        article.sourceId = this.sourceId;
        article.sourceName = this.sourceName;
        article.category = this.category;
        article.publishedAt = this.publishedAt;
        article.alsoCount = this.alsoCount;
        article.alsoNames = this.alsoNames;
        return article;
    }

    public static app.nabd.news.Article fromJson(org.json.JSONObject jSONObject) {
        app.nabd.news.Article article = new app.nabd.news.Article();
        article.id = jSONObject.optString("id", "");
        article.title = jSONObject.optString("title", "");
        article.link = jSONObject.optString("link", "");
        article.summary = jSONObject.optString("summary", "");
        article.imageUrl = jSONObject.optString("image", "");
        article.sourceId = jSONObject.optString("sid", "");
        article.sourceName = jSONObject.optString("sname", "");
        article.category = jSONObject.optString("cat", "");
        article.publishedAt = jSONObject.optLong("ts", 0L);
        return article;
    }
}
