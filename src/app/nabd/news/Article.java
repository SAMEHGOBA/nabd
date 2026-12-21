package app.nabd.news;

import org.json.JSONObject;

public class Article {
    public String id = "";
    public String title = "";
    public String link = "";
    public String summary = "";
    public String imageUrl = "";
    public String sourceId = "";
    public String sourceName = "";
    public String category = "";
    public long publishedAt = 0L;

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id);
            o.put("title", title);
            o.put("link", link);
            o.put("summary", summary);
            o.put("image", imageUrl);
            o.put("sid", sourceId);
            o.put("sname", sourceName);
            o.put("cat", category);
            o.put("ts", publishedAt);
        } catch (Exception ignored) {
        }
        return o;
    }

    public static Article fromJson(JSONObject o) {
        Article a = new Article();
        a.id = o.optString("id", "");
        a.title = o.optString("title", "");
        a.link = o.optString("link", "");
        a.summary = o.optString("summary", "");
        a.imageUrl = o.optString("image", "");
        a.sourceId = o.optString("sid", "");
        a.sourceName = o.optString("sname", "");
        a.category = o.optString("cat", "");
        a.publishedAt = o.optLong("ts", 0L);
        return a;
    }
}
