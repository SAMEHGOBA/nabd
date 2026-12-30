package app.nabd.news;

/* loaded from: classes.dex */
public class Catalog {
    public static final java.lang.String CAT_ALL = "all";
    private static java.util.List<app.nabd.news.Source> sources;
    public static final java.lang.String CAT_EGYPT = "مصر";
    public static final java.lang.String CAT_WORLD = "عالم";
    public static final java.lang.String CAT_SPORT = "رياضة";
    public static final java.lang.String CAT_TECH = "تكنولوجيا";
    public static final java.lang.String CAT_MONEY = "اقتصاد";
    public static final java.lang.String CAT_AI = "ذكاء اصطناعي";
    public static final java.lang.String[] DEFAULT_SECTIONS = {CAT_EGYPT, CAT_WORLD, CAT_SPORT, CAT_TECH, CAT_MONEY, CAT_AI};

    public static synchronized java.util.List<app.nabd.news.Source> sources() {
        java.util.List<app.nabd.news.Source> list;
        synchronized (app.nabd.news.Catalog.class) {
            if (sources == null) {
                java.util.ArrayList arrayList = new java.util.ArrayList();
                arrayList.add(new app.nabd.news.Source("almasryalyoum", "المصري اليوم", "م", -14983648).feed("https://www.almasryalyoum.com/rss/rssfeed", CAT_EGYPT));
                arrayList.add(new app.nabd.news.Source("masrawy", "مصراوي", "ص", -4776932).feed("https://www.masrawy.com/rss/feed/204/%D9%85%D8%AD%D8%A7%D9%81%D8%B8%D8%A7%D8%AA", CAT_EGYPT).feed("https://www.masrawy.com/rss/feed/202/%D8%B9%D8%B1%D8%A8-%D9%88%D8%B9%D8%A7%D9%84%D9%85", CAT_WORLD).feed("https://www.masrawy.com/rss/feed/206/%D8%A5%D9%82%D8%AA%D8%B5%D8%A7%D8%AF", CAT_MONEY).feed("https://www.masrawy.com/rss/feed/212/x", CAT_SPORT));
                arrayList.add(new app.nabd.news.Source("arabi21", "عربي21", "ع", -9823334).feed("https://arabi21.com/feed", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("hapi", "حابي", "ح", -16750244).feed("https://www.hapijournal.com/rss", CAT_MONEY));
                arrayList.add(new app.nabd.news.Source("aljazeera", "الجزيرة", "ج", -4684277).feed("https://www.aljazeera.net/rss", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("bbc", "بي بي سي عربي", "ب", -4124129).feed("https://feeds.bbci.co.uk/arabic/rss.xml", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("cnn", "سي إن إن عربي", "س", -7467520).feed("https://arabic.cnn.com/api/v1/rss/rss.xml", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("france24", "فرانس 24", "ف", -16040559).feed("https://www.france24.com/ar/rss", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("dw", "دويتشه فيله", "د", -15053685).feed("https://rss.dw.com/rdf/rss-ar-all", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("sky", "سكاي نيوز عربية", "ك", -15374912).feed("https://www.skynewsarabia.com/rss", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("aawsat", "الشرق الأوسط", "ش", -13154481).feed("https://aawsat.com/feed", CAT_WORLD));
                arrayList.add(new app.nabd.news.Source("rt", "RT عربي", "ر", -14975173).feed("https://arabic.rt.com/rss/", CAT_WORLD).feed("https://arabic.rt.com/rss/sport/", CAT_SPORT));
                arrayList.add(new app.nabd.news.Source("aitnews", "البوابة التقنية", "ت", -16750244).feed("https://www.aitnews.com/feed", CAT_TECH));
                arrayList.add(new app.nabd.news.Source("arabhardware", "عرب هاردوير", "ه", -1683200).feed("https://www.arabhardware.net/feed", CAT_TECH));
                arrayList.add(new app.nabd.news.Source("iphoneislam", "آي-فون إسلام", "آ", -12232092).feed("https://www.iphoneislam.com/feed", CAT_TECH));
                arrayList.add(new app.nabd.news.Source("deepmind", "جوجل — ذكاء اصطناعي", "ج", -12417548).feed("https://blog.google/technology/ai/rss/", CAT_AI));
                arrayList.add(new app.nabd.news.Source("huggingface", "هَغِنغ فيس", "ه", -4684277).feed("https://huggingface.co/blog/feed.xml", CAT_AI));
                arrayList.add(new app.nabd.news.Source("mitai", "إم آي تي — ذكاء اصطناعي", "م", -7714040).feed("https://news.mit.edu/rss/topic/artificial-intelligence2", CAT_AI));
                arrayList.add(new app.nabd.news.Source("arsai", "آرس تكنيكا — ذكاء اصطناعي", "آ", -4124129).feed("https://arstechnica.com/ai/feed/", CAT_AI));
                arrayList.add(new app.nabd.news.Source("wiredai", "وايرد — ذكاء اصطناعي", "و", -15066598).feed("https://www.wired.com/feed/tag/ai/latest/rss", CAT_AI));
                arrayList.add(new app.nabd.news.Source("techreviewai", "تكنولوجي ريفيو — ذكاء اصطناعي", "ر", -5039333).feed("https://www.technologyreview.com/topic/artificial-intelligence/feed", CAT_AI));
                arrayList.add(new app.nabd.news.Source("bbcai", "بي بي سي عربي — علوم وتكنولوجيا", "ع", -16032390).feed("https://feeds.bbci.co.uk/arabic/scienceandtech/rss.xml", CAT_AI));
                arrayList.add(new app.nabd.news.Source("tcai", "تِك كرانش — ذكاء اصطناعي", "ت", -13730510).feed("https://techcrunch.com/category/artificial-intelligence/feed/", CAT_AI));
                sources = java.util.Collections.unmodifiableList(arrayList);
            }
            list = sources;
        }
        return list;
    }

    public static java.util.List<app.nabd.news.Source> allSources(android.content.Context context) {
        java.util.ArrayList arrayList = new java.util.ArrayList(sources());
        arrayList.addAll(app.nabd.news.Store.customSources(context));
        return arrayList;
    }

    public static app.nabd.news.Source byId(java.lang.String str) {
        if (str == null) {
            return null;
        }
        for (app.nabd.news.Source source : sources()) {
            if (source.id.equals(str)) {
                return source;
            }
        }
        return null;
    }

    public static app.nabd.news.Source byId(android.content.Context context, java.lang.String str) {
        app.nabd.news.Source byId = byId(str);
        if (byId != null) {
            return byId;
        }
        if (str == null) {
            return null;
        }
        for (app.nabd.news.Source source : app.nabd.news.Store.customSources(context)) {
            if (source.id.equals(str)) {
                return source;
            }
        }
        return null;
    }

    public static java.lang.String nameOf(android.content.Context context, java.lang.String str) {
        app.nabd.news.Source byId = byId(context, str);
        return byId == null ? "" : byId.name;
    }

    public static int colorOf(android.content.Context context, java.lang.String str) {
        app.nabd.news.Source byId = byId(context, str);
        if (byId == null) {
            return -13154481;
        }
        return byId.color;
    }

    public static java.lang.String displayName(android.content.Context context, java.lang.String str) {
        java.lang.String name = app.nabd.news.Store.name(context, str);
        if (name != null && name.length() > 0) {
            return name;
        }
        app.nabd.news.Source byId = byId(context, str);
        return byId == null ? "" : byId.name;
    }

    public static java.util.List<app.nabd.news.Source> ordered(android.content.Context context) {
        java.util.List<app.nabd.news.Source> allSources = allSources(context);
        app.nabd.news.Store.order(context);
        app.nabd.news.Store.ensureOrdered(context, idsOf(allSources));
        java.util.List<java.lang.String> order = app.nabd.news.Store.order(context);
        java.util.ArrayList arrayList = new java.util.ArrayList();
        for (java.lang.String str : order) {
            java.util.Iterator<app.nabd.news.Source> it = allSources.iterator();
            while (true) {
                if (it.hasNext()) {
                    app.nabd.news.Source next = it.next();
                    if (next.id.equals(str)) {
                        arrayList.add(next);
                        break;
                    }
                }
            }
        }
        for (app.nabd.news.Source source : allSources) {
            if (!arrayList.contains(source)) {
                arrayList.add(source);
            }
        }
        return arrayList;
    }

    private static java.util.List<java.lang.String> idsOf(java.util.List<app.nabd.news.Source> list) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        java.util.Iterator<app.nabd.news.Source> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().id);
        }
        return arrayList;
    }

    public static java.lang.String sectionOf(android.content.Context context, app.nabd.news.Source source, app.nabd.news.Source.Feed feed) {
        java.lang.String override = app.nabd.news.Store.override(context, source.id + "|" + feed.url);
        return (override == null || override.length() <= 0) ? feed.category : override;
    }
}
