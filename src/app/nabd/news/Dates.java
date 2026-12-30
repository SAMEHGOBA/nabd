package app.nabd.news;

/* loaded from: classes.dex */
public class Dates {
    private static final java.lang.String[] PATTERNS = {"EEE, dd MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss z", "EEE, d MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm Z", "dd MMM yyyy HH:mm:ss Z", "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss.SSSZ", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd"};
    private static final java.util.regex.Pattern HAS_ARABIC = java.util.regex.Pattern.compile("[\\u0600-\\u06FF]");
    private static final java.lang.String[] MONTHS_SHORT = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    public static long parse(java.lang.String str) {
        if (str == null) {
            return 0L;
        }
        java.lang.String trim = str.trim();
        if (trim.isEmpty()) {
            return 0L;
        }
        if (HAS_ARABIC.matcher(trim).find()) {
            long parseArabic = parseArabic(trim);
            if (parseArabic > 0) {
                return parseArabic;
            }
        }
        if (trim.endsWith("Z") && trim.contains("T")) {
            trim = trim.substring(0, trim.length() - 1) + "+0000";
        }
        for (java.lang.String str2 : PATTERNS) {
            try {
                java.text.SimpleDateFormat simpleDateFormat = new java.text.SimpleDateFormat(str2, java.util.Locale.US);
                simpleDateFormat.setLenient(true);
                if (str2.contains("HH:mm:ssZ") && trim.endsWith("+0000")) {
                    simpleDateFormat.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                }
                java.util.Date parse = simpleDateFormat.parse(trim);
                if (parse != null) {
                    long time = parse.getTime();
                    if (time > 946684800000L) {
                        return time;
                    }
                } else {
                    continue;
                }
            } catch (java.lang.Exception e) {
            }
        }
        return 0L;
    }

    private static long parseArabic(java.lang.String str) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        boolean z;
        int i6;
        int i7;
        java.lang.String replace = str.replace("،", " ").replace(",", " ").replace(" ", " ");
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d{1,2})\\s*([\\u0600-\\u06FF]{3,})\\s*(\\d{4})").matcher(replace);
        if (!matcher.find()) {
            i = 0;
            i2 = 0;
            i3 = 0;
        } else {
            i2 = java.lang.Integer.parseInt(matcher.group(1));
            i3 = monthOf(matcher.group(2));
            i = java.lang.Integer.parseInt(matcher.group(3));
        }
        if (i3 == 0) {
            java.util.regex.Matcher matcher2 = java.util.regex.Pattern.compile("(\\d{1,2})\\s*([A-Za-z]{3,})\\s*(\\d{4})").matcher(replace);
            if (matcher2.find()) {
                try {
                    i2 = java.lang.Integer.parseInt(matcher2.group(1));
                    i = java.lang.Integer.parseInt(matcher2.group(3));
                    java.util.Date parse = new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).parse(i2 + " " + matcher2.group(2) + " " + i);
                    if (parse != null) {
                        java.util.Calendar calendar = java.util.Calendar.getInstance();
                        calendar.setTime(parse);
                        i3 = calendar.get(2) + 1;
                    }
                    i4 = i;
                    i5 = i2;
                } catch (java.lang.Exception e) {
                    i4 = i;
                    i5 = i2;
                }
                if (i5 != 0 || i3 == 0 || i4 == 0) {
                    return 0L;
                }
                java.util.regex.Matcher matcher3 = java.util.regex.Pattern.compile("(\\d{1,2}):(\\d{2})").matcher(replace);
                if (!matcher3.find()) {
                    z = false;
                    i6 = 0;
                    i7 = 0;
                } else {
                    i6 = java.lang.Integer.parseInt(matcher3.group(1));
                    int parseInt = java.lang.Integer.parseInt(matcher3.group(2));
                    java.lang.String trim = replace.substring(matcher3.end()).trim();
                    if (trim.isEmpty() || trim.charAt(0) != 1605) {
                        i7 = parseInt;
                        z = false;
                    } else {
                        i7 = parseInt;
                        z = true;
                    }
                }
                if (z && i6 < 12) {
                    i6 += 12;
                }
                int i8 = (z || i6 != 12) ? i6 : 0;
                java.util.Calendar calendar2 = java.util.Calendar.getInstance();
                calendar2.clear();
                calendar2.set(i4, i3 - 1, i5, i8, i7, 0);
                return calendar2.getTimeInMillis();
            }
        }
        i4 = i;
        i5 = i2;
        return i5 != 0 ? 0L : 0L;
    }

    private static int monthOf(java.lang.String str) {
        if (str.startsWith("ينا")) {
            return 1;
        }
        if (str.startsWith("فبر")) {
            return 2;
        }
        if (str.startsWith("مار")) {
            return 3;
        }
        if (str.startsWith("أبريل") || str.startsWith("ابريل") || str.startsWith("إبريل")) {
            return 4;
        }
        if (str.startsWith("ماي")) {
            return 5;
        }
        if (str.startsWith("يون")) {
            return 6;
        }
        if (str.startsWith("يول")) {
            return 7;
        }
        if (str.startsWith("أغس") || str.startsWith("اغس")) {
            return 8;
        }
        if (str.startsWith("سبت")) {
            return 9;
        }
        if (str.startsWith("أكت") || str.startsWith("اكت")) {
            return 10;
        }
        if (str.startsWith("نوف")) {
            return 11;
        }
        return str.startsWith("ديس") ? 12 : 0;
    }

    public static java.lang.String ago(long j) {
        if (j <= 0) {
            return "";
        }
        long currentTimeMillis = java.lang.System.currentTimeMillis() - j;
        long j2 = (currentTimeMillis >= 0 ? currentTimeMillis : 0L) / 60000;
        if (j2 < 1) {
            return "الآن";
        }
        if (j2 < 60) {
            return "قبل " + j2 + " د";
        }
        long j3 = j2 / 60;
        if (j3 < 24) {
            return "قبل " + j3 + " س";
        }
        long j4 = j3 / 24;
        if (j4 == 1) {
            return "أمس";
        }
        if (j4 < 7) {
            return "قبل " + j4 + " أيام";
        }
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(j);
        return java.lang.String.valueOf(calendar.get(5)) + " " + MONTHS_SHORT[calendar.get(2)];
    }
}
