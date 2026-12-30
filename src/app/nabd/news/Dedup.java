package app.nabd.news;

/* loaded from: classes.dex */
public final class Dedup {
    public static final double MIN_DICE = 0.68d;
    public static final int MIN_SHARED = 3;
    private static final java.util.Set<java.lang.String> STOP = new java.util.HashSet(java.util.Arrays.asList("من", "في", "على", "عن", "الى", "الي", "مع", "ان", "انه", "انها", "انهم", "هذا", "هذه", "هذان", "ذلك", "تلك", "التي", "الذي", "الذين", "اللذين", "بعد", "قبل", "خلال", "حسب", "عند", "بين", "حتى", "منذ", "نحو", "حول", "ضد", "دون", "عبر", "كذلك", "كما", "او", "ثم", "قد", "كان", "كانت", "يكون", "تكون", "هو", "هي", "هم", "هن", "ما", "لا", "لم", "لن", "له", "لها", "لهم", "به", "بها", "فيه", "فيها", "منه", "منها", "عليه", "عليها", "اليها", "وفي", "ومن", "وعلى", "وهو", "وهي", "ولا", "فيه", "كل", "بعض", "اي", "ايه", "كيف", "لماذا", "ماذا", "هل", "نعم", "ايضا", "جدا", "الان", "اليوم", "امس", "غدا", "بفعل", "بسبب", "اثر", "إثر", "لدى", "وسط", "خارج", "داخل", "اول", "أول", "قال", "وقال", "قالت", "وقالت", "افاد", "وأفاد", "اكد", "وأكد", "اعلن", "وأعلن", "كشف", "وكشف", "اوضح", "أوضح", "اشار", "أشار", "شدد", "أكد", "تقرير", "خاص", "عاجل", "فيديو", "صور", "بالصور", "بالفيديو", "مصادر", "انباء", "وفق", "وفقا", "التي", "الذين", "الله", "the", "a", "an", "of", "in", "on", "to", "and", "for", "with", "at", "by", "from", "is", "are", "was", "were", "be", "been", "has", "have", "had", "says", "said", "after", "before", "over", "under", "new", "why", "how", "what", "who", "its", "it", "as", "this", "that", "live", "update", "updates"));
    public static final long WINDOW_MS = 86400000;

    private Dedup() {
    }

    public static final class Item {
        public final java.lang.String sourceId;
        public final java.lang.String title;
        public final long ts;

        public Item(java.lang.String str, java.lang.String str2, long j) {
            this.title = str == null ? "" : str;
            this.sourceId = str2 == null ? "" : str2;
            this.ts = j;
        }
    }

