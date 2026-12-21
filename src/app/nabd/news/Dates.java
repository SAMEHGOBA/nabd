package app.nabd.news;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Dates {

    private static final String[] PATTERNS = {
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "EEE, d MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm Z",
            "dd MMM yyyy HH:mm:ss Z",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
    };

    private static final Pattern HAS_ARABIC = Pattern.compile("[\\u0600-\\u06FF]");

    public static long parse(String raw) {
        if (raw == null) return 0L;
        String s = raw.trim();
        if (s.isEmpty()) return 0L;
        if (HAS_ARABIC.matcher(s).find()) {
            long t = parseArabic(s);
            if (t > 0) return t;
        }
        String iso = s;
        if (iso.endsWith("Z") && iso.contains("T")) iso = iso.substring(0, iso.length() - 1) + "+0000";
        for (String p : PATTERNS) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(p, Locale.US);
                f.setLenient(true);
                if (p.contains("HH:mm:ssZ") && iso.endsWith("+0000")) f.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = f.parse(iso);
                if (d != null) {
                    long t = d.getTime();
                    if (t > 946684800000L) return t;
                }
            } catch (Exception ignored) {
            }
        }
        return 0L;
    }

    private static long parseArabic(String s) {
        String t = s.replace("،", " ").replace(",", " ").replace("\u00a0", " ");
        int day = 0, mon = 0, year = 0;
        Matcher m = Pattern.compile("(\\d{1,2})\\s*([\\u0600-\\u06FF]{3,})\\s*(\\d{4})").matcher(t);
        if (m.find()) {
            day = Integer.parseInt(m.group(1));
            mon = monthOf(m.group(2));
            year = Integer.parseInt(m.group(3));
        }
        if (mon == 0) {
            Matcher m2 = Pattern.compile("(\\d{1,2})\\s*([A-Za-z]{3,})\\s*(\\d{4})").matcher(t);
            if (m2.find()) {
                try {
                    day = Integer.parseInt(m2.group(1));
                    year = Integer.parseInt(m2.group(3));
                    Date d = new SimpleDateFormat("dd MMM yyyy", Locale.US).parse(day + " " + m2.group(2) + " " + year);
                    if (d != null) {
                        Calendar c = Calendar.getInstance();
                        c.setTime(d);
                        mon = c.get(Calendar.MONTH) + 1;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (day == 0 || mon == 0 || year == 0) return 0L;
        int hour = 0, minute = 0;
        boolean pm = false;
        Matcher tm = Pattern.compile("(\\d{1,2}):(\\d{2})").matcher(t);
        if (tm.find()) {
            hour = Integer.parseInt(tm.group(1));
            minute = Integer.parseInt(tm.group(2));
            String tail = t.substring(tm.end()).trim();
            if (!tail.isEmpty()) {
                char ch = tail.charAt(0);
                if (ch == 'م') pm = true;
            }
        }
        if (pm && hour < 12) hour += 12;
        if (!pm && hour == 12) hour = 0;
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, mon - 1, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    private static int monthOf(String name) {
        if (name.startsWith("ينا")) return 1;
        if (name.startsWith("فبر")) return 2;
        if (name.startsWith("مار")) return 3;
        if (name.startsWith("أبريل") || name.startsWith("ابريل") || name.startsWith("إبريل")) return 4;
        if (name.startsWith("ماي")) return 5;
        if (name.startsWith("يون")) return 6;
        if (name.startsWith("يول")) return 7;
        if (name.startsWith("أغس") || name.startsWith("اغس")) return 8;
        if (name.startsWith("سبت")) return 9;
        if (name.startsWith("أكت") || name.startsWith("اكت")) return 10;
        if (name.startsWith("نوف")) return 11;
        if (name.startsWith("ديس")) return 12;
        return 0;
    }

    private static final String[] MONTHS_SHORT = {
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    };

    public static String ago(long ts) {
        if (ts <= 0) return "";
        long diff = System.currentTimeMillis() - ts;
        if (diff < 0) diff = 0;
        long min = diff / 60000L;
        if (min < 1) return "الآن";
        if (min < 60) return "قبل " + min + " د";
        long hours = min / 60;
        if (hours < 24) return "قبل " + hours + " س";
        long days = hours / 24;
        if (days == 1) return "أمس";
        if (days < 7) return "قبل " + days + " أيام";
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ts);
        String d = String.valueOf(c.get(Calendar.DAY_OF_MONTH));
        return d + " " + MONTHS_SHORT[c.get(Calendar.MONTH)];
    }
}
