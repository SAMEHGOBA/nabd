package app.nabd.news;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Store {

    private static final String PREF = "nabd";
    private static final String KEY_ENABLED = "enabled_sources";
    private static final String KEY_LAST = "last_fetch";
    private static final String KEY_SAVED_AT = "savedAt";

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static Set<String> enabled(Context c) {
        String raw = prefs(c).getString(KEY_ENABLED, null);
        Set<String> out = new LinkedHashSet<>();
        if (raw == null) {
            for (Source s : Catalog.sources()) out.add(s.id);
            return out;
        }
        if (raw.length() > 0) {
            for (String part : raw.split(",")) if (part.length() > 0) out.add(part);
        }
        return out;
    }

    public static void setEnabled(Context c, Set<String> ids) {
        StringBuilder sb = new StringBuilder();
        for (String id : ids) {
            if (sb.length() > 0) sb.append(',');
            sb.append(id);
        }
        prefs(c).edit().putString(KEY_ENABLED, sb.toString()).apply();
    }

    public static long lastFetch(Context c) {
        return prefs(c).getLong(KEY_LAST, 0L);
    }

    public static void setLastFetch(Context c, long v) {
        prefs(c).edit().putLong(KEY_LAST, v).apply();
    }

    private static File cacheFile(Context c) {
        return new File(c.getFilesDir(), "feed.json");
    }

    public static synchronized void saveCache(Context c, List<Article> list) {
        JSONArray arr = new JSONArray();
        for (Article a : list) arr.put(a.toJson());
        writeFile(cacheFile(c), arr.toString());
    }

    public static synchronized List<Article> loadCache(Context c) {
        List<Article> out = new ArrayList<>();
        String raw = readFile(cacheFile(c));
        if (raw == null || raw.length() == 0) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                Article a = Article.fromJson(arr.getJSONObject(i));
                if (a.link.length() > 0) out.add(a);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static File savedFile(Context c) {
        return new File(c.getFilesDir(), "saved.json");
    }

    public static synchronized List<Article> loadSaved(Context c) {
        List<Article> out = new ArrayList<>();
        String raw = readFile(savedFile(c));
        if (raw == null || raw.length() == 0) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Article a = Article.fromJson(o);
                if (a.link.length() > 0) out.add(a);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static Set<String> savedLinks;

    public static synchronized Set<String> savedLinks(Context c) {
        if (savedLinks == null) {
            savedLinks = new HashSet<>();
            for (Article a : loadSaved(c)) savedLinks.add(a.link);
        }
        return savedLinks;
    }

    public static boolean isSaved(Context c, String link) {
        return link != null && savedLinks(c).contains(link);
    }

    public static synchronized void saveArticle(Context c, Article a) {
        List<Article> list = loadSaved(c);
        for (Article x : list) if (x.link.equals(a.link)) return;
        list.add(0, a);
        if (list.size() > 200) list = new ArrayList<>(list.subList(0, 200));
        JSONArray arr = new JSONArray();
        for (Article x : list) arr.put(x.toJson());
        writeFile(savedFile(c), arr.toString());
        savedLinks = null;
    }

    public static synchronized void unsave(Context c, String link) {
        List<Article> list = loadSaved(c);
        JSONArray arr = new JSONArray();
        boolean changed = false;
        for (Article x : list) {
            if (x.link.equals(link)) {
                changed = true;
                continue;
            }
            arr.put(x.toJson());
        }
        if (changed) writeFile(savedFile(c), arr.toString());
        savedLinks = null;
        File f = htmlFile(c, link);
        if (f.exists()) f.delete();
    }

    public static File htmlFile(Context c, String link) {
        File dir = new File(c.getFilesDir(), "saved");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, sha1(link) + ".html");
    }

    public static synchronized void writeHtml(Context c, String link, String html) {
        writeFile(htmlFile(c, link), html);
    }

    public static String readHtml(Context c, String link) {
        return readFile(htmlFile(c, link));
    }

    public static boolean hasHtml(Context c, String link) {
        File f = htmlFile(c, link);
        return f.exists() && f.length() > 400;
    }

    public static String sha1(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] d = md.digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }

    private static void writeFile(File f, String data) {
        try {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            FileOutputStream fos = new FileOutputStream(f);
            OutputStreamWriter w = new OutputStreamWriter(fos, "UTF-8");
            w.write(data);
            w.close();
            fos.close();
        } catch (Exception ignored) {
        }
    }

    private static String readFile(File f) {
        if (f == null || !f.exists()) return null;
        try {
            FileInputStream fis = new FileInputStream(f);
            BufferedReader r = new BufferedReader(new InputStreamReader(fis, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            r.close();
            fis.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
