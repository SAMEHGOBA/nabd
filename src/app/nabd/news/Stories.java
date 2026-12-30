package app.nabd.news;

/* loaded from: classes.dex */
public final class Stories {
    private Stories() {
    }

    public static java.util.List<app.nabd.news.Article> collapse(android.content.Context context, java.util.List<app.nabd.news.Article> list) {
        if (list == null || list.size() < 2) {
            return list;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList(list.size());
        for (app.nabd.news.Article article : list) {
            arrayList.add(new app.nabd.news.Dedup.Item(article.title, article.sourceId, article.publishedAt));
        }
        int[] cluster = app.nabd.news.Dedup.cluster(arrayList);
        int i = 0;
        for (int i2 : cluster) {
            int i3 = i2 + 1;
            if (i3 > i) {
                i = i3;
            }
        }
        app.nabd.news.Article[] articleArr = new app.nabd.news.Article[i];
        java.util.ArrayList arrayList2 = new java.util.ArrayList(i);
        for (int i4 = 0; i4 < i; i4++) {
            arrayList2.add(new java.util.ArrayList());
        }
        java.util.ArrayList arrayList3 = new java.util.ArrayList(i);
        for (int i5 = 0; i5 < list.size(); i5++) {
            int i6 = cluster[i5];
            if (articleArr[i6] == null) {
                articleArr[i6] = list.get(i5);
                arrayList3.add(java.lang.Integer.valueOf(i6));
            } else {
                java.lang.String nameOf = nameOf(context, list.get(i5));
                java.util.List list2 = (java.util.List) arrayList2.get(i6);
                if (nameOf.length() > 0 && !nameOf.equals(nameOf(context, articleArr[i6])) && !list2.contains(nameOf)) {
                    list2.add(nameOf);
                }
            }
        }
        java.util.ArrayList arrayList4 = new java.util.ArrayList(arrayList3.size());
        java.util.Iterator it = arrayList3.iterator();
        while (it.hasNext()) {
            int intValue = ((java.lang.Integer) it.next()).intValue();
            app.nabd.news.Article article2 = articleArr[intValue];
            java.util.List list3 = (java.util.List) arrayList2.get(intValue);
            if (list3.isEmpty()) {
                arrayList4.add(article2);
            } else {
                app.nabd.news.Article copy = article2.copy();
                copy.alsoCount = list3.size();
                copy.alsoNames = join(list3);
                arrayList4.add(copy);
            }
        }
        return arrayList4;
    }

    private static java.lang.String nameOf(android.content.Context context, app.nabd.news.Article article) {
        java.lang.String displayName = app.nabd.news.Catalog.displayName(context, article.sourceId);
        return (displayName == null || displayName.length() <= 0) ? article.sourceName == null ? "" : article.sourceName : displayName;
    }

    private static java.lang.String join(java.util.List<java.lang.String> list) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.String str : list) {
            if (sb.length() > 0) {
                sb.append("، ");
            }
            sb.append(str);
        }
        return sb.toString();
    }
}
