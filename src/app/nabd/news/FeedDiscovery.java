package app.nabd.news;

/* loaded from: classes.dex */
public class FeedDiscovery {
    private static final java.util.regex.Pattern A_FEED;
    private static final java.util.Map<java.lang.String, java.lang.String> KNOWN;
    private static final java.util.regex.Pattern ALT_LINK = java.util.regex.Pattern.compile("<link[^>]+type=[\"']application/(?:rss|atom)\\+xml[\"'][^>]*>", 2);
    private static final java.util.regex.Pattern HREF = java.util.regex.Pattern.compile("href=[\"']([^\"']+)[\"']", 2);

    public static class Result {
        public java.lang.String feedUrl = "";
        public java.lang.String title = "";
        public int count = 0;
        public java.lang.String error = "";

        public boolean ok() {
            return this.feedUrl.length() > 0 && this.count > 0;
        }
    }

    static {
        java.util.HashMap hashMap = new java.util.HashMap();
        KNOWN = hashMap;
        hashMap.put("bbc.com", "https://feeds.bbci.co.uk/news/rss.xml");
        hashMap.put("bbc.co.uk", "https://feeds.bbci.co.uk/news/rss.xml");
        hashMap.put("cnn.com", "http://rss.cnn.com/rss/edition.rss");
        hashMap.put("reuters.com", "https://www.reutersagency.com/feed/?best-topics=top-news&post_type=best");
        hashMap.put("theguardian.com", "https://www.theguardian.com/world/rss");
        hashMap.put("nytimes.com", "https://rss.nytimes.com/services/xml/rss/nyt/World.xml");
        A_FEED = java.util.regex.Pattern.compile("<a[^>]+href=[\"']([^\"']*(?:rss|feed)[^\"']*)[\"']", 2);
    }

    private static java.lang.String hostOf(java.lang.String str) {
        try {
            java.lang.String host = new java.net.URL(str).getHost();
            if (host == null) {
                return "";
            }
            java.lang.String lowerCase = host.toLowerCase(java.util.Locale.US);
            return lowerCase.startsWith("www.") ? lowerCase.substring(4) : lowerCase;
        } catch (java.lang.Throwable th) {
            return "";
        }
    }

    public static app.nabd.news.FeedDiscovery.Result discover(java.lang.String str) {
        java.lang.String str2;
        java.lang.String str3;
        app.nabd.news.FeedDiscovery.Result result = new app.nabd.news.FeedDiscovery.Result();
        java.lang.String normalize = normalize(str);
        if (normalize == null) {
            result.error = "url";
            return result;
        }
        try {
            str2 = app.nabd.news.Http.text(normalize);
        } catch (java.lang.Throwable th) {
            str2 = null;
        }
        if (str2 != null && isFeed(str2)) {
            app.nabd.news.FeedDiscovery.Result parse = parse(normalize, str2);
            if (parse.count > 0) {
                return parse;
            }
        }
        java.util.ArrayList<java.lang.String> arrayList = new java.util.ArrayList();
        if (str2 != null) {
            java.util.regex.Matcher matcher = ALT_LINK.matcher(str2);
            while (matcher.find()) {
                java.util.regex.Matcher matcher2 = HREF.matcher(matcher.group(0));
                if (matcher2.find()) {
                    add(arrayList, resolve(normalize, matcher2.group(1)));
                }
            }
            if (arrayList.isEmpty()) {
                java.util.regex.Matcher matcher3 = A_FEED.matcher(str2);
                for (int i = 0; matcher3.find() && i < 3; i++) {
                    add(arrayList, resolve(normalize, matcher3.group(1)));
                }
            }
        }
        java.lang.String origin = origin(normalize);
        if (origin != null) {
            java.lang.String[] strArr = {"/feed", "/rss", "/rss.xml", "/feed/", "/?feed=rss2", "/rss/", "/feed.xml", "/atom.xml", "/index.xml", "/news/rss.xml", "/rss.aspx"};
            for (int i2 = 0; i2 < 11; i2++) {
                add(arrayList, origin + strArr[i2]);
            }
            if (origin != null && (str3 = KNOWN.get(hostOf(normalize))) != null) {
                add(arrayList, str3);
            }
        }
        for (java.lang.String str4 : arrayList) {
            try {
                java.lang.String text = app.nabd.news.Http.text(str4);
                if (isFeed(text)) {
                    app.nabd.news.FeedDiscovery.Result parse2 = parse(str4, text);
                    if (parse2.count > 0) {
                        return parse2;
                    }
                } else {
                    continue;
                }
            } catch (java.lang.Throwable th2) {
            }
        }
        if (str2 != null) {
            java.lang.String pageTitle = app.nabd.news.HtmlList.pageTitle(str2);
            java.util.List<app.nabd.news.Article> parse3 = app.nabd.news.HtmlList.parse(str2, new app.nabd.news.Source("probe", pageTitle.length() > 0 ? pageTitle : normalize, "p", 0), "", normalize);
            if (parse3.size() >= 4) {
                app.nabd.news.FeedDiscovery.Result result2 = new app.nabd.news.FeedDiscovery.Result();
                result2.feedUrl = app.nabd.news.HtmlList.PREFIX + normalize;
                result2.title = pageTitle;
                result2.count = parse3.size();
                return result2;
            }
        }
        result.error = str2 == null ? "network" : "none";
        return result;
    }