    public static int[] cluster(java.util.List<app.nabd.news.Dedup.Item> list) {
        java.util.Iterator it;
        int size = list.size();
        int[] iArr = new int[size];
        java.util.ArrayList arrayList = new java.util.ArrayList(size);
        java.util.HashMap hashMap = new java.util.HashMap();
        for (int i = 0; i < size; i++) {
            iArr[i] = i;
            java.util.Set<java.lang.String> set = tokens(list.get(i).title);
            arrayList.add(set);
            for (java.lang.String str : set) {
                java.util.List list2 = (java.util.List) hashMap.get(str);
                if (list2 == null) {
                    list2 = new java.util.ArrayList(4);
                    hashMap.put(str, list2);
                }
                list2.add(java.lang.Integer.valueOf(i));
            }
        }
        for (int i2 = 0; i2 < size; i2++) {
            if (((java.util.Set) arrayList.get(i2)).size() >= 3) {
                java.util.HashMap hashMap2 = new java.util.HashMap();
                java.util.Iterator it2 = ((java.util.Set) arrayList.get(i2)).iterator();
                while (it2.hasNext()) {
                    java.util.List list3 = (java.util.List) hashMap.get((java.lang.String) it2.next());
                    if (list3 != null) {
                        int i3 = 0;
                        while (i3 < list3.size()) {
                            int intValue = ((java.lang.Integer) list3.get(i3)).intValue();
                            if (intValue <= i2) {
                                it = it2;
                            } else if (list.get(i2).sourceId.equals(list.get(intValue).sourceId)) {
                                it = it2;
                            } else {
                                it = it2;
                                if (inWindow(list.get(i2).ts, list.get(intValue).ts) && !numbersDiffer((java.util.Set) arrayList.get(i2), (java.util.Set) arrayList.get(intValue))) {
                                    java.lang.Integer num = (java.lang.Integer) hashMap2.get(java.lang.Integer.valueOf(intValue));
                                    hashMap2.put(java.lang.Integer.valueOf(intValue), java.lang.Integer.valueOf(num != null ? 1 + num.intValue() : 1));
                                }
                            }
                            i3++;
                            it2 = it;
                        }
                    }
                }
                for (java.util.Map.Entry entry : hashMap2.entrySet()) {
                    int intValue2 = ((java.lang.Integer) entry.getKey()).intValue();
                    int intValue3 = ((java.lang.Integer) entry.getValue()).intValue();
                    if (intValue3 >= 3 && dice(intValue3, ((java.util.Set) arrayList.get(i2)).size(), ((java.util.Set) arrayList.get(intValue2)).size()) >= 0.68d) {
                        union(iArr, i2, intValue2);
                    }
                }
            }
        }
        int[] iArr2 = new int[size];
        java.util.HashMap hashMap3 = new java.util.HashMap();
        for (int i4 = 0; i4 < size; i4++) {
            int find = find(iArr, i4);
            java.lang.Integer num2 = (java.lang.Integer) hashMap3.get(java.lang.Integer.valueOf(find));
            if (num2 == null) {
                num2 = java.lang.Integer.valueOf(hashMap3.size());
                hashMap3.put(java.lang.Integer.valueOf(find), num2);
            }
            iArr2[i4] = num2.intValue();
        }
        return iArr2;
    }

    public static double dice(int i, int i2, int i3) {
        if (i2 <= 0 || i3 <= 0) {
            return 0.0d;
        }
        return (i * 2.0d) / (i2 + i3);
    }

