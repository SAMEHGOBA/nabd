package app.nabd.news;

/* loaded from: classes.dex */
public class Rss {
    private static final java.util.regex.Pattern IMG = java.util.regex.Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", 2);
    private static final java.util.regex.Pattern WS = java.util.regex.Pattern.compile("[\\s\\u00a0]+");

    /* JADX WARN: Code restructure failed: missing block: B:26:0x01ee, code lost:
    
        if (r3 == null) goto L151;
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x01f4, code lost:
    
        if (r1.getText() == null) goto L152;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x01f6, code lost:
    
        r3.append(r1.getText());
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.util.List<app.nabd.news.Article> parse(java.lang.String r9, app.nabd.news.Source r10, java.lang.String r11) {
        /*
            Method dump skipped, instructions count: 515
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: app.nabd.news.Rss.parse(java.lang.String, app.nabd.news.Source, java.lang.String):java.util.List");
    }

    private static void finish(app.nabd.news.Article article) {
        article.title = plain(article.title);
        if (article.summary.length() > 260) {
            article.summary = article.summary.substring(0, 260).trim();
        }
        if (article.link.length() == 0 && article.id.startsWith("http")) {
            article.link = article.id;
        }
        if (article.id.length() == 0) {
            article.id = article.link;
        }
        if (article.imageUrl.startsWith("//")) {
            article.imageUrl = "https:" + article.imageUrl;
        }
        if (article.imageUrl.startsWith("http://")) {
            article.imageUrl = "https://" + article.imageUrl.substring(7);
        }
    }

    public static java.lang.String channelTitle(java.lang.String str) {
        if (str == null || str.length() == 0) {
            return "";
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("<channel[^>]*>.*?<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", 34).matcher(str);
        if (matcher.find()) {
            java.lang.String plain = plain(matcher.group(1));
            if (plain.length() > 0) {
                return plain;
            }
        }
        java.util.regex.Matcher matcher2 = java.util.regex.Pattern.compile("<title[^>]*>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", 34).matcher(str);
        return matcher2.find() ? plain(matcher2.group(1)) : "";
    }

    private static java.lang.String local(java.lang.String str) {
        if (str == null) {
            return "";
        }
        int indexOf = str.indexOf(58);
        return indexOf >= 0 ? str.substring(indexOf + 1) : str;
    }

    private static boolean looksLikeImage(java.lang.String str, java.lang.String str2) {
        if (str2 != null && str2.toLowerCase().contains("image")) {
            return true;
        }
        java.lang.String lowerCase = str.toLowerCase();
        return lowerCase.contains(".jpg") || lowerCase.contains(".jpeg") || lowerCase.contains(".png") || lowerCase.contains(".webp") || lowerCase.contains(".gif") || lowerCase.contains("image");
    }

    private static java.lang.String firstImg(java.lang.String str) {
        java.util.regex.Matcher matcher = IMG.matcher(str);
        if (matcher.find()) {
            java.lang.String group = matcher.group(1);
            return group.startsWith("//") ? "https:" + group : group;
        }
        return "";
    }

    static java.lang.String plain(java.lang.String str) {
        if (str == null) {
            return "";
        }
        for (int i = 0; i < 3 && (str.indexOf(60) >= 0 || str.indexOf(38) >= 0); i++) {
            try {
                str = android.text.Html.fromHtml(str, 0).toString();
            } catch (java.lang.Throwable th) {
                str = str.replaceAll("<[^>]+>", " ");
            }
        }
        return WS.matcher(str).replaceAll(" ").trim();
    }
}
