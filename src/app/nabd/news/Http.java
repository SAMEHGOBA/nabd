package app.nabd.news;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

public class Http {

    private static final String UA =
            "Mozilla/5.0 (Linux; Android 13; Pixel 6) AppleWebKit/537.36 (KHTML, like Gecko) "
                    + "Chrome/120.0.0.0 Mobile Safari/537.36";

    public static String text(String url) throws IOException {
        return decode(bytes(url));
    }

    public static byte[] bytes(String url) throws IOException {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(20000);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept-Language", "ar,en;q=0.7");
            c.setRequestProperty("Accept-Encoding", "gzip");
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
            InputStream in = c.getInputStream();
            String enc = c.getContentEncoding();
            if (enc != null && enc.toLowerCase().contains("gzip")) in = new GZIPInputStream(in);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            int total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 6000000) break;
                out.write(buf, 0, n);
            }
            in.close();
            return out.toByteArray();
        } finally {
            if (c != null) c.disconnect();
        }
    }

    public static String decode(byte[] b) {
        String charset = "UTF-8";
        String head = new String(b, 0, Math.min(b.length, 600), Charset.forName("ISO-8859-1"));
        Matcher m = Pattern.compile("encoding=[\"']([A-Za-z0-9_\\-]+)[\"']").matcher(head);
        if (m.find()) charset = m.group(1);
        try {
            return new String(b, Charset.forName(charset));
        } catch (Exception e) {
            try {
                return new String(b, "windows-1256");
            } catch (Exception e2) {
                return new String(b, Charset.forName("UTF-8"));
            }
        }
    }
}
