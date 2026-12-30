package app.nabd.news;

/* loaded from: classes.dex */
public class HtmlList {
    public static final java.lang.String PREFIX = "html:";
    private static final java.util.regex.Pattern A = java.util.regex.Pattern.compile("<a\\s[^>]*href=[\"']([^\"']+)[\"'][^>]*>(.*?)</a>", 34);
    private static final java.util.regex.Pattern TITLE = java.util.regex.Pattern.compile("<title[^>]*>(.*?)</title>", 34);
    private static final java.util.regex.Pattern TAGS = java.util.regex.Pattern.compile("<[^>]+>");
    private static final java.util.regex.Pattern WS = java.util.regex.Pattern.compile("[\\s\\u00a0]+");
    private static final java.lang.String[] SKIP = {"javascript:", "mailto:", "tel:", "#", "/video", "/videos", "/live", "/tag/", "/tags/", "/author", "/search", "/login", "/signin", "/register", "/subscribe", "/privacy", "/terms", "/contact", "/about", "/rss", "/feed", "/newsletter", "/advert", "/facebook", "/twitter", "/x.com", "/whatsapp", "/instagram", "/youtube", "/tiktok"};

    public static java.lang.String pageTitle(java.lang.String str) {
        if (str == null) {
            return "";
        }
        java.util.regex.Matcher matcher = TITLE.matcher(str);
        if (!matcher.find()) {
            return "";
        }
        return clean(matcher.group(1));
    }

    public static java.util.List<app.nabd.news.Article> parse(java.lang.String str, app.nabd.news.Source source, java.lang.String str2, java.lang.String str3) {
        java.lang.String absolute;
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (str == null || str.length() == 0) {
            return arrayList;
        }
        java.util.HashSet hashSet = new java.util.HashSet();
        java.util.regex.Matcher matcher = A.matcher(str);
        while (matcher.find() && arrayList.size() < 40) {
            boolean z = true;
            java.lang.String group = matcher.group(1);
            java.lang.String clean = clean(matcher.group(2));
            if (group != null && clean != null && (absolute = absolute(str3, group)) != null) {
                java.lang.String lowerCase = absolute.toLowerCase(java.util.Locale.US);
                java.lang.String[] strArr = SKIP;
                int length = strArr.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        z = false;
                        break;
                    }
                    if (lowerCase.contains(strArr[i])) {
                        break;
                    }
                    i++;
                }
                if (!z && clean.length() >= 28 && clean.length() <= 220 && clean.indexOf(32) >= 0 && !hashSet.contains(absolute)) {
                    hashSet.add(absolute);
                    app.nabd.news.Article article = new app.nabd.news.Article();
                    article.id = absolute;
                    article.link = absolute;
                    article.title = clean;
                    article.summary = "";
                    article.sourceId = source.id;
                    article.sourceName = source.name;
                    article.category = str2;
                    article.publishedAt = 0L;
                    arrayList.add(article);
                }
            }
        }
        return arrayList;
    }

    private static java.lang.String clean(java.lang.String str) {
        java.lang.String replaceAll = TAGS.matcher(str).replaceAll(" ");
        try {
            replaceAll = android.text.Html.fromHtml(replaceAll).toString();
        } catch (java.lang.Throwable th) {
        }
        return WS.matcher(replaceAll).replaceAll(" ").trim();
    }

    private static java.lang.String absolute(java.lang.String str, java.lang.String str2) {
        java.lang.String trim = str2.trim();
        if (trim.length() == 0) {
            return null;
        }
        if (trim.startsWith("http://") || trim.startsWith("https://")) {
            return trim;
        }
        try {
            java.net.URL url = new java.net.URL(str);
            java.lang.String str3 = url.getProtocol() + "://" + url.getHost();
            return trim.startsWith("//") ? "https:" + trim : trim.startsWith("/") ? str3 + trim : str3 + "/" + trim;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }
}
