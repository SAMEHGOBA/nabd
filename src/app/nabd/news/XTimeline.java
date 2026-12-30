package app.nabd.news;

/* loaded from: classes.dex */
public class XTimeline {
    public static final java.lang.String PREFIX = "x:";

    public static java.lang.String feedUrl(java.lang.String str) {
        return PREFIX + str;
    }

    public static java.lang.String handleOf(java.lang.String str) {
        return (str == null || !str.startsWith(PREFIX)) ? "" : str.substring(PREFIX.length());
    }

    public static java.lang.String pageUrl(java.lang.String str) {
        return "https://syndication.twitter.com/srv/timeline-profile/screen-name/" + str;
    }

    public static java.lang.String handleFromInput(java.lang.String str) {
        int indexOf;
        if (str == null) {
            return null;
        }
        java.lang.String trim = str.trim();
        if (trim.length() == 0) {
            return null;
        }
        if (trim.startsWith("@")) {
            java.lang.String trim2 = trim.substring(1).trim();
            if (trim2.length() <= 0 || !trim2.matches("[A-Za-z0-9_]{1,15}")) {
                return null;
            }
            return trim2;
        }
        if (!trim.contains(".") && !trim.contains("/") && !trim.contains(":")) {
            if (trim.matches("[A-Za-z0-9_]{1,15}")) {
                return trim;
            }
            return null;
        }
        java.lang.String lowerCase = trim.toLowerCase(java.util.Locale.US);
        if (lowerCase.contains("x.com/")) {
            indexOf = lowerCase.indexOf("x.com/") + 6;
        } else {
            indexOf = lowerCase.contains("twitter.com/") ? lowerCase.indexOf("twitter.com/") + 12 : -1;
        }
        if (indexOf < 0) {
            return null;
        }
        java.lang.String substring = trim.substring(indexOf);
        int indexOf2 = substring.indexOf(63);
        if (indexOf2 >= 0) {
            substring = substring.substring(0, indexOf2);
        }
        int indexOf3 = substring.indexOf(47);
        if (indexOf3 >= 0) {
            substring = substring.substring(0, indexOf3);
        }
        java.lang.String trim3 = substring.trim();
        if (trim3.startsWith("@")) {
            trim3 = trim3.substring(1);
        }
        if (trim3.length() <= 0 || !trim3.matches("[A-Za-z0-9_]{1,15}")) {
            return null;
        }
        return trim3;
    }

    public static java.util.List<app.nabd.news.Article> fetch(java.lang.String str, app.nabd.news.Source source, java.lang.String str2) {
        int indexOf;
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (str == null || str.length() == 0) {
            return arrayList;
        }
        try {
            java.lang.String text = app.nabd.news.Http.text(pageUrl(str));
            if (text == null || (indexOf = text.indexOf("__NEXT_DATA__")) < 0) {
                return arrayList;
            }
            int indexOf2 = text.indexOf(62, indexOf);
            int indexOf3 = text.indexOf("</script>", indexOf2);
            if (indexOf2 < 0 || indexOf3 < 0) {
                return arrayList;
            }
            try {
                collect(new org.json.JSONTokener(text.substring(indexOf2 + 1, indexOf3)).nextValue(), str, source, str2, arrayList, new java.util.HashSet(), 0);
            } catch (java.lang.Throwable th) {
            }
            return arrayList;
        } catch (java.lang.Throwable th2) {
            return arrayList;
        }
    }

    private static void collect(java.lang.Object obj, java.lang.String str, app.nabd.news.Source source, java.lang.String str2, java.util.List<app.nabd.news.Article> list, java.util.Set<java.lang.String> set, int i) {
        if (obj == null || i > 24 || list.size() >= 40) {
            return;
        }
        if (!(obj instanceof org.json.JSONObject)) {
            if (obj instanceof org.json.JSONArray) {
                org.json.JSONArray jSONArray = (org.json.JSONArray) obj;
                for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                    collect(jSONArray.opt(i2), str, source, str2, list, set, i + 1);
                }
                return;
            }
            return;
        }
        org.json.JSONObject jSONObject = (org.json.JSONObject) obj;
        java.lang.String optString = jSONObject.optString("full_text", "");
        if (optString.length() == 0) {
            optString = jSONObject.optString("text", "");
        }
        java.lang.String optString2 = jSONObject.optString("id_str", "");
        if (optString2.length() == 0) {
            optString2 = jSONObject.optString("rest_id", "");
        }
        if (optString.length() > 4 && optString.length() < 2000) {
            java.lang.StringBuilder append = new java.lang.StringBuilder().append("https://x.com/").append(str).append("/status/");
            if (optString2.length() <= 0) {
                optString2 = java.lang.Integer.toHexString(optString.hashCode());
            }
            java.lang.String sb = append.append(optString2).toString();
            if (!set.contains(sb)) {
                set.add(sb);
                app.nabd.news.Article article = new app.nabd.news.Article();
                article.id = sb;
                article.link = sb;
                article.title = headline(optString);
                article.summary = optString;
                article.sourceId = source.id;
                article.sourceName = source.name;
                article.category = str2;
                article.publishedAt = parseDate(jSONObject.optString("created_at", ""));
                java.lang.String firstImage = firstImage(jSONObject);
                if (firstImage != null) {
                    article.imageUrl = firstImage;
                }
                list.add(article);
            }
        }
        org.json.JSONArray names = jSONObject.names();
        if (names == null) {
            return;
        }
        for (int i3 = 0; i3 < names.length(); i3++) {
            java.lang.Object opt = jSONObject.opt(names.optString(i3));
            if ((opt instanceof org.json.JSONObject) || (opt instanceof org.json.JSONArray)) {
                collect(opt, str, source, str2, list, set, i + 1);
            }
        }
    }

    private static java.lang.String headline(java.lang.String str) {
        java.lang.String trim = str.replace("\r", " ").replace("\n", " ").trim();
        return trim.length() > 110 ? trim.substring(0, 110).trim() + "…" : trim;
    }

    private static java.lang.String firstImage(org.json.JSONObject jSONObject) {
        java.lang.String optString = jSONObject.optString("media_url_https", "");
        if (optString.startsWith("http")) {
            return optString;
        }
        java.lang.String optString2 = jSONObject.optString("media_url", "");
        if (optString2.startsWith("http")) {
            return optString2;
        }
        return null;
    }

    private static long parseDate(java.lang.String str) {
        if (str == null || str.length() == 0) {
            return 0L;
        }
        try {
            java.util.Date parse = new java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", java.util.Locale.US).parse(str);
            if (parse != null) {
                return parse.getTime();
            }
        } catch (java.lang.Exception e) {
        }
        return app.nabd.news.Dates.parse(str);
    }
}