    private static void add(java.util.List<java.lang.String> list, java.lang.String str) {
        if (str == null || str.length() <= 8 || list.contains(str) || list.size() >= 8) {
            return;
        }
        list.add(str);
    }

    private static app.nabd.news.FeedDiscovery.Result parse(java.lang.String str, java.lang.String str2) {
        app.nabd.news.FeedDiscovery.Result result = new app.nabd.news.FeedDiscovery.Result();
        result.feedUrl = str;
        result.title = app.nabd.news.Rss.channelTitle(str2);
        result.count = app.nabd.news.Rss.parse(str2, new app.nabd.news.Source("probe", "probe", "p", 0), "").size();
        if (result.count == 0) {
            result.error = "empty";
        }
        return result;
    }

    private static boolean isFeed(java.lang.String str) {
        if (str == null || str.length() == 0) {
            return false;
        }
        if (str.length() > 4000) {
            str = str.substring(0, 4000);
        }
        java.lang.String lowerCase = str.toLowerCase();
        return lowerCase.contains("<rss") || lowerCase.contains("<feed") || lowerCase.contains("<rdf:rdf") || (lowerCase.contains("<?xml") && lowerCase.contains("<channel"));
    }

    public static java.lang.String normalize(java.lang.String str) {
        if (str == null) {
            return null;
        }
        java.lang.String trim = str.trim();
        if (trim.length() < 4 || trim.contains(" ")) {
            return null;
        }
        if (!trim.startsWith("http://") && !trim.startsWith("https://")) {
            if (!trim.contains(".")) {
                return null;
            }
            trim = "https://" + trim;
        }
        try {
            java.net.URL url = new java.net.URL(trim);
            if (url.getHost() != null) {
                if (url.getHost().length() >= 3) {
                    return trim;
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String origin(java.lang.String str) {
        try {
            java.net.URL url = new java.net.URL(str);
            return url.getProtocol() + "://" + url.getHost() + (url.getPort() > 0 ? ":" + url.getPort() : "");
        } catch (java.lang.Throwable th) {
            return null;
        }
    }

    private static java.lang.String resolve(java.lang.String str, java.lang.String str2) {
        if (str2 == null) {
            return null;
        }
        java.lang.String trim = str2.trim();
        if (trim.startsWith("http://") || trim.startsWith("https://")) {
            return trim;
        }
        if (trim.startsWith("//")) {
            return "https:" + trim;
        }
        java.lang.String origin = origin(str);
        if (origin == null) {
            return null;
        }
        if (trim.startsWith("/")) {
            return origin + trim;
        }
        int lastIndexOf = str.lastIndexOf(47);
        return lastIndexOf > 8 ? str.substring(0, lastIndexOf + 1) + trim : origin + "/" + trim;
    }
}
