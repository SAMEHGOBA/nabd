package app.nabd.news;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Catalog {

    public static final String CAT_ALL = "all";
    public static final String CAT_EGYPT = "مصر";
    public static final String CAT_WORLD = "عالم";
    public static final String CAT_SPORT = "رياضة";
    public static final String CAT_TECH = "تكنولوجيا";
    public static final String CAT_MONEY = "اقتصاد";

    public static final String[] CATEGORIES = {
            CAT_ALL, CAT_EGYPT, CAT_WORLD, CAT_SPORT, CAT_TECH, CAT_MONEY
    };

    private static List<Source> sources;

    public static synchronized List<Source> sources() {
        if (sources == null) {
            List<Source> l = new ArrayList<>();

            l.add(new Source("almasryalyoum", "المصري اليوم", "م", 0xFF1B5E20)
                    .feed("https://www.almasryalyoum.com/rss/rssfeed", CAT_EGYPT));

            l.add(new Source("masrawy", "مصراوي", "ص", 0xFFB71C1C)
                    .feed("https://www.masrawy.com/rss/feed/204/%D9%85%D8%AD%D8%A7%D9%81%D8%B8%D8%A7%D8%AA", CAT_EGYPT)
                    .feed("https://www.masrawy.com/rss/feed/202/%D8%B9%D8%B1%D8%A8-%D9%88%D8%B9%D8%A7%D9%84%D9%85", CAT_WORLD)
                    .feed("https://www.masrawy.com/rss/feed/206/%D8%A5%D9%82%D8%AA%D8%B5%D8%A7%D8%AF", CAT_MONEY)
                    .feed("https://www.masrawy.com/rss/feed/212/x", CAT_SPORT));

            l.add(new Source("arabi21", "عربي21", "ع", 0xFF6A1B9A)
                    .feed("https://arabi21.com/feed", CAT_WORLD));

            l.add(new Source("hapi", "حابي", "ح", 0xFF00695C)
                    .feed("https://www.hapijournal.com/rss", CAT_MONEY));

            l.add(new Source("aljazeera", "الجزيرة", "ج", 0xFFB8860B)
                    .feed("https://www.aljazeera.net/rss", CAT_WORLD));

            l.add(new Source("bbc", "بي بي سي عربي", "ب", 0xFFC1121F)
                    .feed("https://feeds.bbci.co.uk/arabic/rss.xml", CAT_WORLD));

            l.add(new Source("cnn", "سي إن إن عربي", "س", 0xFF8E0E00)
                    .feed("https://arabic.cnn.com/api/v1/rss/rss.xml", CAT_WORLD));

            l.add(new Source("france24", "فرانس 24", "ف", 0xFF0B3D91)
                    .feed("https://www.france24.com/ar/rss", CAT_WORLD));

            l.add(new Source("dw", "دويتشه فيله", "د", 0xFF1A4C8B)
                    .feed("https://rss.dw.com/rdf/rss-ar-all", CAT_WORLD));

            l.add(new Source("sky", "سكاي نيوز عربية", "ك", 0xFF1565C0)
                    .feed("https://www.skynewsarabia.com/rss", CAT_WORLD));

            l.add(new Source("aawsat", "الشرق الأوسط", "ش", 0xFF37474F)
                    .feed("https://aawsat.com/feed", CAT_WORLD));

            l.add(new Source("rt", "RT عربي", "ر", 0xFF1B7F3B)
                    .feed("https://arabic.rt.com/rss/", CAT_WORLD)
                    .feed("https://arabic.rt.com/rss/sport/", CAT_SPORT));

            l.add(new Source("aitnews", "البوابة التقنية", "ت", 0xFF00695C)
                    .feed("https://www.aitnews.com/feed", CAT_TECH));

            l.add(new Source("arabhardware", "عرب هاردوير", "ه", 0xFFE65100)
                    .feed("https://www.arabhardware.net/feed", CAT_TECH));

            l.add(new Source("iphoneislam", "آي-فون إسلام", "آ", 0xFF455A64)
                    .feed("https://www.iphoneislam.com/feed", CAT_TECH));

            sources = Collections.unmodifiableList(l);
        }
        return sources;
    }

    public static Source byId(String id) {
        if (id == null) return null;
        for (Source s : sources()) if (s.id.equals(id)) return s;
        return null;
    }

    public static String nameOf(String id) {
        Source s = byId(id);
        return s == null ? "" : s.name;
    }

    public static int colorOf(String id) {
        Source s = byId(id);
        return s == null ? 0xFF37474F : s.color;
    }
}
