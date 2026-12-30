package app.nabd.news;

/* loaded from: classes.dex */
public class Store {
    private static final java.lang.String KEY_AI_ENABLED = "ai_sources_v2";
    private static final java.lang.String KEY_AI_SEED = "ai_section_v1";
    private static final java.lang.String KEY_DEDUPE = "dedupe";
    private static final java.lang.String KEY_ENABLED = "enabled_sources";
    private static final java.lang.String KEY_LAST = "last_fetch";
    private static final java.lang.String KEY_LAYOUT = "layout";
    private static final java.lang.String KEY_NAMES = "source_names";
    private static final java.lang.String KEY_ORDER = "source_order";
    private static final java.lang.String KEY_OVERRIDES = "feed_sections";
    private static final java.lang.String KEY_SAVED_AT = "savedAt";
    private static final java.lang.String KEY_SECTIONS = "sections";
    private static final java.lang.String PREF = "nabd";
    private static java.util.Set<java.lang.String> savedLinks;

    static android.content.SharedPreferences prefs(android.content.Context context) {
        return context.getSharedPreferences(PREF, 0);
    }

    public static java.util.Set<java.lang.String> enabled(android.content.Context context) {
        java.lang.String string = prefs(context).getString(KEY_ENABLED, null);
        java.util.LinkedHashSet linkedHashSet = new java.util.LinkedHashSet();
        if (string == null) {
            java.util.Iterator<app.nabd.news.Source> it = app.nabd.news.Catalog.sources().iterator();
            while (it.hasNext()) {
                linkedHashSet.add(it.next().id);
            }
            return linkedHashSet;
        }
        if (string.length() > 0) {
            for (java.lang.String str : string.split(",")) {
                if (str.length() > 0) {
                    linkedHashSet.add(str);
                }
            }
        }
        if (!prefs(context).getBoolean(KEY_AI_ENABLED, false)) {
            boolean z = false;
            for (app.nabd.news.Source source : app.nabd.news.Catalog.sources()) {
                java.util.Iterator<app.nabd.news.Source.Feed> it2 = source.feeds.iterator();
                boolean z2 = false;
                while (it2.hasNext()) {
                    if (app.nabd.news.Catalog.CAT_AI.equals(it2.next().category)) {
                        z2 = true;
                    }
                }
                if (z2 && !linkedHashSet.contains(source.id)) {
                    linkedHashSet.add(source.id);
                    z = true;
                }
            }
            if (z) {
                setEnabled(context, linkedHashSet);
            }
            prefs(context).edit().putBoolean(KEY_AI_ENABLED, true).apply();
        }
        return linkedHashSet;
    }

