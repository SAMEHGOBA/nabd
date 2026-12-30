package app.nabd.news;

/* loaded from: classes.dex */
public class Extractor {
    private static final java.util.regex.Pattern P = java.util.regex.Pattern.compile("<p[^>]*>(.*?)</p>", 34);
    private static final java.util.regex.Pattern OG = java.util.regex.Pattern.compile("<meta[^>]+(?:property|name)=[\"']og:title[\"'][^>]+content=[\"']([^\"']+)[\"']", 2);
    private static final java.util.regex.Pattern BODY = java.util.regex.Pattern.compile("<body[^>]*>(.*?)</body>", 34);

    public static java.lang.String toHtml(java.lang.String str, java.lang.String str2, java.lang.String str3, java.lang.String str4, boolean z) {
        int lastIndexOf;
        if (str == null) {
            str = "";
        }
        java.lang.String replaceAll = str.replaceAll("(?is)<script.*?</script>", " ").replaceAll("(?is)<style.*?</style>", " ").replaceAll("(?is)<noscript.*?</noscript>", " ").replaceAll("(?is)<svg.*?</svg>", " ").replaceAll("(?is)<iframe.*?</iframe>", " ").replaceAll("(?is)<form.*?</form>", " ").replaceAll("(?s)<!--.*?-->", " ");
        java.lang.String trim = str2 != null ? str2.trim() : "";
        if (trim.length() < 8) {
            java.util.regex.Matcher matcher = OG.matcher(replaceAll);
            if (matcher.find()) {
                java.lang.String plain = app.nabd.news.Rss.plain(matcher.group(1));
                if (plain.length() > 12) {
                    trim = plain;
                }
            }
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        java.util.LinkedHashSet linkedHashSet = new java.util.LinkedHashSet();
        java.util.regex.Matcher matcher2 = P.matcher(replaceAll);
        while (matcher2.find()) {
            java.lang.String plain2 = app.nabd.news.Rss.plain(matcher2.group(1));
            if (plain2.length() >= 60) {
                if (linkedHashSet.add(plain2)) {
                    arrayList.add(plain2);
                }
                if (arrayList.size() >= 90) {
                    break;
                }
            }
        }
        if (arrayList.size() < 3) {
            java.util.regex.Matcher matcher3 = BODY.matcher(replaceAll);
            if (matcher3.find()) {
                replaceAll = matcher3.group(1);
            }
            java.lang.String plain3 = app.nabd.news.Rss.plain(replaceAll);
            arrayList.clear();
            linkedHashSet.clear();
            int i = 0;
            while (i < plain3.length() && arrayList.size() < 60) {
                int min = java.lang.Math.min(plain3.length(), i + 320);
                if (min < plain3.length() && (lastIndexOf = plain3.lastIndexOf(". ", min)) > i + 120) {
                    min = lastIndexOf + 1;
                }
                java.lang.String trim2 = plain3.substring(i, min).trim();
                if (trim2.length() > 40 && linkedHashSet.add(trim2)) {
                    arrayList.add(trim2);
                }
                i = min;
            }
        }
        java.lang.String str5 = z ? "#EEF3F9" : "#0E1B2C";
        java.lang.String str6 = z ? "#94A5B8" : "#62748A";
        java.lang.String str7 = z ? "#1E2A3A" : "#E4E9F0";
        java.lang.String str8 = z ? "#4FB3D9" : "#0B5D7A";
        java.lang.StringBuilder sb = new java.lang.StringBuilder(4096);
        sb.append("<!doctype html><html dir=\"rtl\" lang=\"ar\"><head><meta charset=\"utf-8\">").append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">").append("<style>").append("body{margin:0;padding:18px 18px 40px;background:transparent;color:").append(str5).append(";font-family:'Almarai',-apple-system,'Segoe UI',Roboto,sans-serif;font-size:17px;line-height:1.95}").append("h1{font-size:21px;line-height:1.6;margin:0 0 10px;font-weight:700}").append(".meta{color:").append(str6).append(";font-size:12.5px;margin-bottom:18px;padding-bottom:14px;border-bottom:1px solid ").append(str7).append("}").append(".meta b{color:").append(str8).append(";font-weight:700}").append("p{margin:0 0 15px;text-align:right}").append("footer{margin-top:26px;padding-top:14px;border-top:1px solid ").append(str7).append(";color:").append(str6).append(";font-size:12.5px;line-height:1.8}").append("footer a{color:").append(str8).append(";text-decoration:none}").append("</style></head><body>");
        sb.append("<h1>").append(esc(trim)).append("</h1>");
        sb.append("<div class=\"meta\"><b>").append(esc(str3)).append("</b> &middot; نسخة محفوظة للقراءة دون اتصال</div>");
        if (arrayList.isEmpty()) {
            sb.append("<p>لم نتمكن من استخراج نص هذا الخبر. افتح النسخة الأصلية من الزر أعلى الصفحة.</p>");
        } else {
            java.util.Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                sb.append("<p>").append(esc((java.lang.String) it.next())).append("</p>");
            }
        }
        sb.append("<footer>النص أعلاه مقتطف من صفحة الخبر لدى ").append(esc(str3)).append("، وجميع الحقوق لناشرها.<br>الأصل: <a href=\"").append(esc(str4)).append("\">").append(esc(str4)).append("</a></footer>");
        sb.append("</body></html>");
        return sb.toString();
    }

    private static java.lang.String esc(java.lang.String str) {
        return str == null ? "" : str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