    public static double similarity(java.lang.String str, java.lang.String str2) {
        java.util.Set<java.lang.String> set = tokens(str);
        java.util.Set<java.lang.String> set2 = tokens(str2);
        if (set.size() < 3 || set2.size() < 3 || numbersDiffer(set, set2)) {
            return 0.0d;
        }
        java.util.Set<java.lang.String> set3 = set.size() <= set2.size() ? set : set2;
        java.util.Set<java.lang.String> set4 = set3 == set ? set2 : set;
        java.util.Iterator<java.lang.String> it = set3.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (set4.contains(it.next())) {
                i++;
            }
        }
        if (i < 3) {
            return 0.0d;
        }
        return dice(i, set.size(), set2.size());
    }

    static boolean numbersDiffer(java.util.Set<java.lang.String> set, java.util.Set<java.lang.String> set2) {
        java.util.Set<java.lang.String> digitsOf = digitsOf(set);
        java.util.Set<java.lang.String> digitsOf2 = digitsOf(set2);
        return (digitsOf.isEmpty() || digitsOf2.isEmpty() || digitsOf.equals(digitsOf2)) ? false : true;
    }

    private static java.util.Set<java.lang.String> digitsOf(java.util.Set<java.lang.String> set) {
        java.util.HashSet hashSet = new java.util.HashSet();
        for (java.lang.String str : set) {
            boolean z = false;
            int i = 0;
            while (true) {
                if (i >= str.length()) {
                    z = true;
                    break;
                }
                if (!java.lang.Character.isDigit(str.charAt(i))) {
                    break;
                }
                i++;
            }
            if (z) {
                hashSet.add(str);
            }
        }
        return hashSet;
    }

    public static boolean sameStory(java.lang.String str, long j, java.lang.String str2, long j2) {
        return inWindow(j, j2) && similarity(str, str2) >= 0.68d;
    }

    public static java.util.Set<java.lang.String> tokens(java.lang.String str) {
        java.util.HashSet hashSet = new java.util.HashSet();
        java.lang.String clean = clean(str);
        if (clean.length() == 0) {
            return hashSet;
        }
        for (java.lang.String str2 : clean.split(" ")) {
            if ((str2.length() >= 2 || (str2.length() == 1 && java.lang.Character.isDigit(str2.charAt(0)))) && !STOP.contains(str2)) {
                hashSet.add(str2);
            }
        }
        return hashSet;
    }

    static java.lang.String clean(java.lang.String str) {
        if (str == null) {
            return "";
        }
        java.lang.String stripTrailingSource = stripTrailingSource(str.toLowerCase(java.util.Locale.ROOT).trim());
        java.lang.StringBuilder sb = new java.lang.StringBuilder(stripTrailingSource.length());
        for (int i = 0; i < stripTrailingSource.length(); i++) {
            char charAt = stripTrailingSource.charAt(i);
            if (charAt >= 1632 && charAt <= 1641) {
                charAt = (char) ((charAt - 1632) + 48);
            } else if (charAt < 1776 || charAt > 1785) {
                if ((charAt < 1611 || charAt > 1631) && charAt != 1600) {
                    if (charAt == 1571 || charAt == 1573 || charAt == 1570 || charAt == 1649) {
                        charAt = 1575;
                    } else if (charAt == 1609) {
                        charAt = 1610;
                    } else if (charAt == 1577) {
                        charAt = 1607;
                    } else if (charAt == 1572) {
                        charAt = 1608;
                    } else if (charAt == 1574) {
                        charAt = 1610;
                    } else if (charAt == 1569) {
                    }
                }
            } else {
                charAt = (char) ((charAt - 1776) + 48);
            }
            if (java.lang.Character.isLetterOrDigit(charAt)) {
                sb.append(charAt);
            } else {
                sb.append(' ');
            }
        }
        java.lang.StringBuilder sb2 = new java.lang.StringBuilder(sb.length());
        for (java.lang.String str2 : sb.toString().split(" ")) {
            if (str2.length() != 0) {
                java.lang.String stripPrefixes = stripPrefixes(str2);
                if (stripPrefixes.length() != 0) {
                    if (sb2.length() > 0) {
                        sb2.append(' ');
                    }
                    sb2.append(stripPrefixes);
                }
            }
        }
        return sb2.toString();
    }

    private static java.lang.String stripPrefixes(java.lang.String str) {
        for (int i = 0; i < 2; i++) {
            if (str.length() >= 4 && str.startsWith("ال")) {
                str = str.substring(2);
            } else {
                char charAt = str.charAt(0);
                if (!(charAt == 1608 || charAt == 1576 || charAt == 1604 || charAt == 1603 || charAt == 1601) || str.length() < 5) {
                    break;
                }
                str = str.substring(1);
            }
        }
        return str;
    }

    private static java.lang.String stripTrailingSource(java.lang.String str) {
        int lastIndexOf = str.lastIndexOf(124);
        if (lastIndexOf > 0) {
            str = str.substring(0, lastIndexOf).trim();
        }
        int max = java.lang.Math.max(str.lastIndexOf(" - "), java.lang.Math.max(str.lastIndexOf(" – "), str.lastIndexOf(" — ")));
        if (max > 0 && str.length() - max <= 28) {
            return str.substring(0, max).trim();
        }
        return str;
    }

    private static boolean inWindow(long j, long j2) {
        return j <= 0 || j2 <= 0 || java.lang.Math.abs(j - j2) <= WINDOW_MS;
    }

    private static int find(int[] iArr, int i) {
        while (true) {
            int i2 = iArr[i];
            if (i2 != i) {
                int i3 = iArr[i2];
                iArr[i] = i3;
                i = i3;
            } else {
                return i;
            }
        }
    }

    private static void union(int[] iArr, int i, int i2) {
        int find = find(iArr, i);
        int find2 = find(iArr, i2);
        if (find != find2) {
            iArr[find2] = find;
        }
    }
}
