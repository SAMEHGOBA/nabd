package app.nabd.news;

/* loaded from: classes.dex */
public class Http {
    private static final java.lang.String UA = "Mozilla/5.0 (Linux; Android 13; Pixel 6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";

    public static java.lang.String text(java.lang.String str) throws java.io.IOException {
        return decode(bytes(str));
    }

    public static byte[] bytes(java.lang.String str) throws java.io.IOException {
        java.net.HttpURLConnection httpURLConnection = null;
        try {
            java.net.HttpURLConnection httpURLConnection2 = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection2.setConnectTimeout(15000);
                httpURLConnection2.setReadTimeout(20000);
                httpURLConnection2.setInstanceFollowRedirects(true);
                httpURLConnection2.setRequestProperty("User-Agent", UA);
                httpURLConnection2.setRequestProperty("Accept-Language", "ar,en;q=0.7");
                httpURLConnection2.setRequestProperty("Accept-Encoding", "gzip");
                int responseCode = httpURLConnection2.getResponseCode();
                if (responseCode < 200 || responseCode >= 300) {
                    throw new java.io.IOException("HTTP " + responseCode);
                }
                java.io.InputStream inputStream = httpURLConnection2.getInputStream();
                java.lang.String contentEncoding = httpURLConnection2.getContentEncoding();
                if (contentEncoding != null && contentEncoding.toLowerCase().contains("gzip")) {
                    inputStream = new java.util.zip.GZIPInputStream(inputStream);
                }
                java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
                byte[] bArr = new byte[8192];
                int i = 0;
                while (true) {
                    int read = inputStream.read(bArr);
                    if (read <= 0 || (i = i + read) > 6000000) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                inputStream.close();
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                if (httpURLConnection2 != null) {
                    httpURLConnection2.disconnect();
                }
                return byteArray;
            } catch (java.lang.Throwable th) {
                th = th;
                httpURLConnection = httpURLConnection2;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        } catch (java.lang.Throwable th2) {
            th = th2;
        }
    }

    public static java.lang.String decode(byte[] bArr) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("encoding=[\"']([A-Za-z0-9_\\-]+)[\"']").matcher(new java.lang.String(bArr, 0, java.lang.Math.min(bArr.length, 600), java.nio.charset.Charset.forName("ISO-8859-1")));
        try {
            return new java.lang.String(bArr, java.nio.charset.Charset.forName(matcher.find() ? matcher.group(1) : "UTF-8"));
        } catch (java.lang.Exception e) {
            try {
                return new java.lang.String(bArr, "windows-1256");
            } catch (java.lang.Exception e2) {
                return new java.lang.String(bArr, java.nio.charset.Charset.forName("UTF-8"));
            }
        }
    }
}