    public static void setEnabled(android.content.Context context, java.util.Set<java.lang.String> set) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.String str : set) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(str);
        }
        prefs(context).edit().putString(KEY_ENABLED, sb.toString()).apply();
    }

    public static long lastFetch(android.content.Context context) {
        return prefs(context).getLong(KEY_LAST, 0L);
    }

    public static void setLastFetch(android.content.Context context, long j) {
        prefs(context).edit().putLong(KEY_LAST, j).apply();
    }

    private static java.io.File cacheFile(android.content.Context context) {
        return new java.io.File(context.getFilesDir(), "feed.json");
    }

    public static synchronized void saveCache(android.content.Context context, java.util.List<app.nabd.news.Article> list) {
        synchronized (app.nabd.news.Store.class) {
            org.json.JSONArray jSONArray = new org.json.JSONArray();
            java.util.Iterator<app.nabd.news.Article> it = list.iterator();
            while (it.hasNext()) {
                jSONArray.put(it.next().toJson());
            }
            writeFile(cacheFile(context), jSONArray.toString());
        }
    }

    public static synchronized java.util.List<app.nabd.news.Article> loadCache(android.content.Context context) {
        synchronized (app.nabd.news.Store.class) {
            java.util.ArrayList arrayList = new java.util.ArrayList();
            java.lang.String readFile = readFile(cacheFile(context));
            if (readFile == null || readFile.length() == 0) {
                return arrayList;
            }
            try {
                org.json.JSONArray jSONArray = new org.json.JSONArray(readFile);
                for (int i = 0; i < jSONArray.length(); i++) {
                    app.nabd.news.Article fromJson = app.nabd.news.Article.fromJson(jSONArray.getJSONObject(i));
                    if (fromJson.link.length() > 0) {
                        arrayList.add(fromJson);
                    }
                }
            } catch (java.lang.Exception e) {
            }
            return arrayList;
        }
    }

    private static java.io.File savedFile(android.content.Context context) {
        return new java.io.File(context.getFilesDir(), "saved.json");
    }

    public static synchronized java.util.List<app.nabd.news.Article> loadSaved(android.content.Context context) {
        synchronized (app.nabd.news.Store.class) {
            java.util.ArrayList arrayList = new java.util.ArrayList();
            java.lang.String readFile = readFile(savedFile(context));
            if (readFile == null || readFile.length() == 0) {
                return arrayList;
            }
            try {
                org.json.JSONArray jSONArray = new org.json.JSONArray(readFile);
                for (int i = 0; i < jSONArray.length(); i++) {
                    app.nabd.news.Article fromJson = app.nabd.news.Article.fromJson(jSONArray.getJSONObject(i));
                    if (fromJson.link.length() > 0) {
                        arrayList.add(fromJson);
                    }
                }
            } catch (java.lang.Exception e) {
            }
            return arrayList;
        }
    }

    public static synchronized java.util.Set<java.lang.String> savedLinks(android.content.Context context) {
        java.util.Set<java.lang.String> set;
        synchronized (app.nabd.news.Store.class) {
            if (savedLinks == null) {
                savedLinks = new java.util.HashSet();
                java.util.Iterator<app.nabd.news.Article> it = loadSaved(context).iterator();
                while (it.hasNext()) {
                    savedLinks.add(it.next().link);
                }
            }
            set = savedLinks;
        }
        return set;
    }

    public static boolean isSaved(android.content.Context context, java.lang.String str) {
        return str != null && savedLinks(context).contains(str);
    }

    public static synchronized void saveArticle(android.content.Context context, app.nabd.news.Article article) {
        synchronized (app.nabd.news.Store.class) {
            java.util.List<app.nabd.news.Article> loadSaved = loadSaved(context);
            java.util.Iterator<app.nabd.news.Article> it = loadSaved.iterator();
            while (it.hasNext()) {
                if (it.next().link.equals(article.link)) {
                    return;
                }
            }
            loadSaved.add(0, article);
            if (loadSaved.size() > 200) {
                loadSaved = new java.util.ArrayList(loadSaved.subList(0, 200));
            }
            org.json.JSONArray jSONArray = new org.json.JSONArray();
            java.util.Iterator<app.nabd.news.Article> it2 = loadSaved.iterator();
            while (it2.hasNext()) {
                jSONArray.put(it2.next().toJson());
            }
            writeFile(savedFile(context), jSONArray.toString());
            savedLinks = null;
        }
    }

    public static synchronized void unsave(android.content.Context context, java.lang.String str) {
        synchronized (app.nabd.news.Store.class) {
            java.util.List<app.nabd.news.Article> loadSaved = loadSaved(context);
            org.json.JSONArray jSONArray = new org.json.JSONArray();
            boolean z = false;
            for (app.nabd.news.Article article : loadSaved) {
                if (article.link.equals(str)) {
                    z = true;
                } else {
                    jSONArray.put(article.toJson());
                }
            }
            if (z) {
                writeFile(savedFile(context), jSONArray.toString());
            }
            savedLinks = null;
            java.io.File htmlFile = htmlFile(context, str);
            if (htmlFile.exists()) {
                htmlFile.delete();
            }
        }
    }

    public static java.io.File htmlFile(android.content.Context context, java.lang.String str) {
        java.io.File file = new java.io.File(context.getFilesDir(), "saved");
        if (!file.exists()) {
            file.mkdirs();
        }
        return new java.io.File(file, sha1(str) + ".html");
    }

    public static synchronized void writeHtml(android.content.Context context, java.lang.String str, java.lang.String str2) {
        synchronized (app.nabd.news.Store.class) {
            writeFile(htmlFile(context, str), str2);
        }
    }

    public static java.lang.String readHtml(android.content.Context context, java.lang.String str) {
        return readFile(htmlFile(context, str));
    }

    public static boolean hasHtml(android.content.Context context, java.lang.String str) {
        java.io.File htmlFile = htmlFile(context, str);
        return htmlFile.exists() && htmlFile.length() > 400;
    }

    public static java.lang.String sha1(java.lang.String str) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-1").digest(str.getBytes("UTF-8"));
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            for (byte b : digest) {
                sb.append(java.lang.String.format("%02x", java.lang.Byte.valueOf(b)));
            }
            return sb.toString();
        } catch (java.lang.Exception e) {
            return java.lang.Integer.toHexString(str.hashCode());
        }
    }

    private static void writeFile(java.io.File file, java.lang.String str) {
        try {
            java.io.File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file);
            java.io.OutputStreamWriter outputStreamWriter = new java.io.OutputStreamWriter(fileOutputStream, "UTF-8");
            outputStreamWriter.write(str);
            outputStreamWriter.close();
            fileOutputStream.close();
        } catch (java.lang.Exception e) {
        }
    }

    private static java.lang.String readFile(java.io.File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            java.io.FileInputStream fileInputStream = new java.io.FileInputStream(file);
            java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(fileInputStream, "UTF-8"));
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            while (true) {
                java.lang.String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    bufferedReader.close();
                    fileInputStream.close();
                    return sb.toString();
                }
                sb.append(readLine).append('\n');
            }
        } catch (java.lang.Exception e) {
            return null;
        }
    }

    public static java.util.List<java.lang.String> sections(android.content.Context context) {
        java.lang.String string = prefs(context).getString(KEY_SECTIONS, null);
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (string != null) {
            try {
                org.json.JSONArray jSONArray = new org.json.JSONArray(string);
                for (int i = 0; i < jSONArray.length(); i++) {
                    java.lang.String string2 = jSONArray.getString(i);
                    if (string2 != null && string2.length() > 0 && !arrayList.contains(string2)) {
                        arrayList.add(string2);
                    }
                }
            } catch (java.lang.Exception e) {
            }
        }
        if (arrayList.isEmpty()) {
            for (java.lang.String str : app.nabd.news.Catalog.DEFAULT_SECTIONS) {
                arrayList.add(str);
            }
        }
        if (!prefs(context).getBoolean(KEY_AI_SEED, false)) {
            if (!arrayList.contains(app.nabd.news.Catalog.CAT_AI)) {
                arrayList.add(app.nabd.news.Catalog.CAT_AI);
                setSections(context, arrayList);
            }
            prefs(context).edit().putBoolean(KEY_AI_SEED, true).apply();
        }
        return arrayList;
    }

    public static void setSections(android.content.Context context, java.util.List<java.lang.String> list) {
        org.json.JSONArray jSONArray = new org.json.JSONArray();
        java.util.Iterator<java.lang.String> it = list.iterator();
        while (it.hasNext()) {
            jSONArray.put(it.next());
        }
        prefs(context).edit().putString(KEY_SECTIONS, jSONArray.toString()).apply();
    }

    public static boolean dedupe(android.content.Context context) {
        return prefs(context).getBoolean(KEY_DEDUPE, true);
    }

    public static void setDedupe(android.content.Context context, boolean z) {
        prefs(context).edit().putBoolean(KEY_DEDUPE, z).apply();
    }

    public static java.lang.String layout(android.content.Context context) {
        return prefs(context).getString(KEY_LAYOUT, "list");
    }

    public static void setLayout(android.content.Context context, java.lang.String str) {
        prefs(context).edit().putString(KEY_LAYOUT, str).apply();
    }

    public static java.lang.String override(android.content.Context context, java.lang.String str) {
        java.lang.String string = prefs(context).getString(KEY_OVERRIDES, null);
        if (string == null) {
            return null;
        }
        try {
            return new org.json.JSONObject(string).optString(str, null);
        } catch (java.lang.Exception e) {
            return null;
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:19:0x001b -> B:5:0x0020). Please report as a decompilation issue!!! */
    public static void setOverride(android.content.Context context, java.lang.String str, java.lang.String str2) {
        org.json.JSONObject jSONObject;
        java.lang.String string = prefs(context).getString(KEY_OVERRIDES, null);
        try {
            jSONObject = string == null ? new org.json.JSONObject() : new org.json.JSONObject(string);
        } catch (java.lang.Exception e) {
            jSONObject = new org.json.JSONObject();
        }
        try {
            if (str2 == null) {
                jSONObject.remove(str);
            } else {
                jSONObject.put(str, str2);
            }
        } catch (java.lang.Exception e2) {
        }
        prefs(context).edit().putString(KEY_OVERRIDES, jSONObject.toString()).apply();
    }

    private static java.io.File customFile(android.content.Context context) {
        return new java.io.File(context.getFilesDir(), "custom_sources.json");
    }

    public static synchronized java.util.List<app.nabd.news.Source> customSources(android.content.Context context) {
        synchronized (app.nabd.news.Store.class) {
            java.util.ArrayList arrayList = new java.util.ArrayList();
            java.lang.String readFile = readFile(customFile(context));
            if (readFile == null || readFile.length() == 0) {
                return arrayList;
            }
            try {
                org.json.JSONArray jSONArray = new org.json.JSONArray(readFile);
                for (int i = 0; i < jSONArray.length(); i++) {
                    org.json.JSONObject jSONObject = jSONArray.getJSONObject(i);
                    java.lang.String optString = jSONObject.optString("id");
                    if (optString != null && optString.length() != 0) {
                        app.nabd.news.Source source = new app.nabd.news.Source(optString, jSONObject.optString("name"), jSONObject.optString("initial"), jSONObject.optInt("color", -13154481));
                        org.json.JSONArray optJSONArray = jSONObject.optJSONArray("feeds");
                        if (optJSONArray != null) {
                            for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
                                org.json.JSONObject jSONObject2 = optJSONArray.getJSONObject(i2);
                                java.lang.String optString2 = jSONObject2.optString("url");
                                if (optString2.length() > 0) {
                                    source.feed(optString2, jSONObject2.optString("section", app.nabd.news.Catalog.CAT_WORLD));
                                }
                            }
                        }
                        if (!source.feeds.isEmpty()) {
                            arrayList.add(source);
                        }
                    }
                }
            } catch (java.lang.Exception e) {
            }
            return arrayList;
        }
    }

    public static synchronized void saveCustomSources(android.content.Context context, java.util.List<app.nabd.news.Source> list) {
        synchronized (app.nabd.news.Store.class) {
            org.json.JSONArray jSONArray = new org.json.JSONArray();
            for (app.nabd.news.Source source : list) {
                org.json.JSONObject jSONObject = new org.json.JSONObject();
                try {
                    jSONObject.put("id", source.id);
                    jSONObject.put("name", source.name);
                    jSONObject.put("initial", source.initial);
                    jSONObject.put("color", source.color);
                    org.json.JSONArray jSONArray2 = new org.json.JSONArray();
                    for (app.nabd.news.Source.Feed feed : source.feeds) {
                        org.json.JSONObject jSONObject2 = new org.json.JSONObject();
                        jSONObject2.put("url", feed.url);
                        jSONObject2.put("section", feed.category);
                        jSONArray2.put(jSONObject2);
                    }
                    jSONObject.put("feeds", jSONArray2);
                    jSONArray.put(jSONObject);
                } catch (java.lang.Exception e) {
                }
            }
            writeFile(customFile(context), jSONArray.toString());
        }
    }

    public static java.lang.String name(android.content.Context context, java.lang.String str) {
        java.lang.String string = prefs(context).getString(KEY_NAMES, null);
        if (string == null) {
            return null;
        }
        try {
            return new org.json.JSONObject(string).optString(str, null);
        } catch (java.lang.Exception e) {
            return null;
        }
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:19:0x001b -> B:5:0x0020). Please report as a decompilation issue!!! */
    public static void setName(android.content.Context context, java.lang.String str, java.lang.String str2) {
        org.json.JSONObject jSONObject;
        java.lang.String string = prefs(context).getString(KEY_NAMES, null);
        try {
            jSONObject = string == null ? new org.json.JSONObject() : new org.json.JSONObject(string);
        } catch (java.lang.Exception e) {
            jSONObject = new org.json.JSONObject();
        }
        try {
            if (str2 == null) {
                jSONObject.remove(str);
            } else {
                jSONObject.put(str, str2);
            }
        } catch (java.lang.Exception e2) {
        }
        prefs(context).edit().putString(KEY_NAMES, jSONObject.toString()).apply();
    }

    public static java.util.List<java.lang.String> order(android.content.Context context) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        java.lang.String string = prefs(context).getString(KEY_ORDER, null);
        if (string != null) {
            try {
                org.json.JSONArray jSONArray = new org.json.JSONArray(string);
                for (int i = 0; i < jSONArray.length(); i++) {
                    java.lang.String string2 = jSONArray.getString(i);
                    if (string2 != null && string2.length() > 0 && !arrayList.contains(string2)) {
                        arrayList.add(string2);
                    }
                }
            } catch (java.lang.Exception e) {
            }
        }
        return arrayList;
    }

    public static void setOrder(android.content.Context context, java.util.List<java.lang.String> list) {
        org.json.JSONArray jSONArray = new org.json.JSONArray();
        java.util.Iterator<java.lang.String> it = list.iterator();
        while (it.hasNext()) {
            jSONArray.put(it.next());
        }
        prefs(context).edit().putString(KEY_ORDER, jSONArray.toString()).apply();
    }

    public static void moveTo(android.content.Context context, java.lang.String str, int i) {
        java.util.List<java.lang.String> order = order(context);
        if (!order.contains(str)) {
            order.add(str);
        }
        order.remove(str);
        order.add(java.lang.Math.max(0, java.lang.Math.min(i, order.size())), str);
        setOrder(context, order);
    }

    public static void ensureOrdered(android.content.Context context, java.util.List<java.lang.String> list) {
        java.util.List<java.lang.String> order = order(context);
        boolean z = false;
        for (java.lang.String str : list) {
            if (!order.contains(str)) {
                order.add(str);
                z = true;
            }
        }
        if (z) {
            setOrder(context, order);
        }
    }
}
