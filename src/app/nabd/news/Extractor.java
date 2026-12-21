package app.nabd.news;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Extractor {

    private static final Pattern P = Pattern.compile("<p[^>]*>(.*?)</p>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern OG = Pattern.compile(
            "<meta[^>]+(?:property|name)=[\"']og:title[\"'][^>]+content=[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern BODY = Pattern.compile("<body[^>]*>(.*?)</body>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public static String toHtml(String page, String title, String source, String link, boolean dark) {
        String clean = page == null ? "" : page;
        clean = clean.replaceAll("(?is)<script.*?</script>", " ");
        clean = clean.replaceAll("(?is)<style.*?</style>", " ");
        clean = clean.replaceAll("(?is)<noscript.*?</noscript>", " ");
        clean = clean.replaceAll("(?is)<svg.*?</svg>", " ");
        clean = clean.replaceAll("(?is)<iframe.*?</iframe>", " ");
        clean = clean.replaceAll("(?is)<form.*?</form>", " ");
        clean = clean.replaceAll("(?s)<!--.*?-->", " ");

        String heading = title;
        Matcher og = OG.matcher(clean);
        if (og.find()) {
            String t = Rss.plain(og.group(1));
            if (t.length() > 12) heading = t;
        }

        List<String> paras = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        Matcher m = P.matcher(clean);
        while (m.find()) {
            String text = Rss.plain(m.group(1));
            if (text.length() < 60) continue;
            if (seen.add(text)) paras.add(text);
            if (paras.size() >= 90) break;
        }
        if (paras.size() < 3) {
            Matcher b = BODY.matcher(clean);
            String body = b.find() ? b.group(1) : clean;
            String text = Rss.plain(body);
            paras.clear();
            seen.clear();
            int i = 0;
            while (i < text.length() && paras.size() < 60) {
                int end = Math.min(text.length(), i + 320);
                if (end < text.length()) {
                    int dot = text.lastIndexOf(". ", end);
                    if (dot > i + 120) end = dot + 1;
                }
                String chunk = text.substring(i, end).trim();
                if (chunk.length() > 40 && seen.add(chunk)) paras.add(chunk);
                i = end;
            }
        }

        String fg = dark ? "#EEF3F9" : "#0E1B2C";
        String sub = dark ? "#94A5B8" : "#62748A";
        String rule = dark ? "#1E2A3A" : "#E4E9F0";
        String accent = dark ? "#4FB3D9" : "#0B5D7A";

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!doctype html><html dir=\"rtl\" lang=\"ar\"><head><meta charset=\"utf-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                .append("<style>")
                .append("body{margin:0;padding:18px 18px 40px;background:transparent;color:").append(fg)
                .append(";font-family:'Almarai',-apple-system,'Segoe UI',Roboto,sans-serif;font-size:17px;line-height:1.95}")
                .append("h1{font-size:21px;line-height:1.6;margin:0 0 10px;font-weight:700}")
                .append(".meta{color:").append(sub).append(";font-size:12.5px;margin-bottom:18px;padding-bottom:14px;border-bottom:1px solid ").append(rule).append("}")
                .append(".meta b{color:").append(accent).append(";font-weight:700}")
                .append("p{margin:0 0 15px;text-align:justify}")
                .append("footer{margin-top:26px;padding-top:14px;border-top:1px solid ").append(rule)
                .append(";color:").append(sub).append(";font-size:12.5px;line-height:1.8}")
                .append("footer a{color:").append(accent).append(";text-decoration:none}")
                .append("</style></head><body>");
        sb.append("<h1>").append(esc(heading)).append("</h1>");
        sb.append("<div class=\"meta\"><b>").append(esc(source)).append("</b> &middot; نسخة محفوظة للقراءة دون اتصال</div>");
        if (paras.isEmpty()) {
            sb.append("<p>لم نتمكن من استخراج نص هذا الخبر. افتح النسخة الأصلية من الزر أعلى الصفحة.</p>");
        } else {
            for (String p : paras) sb.append("<p>").append(esc(p)).append("</p>");
        }
        sb.append("<footer>النص أعلاه مقتطف من صفحة الخبر لدى ").append(esc(source))
                .append("، وجميع الحقوق لناشرها.<br>الأصل: <a href=\"").append(esc(link)).append("\">")
                .append(esc(link)).append("</a></footer>");
        sb.append("</body></html>");
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
