package app.nabd.news;

import android.text.Html;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Rss {

    private static final Pattern IMG = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern WS = Pattern.compile("[\\s\\u00a0]+");

    public static List<Article> parse(String xml, Source src, String category) {
        List<Article> out = new ArrayList<>();
        if (xml == null || xml.length() == 0) return out;
        int start = xml.indexOf('<');
        if (start > 0) xml = xml.substring(start);
        try {
            XmlPullParser p = Xml.newPullParser();
            p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            p.setInput(new StringReader(xml));
            Article a = null;
            StringBuilder sb = null;
            int ev;
            while ((ev = p.next()) != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG) {
                    String name = local(p.getName());
                    if (name.equals("item") || name.equals("entry")) {
                        a = new Article();
                        a.sourceId = src.id;
                        a.sourceName = src.name;
                        a.category = category;
                        sb = null;
                    } else if (a != null) {
                        if (name.equals("thumbnail") || name.equals("content") || name.equals("enclosure")
                                || name.equals("image") || name.equals("group")) {
                            String u = p.getAttributeValue(null, "url");
                            if (u == null) u = p.getAttributeValue(null, "href");
                            String type = p.getAttributeValue(null, "type");
                            if (u != null && a.imageUrl.length() == 0 && looksLikeImage(u, type)) a.imageUrl = u;
                        }
                        if (name.equals("link")) {
                            String href = p.getAttributeValue(null, "href");
                            if (href != null && a.link.length() == 0) a.link = href;
                        }
                        sb = new StringBuilder();
                    }
                } else if (ev == XmlPullParser.TEXT || ev == XmlPullParser.CDSECT || ev == XmlPullParser.ENTITY_REF) {
                    if (a != null && sb != null && p.getText() != null) sb.append(p.getText());
                } else if (ev == XmlPullParser.END_TAG) {
                    String name = local(p.getName());
                    if ((name.equals("item") || name.equals("entry")) && a != null) {
                        finish(a);
                        if (a.title.length() > 0 && a.link.length() > 0) out.add(a);
                        a = null;
                        sb = null;
                    } else if (a != null && sb != null) {
                        String v = sb.toString();
                        if (name.equals("title")) {
                            if (a.title.length() == 0) a.title = plain(v);
                        } else if (name.equals("link")) {
                            String t = v.trim();
                            if (a.link.length() == 0 && t.startsWith("http")) a.link = t;
                        } else if (name.equals("description") || name.equals("summary") || name.equals("encoded")) {
                            if (a.summary.length() == 0) a.summary = plain(v);
                            if (a.imageUrl.length() == 0) a.imageUrl = firstImg(v);
                        } else if (name.equals("pubDate") || name.equals("date") || name.equals("published")
                                || name.equals("updated") || name.equals("modified") || name.equals("created")) {
                            if (a.publishedAt == 0) a.publishedAt = Dates.parse(v.trim());
                        } else if (name.equals("guid") || name.equals("id")) {
                            if (a.id.length() == 0) a.id = v.trim();
                        }
                        sb = null;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void finish(Article a) {
        a.title = plain(a.title);
        if (a.summary.length() > 260) a.summary = a.summary.substring(0, 260).trim();
        if (a.link.length() == 0 && a.id.startsWith("http")) a.link = a.id;
        if (a.id.length() == 0) a.id = a.link;
        if (a.imageUrl.startsWith("//")) a.imageUrl = "https:" + a.imageUrl;
        if (a.imageUrl.startsWith("http://")) a.imageUrl = "https://" + a.imageUrl.substring(7);
    }

    private static String local(String name) {
        if (name == null) return "";
        int i = name.indexOf(':');
        return i >= 0 ? name.substring(i + 1) : name;
    }

    private static boolean looksLikeImage(String url, String type) {
        if (type != null && type.toLowerCase().contains("image")) return true;
        String u = url.toLowerCase();
        return u.contains(".jpg") || u.contains(".jpeg") || u.contains(".png") || u.contains(".webp")
                || u.contains(".gif") || u.contains("image");
    }

    private static String firstImg(String html) {
        Matcher m = IMG.matcher(html);
        if (m.find()) {
            String u = m.group(1);
            if (u.startsWith("//")) u = "https:" + u;
            return u;
        }
        return "";
    }

    static String plain(String s) {
        if (s == null) return "";
        String out = s;
        if (out.indexOf('<') >= 0) {
            try {
                out = Html.fromHtml(out, Html.FROM_HTML_MODE_LEGACY).toString();
            } catch (Throwable t) {
                out = out.replaceAll("<[^>]+>", " ");
            }
        }
        out = WS.matcher(out).replaceAll(" ").trim();
        return out;
    }
}
