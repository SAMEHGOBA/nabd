package app.nabd.news;

/* loaded from: classes.dex */
public final class Updater {
    private static final java.lang.String API = "https://api.github.com/repos/SAMEHGOBA/nabd/releases/latest";
    private static final java.lang.String APK_NAME = "update.apk";
    private static final java.lang.String KEY_DISMISSED = "dismissed_vc";
    private static final java.lang.String PREF = "updater";
    private static boolean manual;
    private static boolean started;

    public static void checkNow(android.app.Activity activity) {
        manual = true;
        prefs(activity).edit().putLong("last_check", 0L).putInt(KEY_DISMISSED, 0).apply();
        check(activity);
    }

    static void toast(final android.app.Activity activity, final java.lang.String str) {
        activity.runOnUiThread(new java.lang.Runnable() { // from class: app.nabd.news.Updater.8
            @Override // java.lang.Runnable
            public void run() {
                app.nabd.news.Ui.toast(activity, str);
            }
        });
    }

    static java.lang.String upToDateMsg(android.app.Activity activity) {
        android.content.pm.PackageInfo packageInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
        return "إنت على أحدث إصدار — " + packageInfo.versionName + " (" + packageInfo.versionCode + ")";
    }

    private Updater() {
    }

    public static void check(final android.app.Activity activity) {
        if (activity != null) {
            android.content.SharedPreferences prefs = prefs(activity);
            long j = prefs.getLong("last_check", 0L);
            long currentTimeMillis = java.lang.System.currentTimeMillis();
            if (currentTimeMillis - j >= 21600000) {
                return;
            }
            prefs.edit().putLong("last_check", currentTimeMillis).apply();
            started = true;
            final android.view.View findViewById = activity.findViewById(app.nabd.news.R.id.updateSlot);
            if (findViewById == null) {
                return;
            }
            findViewById.post(new java.lang.Runnable() { // from class: app.nabd.news.Updater.1
                @Override // java.lang.Runnable
                public void run() {
                    java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.Updater.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                app.nabd.news.Updater.fetch(activity, (android.view.ViewGroup) findViewById);
                            } catch (java.lang.Throwable th) {
                            }
                        }
                    }, "nabd-updater");
                    thread.setPriority(1);
                    thread.start();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void fetch(final android.app.Activity activity, final android.view.ViewGroup viewGroup) {
        final java.lang.String str;
        try {
            org.json.JSONObject jSONObject = new org.json.JSONObject(app.nabd.news.Http.text(API));
            final java.lang.String optString = jSONObject.optString("tag_name", "");
            java.lang.String optString2 = jSONObject.optString("body", "");
            org.json.JSONArray optJSONArray = jSONObject.optJSONArray("assets");
            if (optJSONArray != null) {
                for (int i = 0; i < optJSONArray.length(); i++) {
                    org.json.JSONObject jSONObject2 = optJSONArray.getJSONObject(i);
                    if (jSONObject2.optString("name", "").endsWith(".apk")) {
                        str = jSONObject2.optString("browser_download_url", "");
                        break;
                    }
                }
            }
            str = null;
            final int versionCodeOf = versionCodeOf(optString2);
            int versionCode = versionCode(activity);
            if (versionCodeOf > 0 && versionCodeOf > versionCode) {
                if (str != null && str.length() != 0) {
                    if (prefs(activity).getInt(KEY_DISMISSED, 0) >= versionCodeOf) {
                        return;
                    }
                    manual = false;
                    final java.lang.String shaOf = shaOf(optString2);
                    activity.runOnUiThread(new java.lang.Runnable() { // from class: app.nabd.news.Updater.2
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                app.nabd.news.Updater.showCard(activity, viewGroup, optString, versionCodeOf, shaOf, str);
                            } catch (java.lang.Throwable th) {
                            }
                        }
                    });
                    return;
                }
                if (manual) {
                    manual = false;
                    toast(activity, "مفيش ملف تحديث في آخر نسخة على جيت هاب");
                    return;
                }
                return;
            }
            if (manual) {
                manual = false;
                if (versionCodeOf > 0) {
                    toast(activity, "مش لاقي نسخة منشورة على جيت هاب");
                } else {
                    toast(activity, upToDateMsg(activity));
                }
            }
        } catch (java.lang.Throwable th) {
            if (manual) {
                manual = false;
                toast(activity, "مش قادر أوصل لجيت هاب — اتأكد من النت وجرب تاني");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showCard(final android.app.Activity activity, final android.view.ViewGroup viewGroup, java.lang.String str, final int i, final java.lang.String str2, final java.lang.String str3) {
        int dp = app.nabd.news.Ui.dp(activity, 14.0f);
        final android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setLayoutDirection(1);
        linearLayout.setPadding(dp, dp, dp, dp);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setColor(-723207);
        gradientDrawable.setCornerRadius(app.nabd.news.Ui.dp(activity, 16.0f));
        gradientDrawable.setStroke(app.nabd.news.Ui.dp(activity, 1.0f), -1775120);
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setElevation(app.nabd.news.Ui.dp(activity, 6.0f));
        android.widget.TextView textView = new android.widget.TextView(activity);
        textView.setText("فيه تحديث جديد — " + (str.length() > 0 ? str : java.lang.String.valueOf(i)));
        textView.setTextSize(16.0f);
        textView.setTextColor(-16032390);
        textView.setTypeface(app.nabd.news.Ui.font(activity, true));
        linearLayout.addView(textView);
        android.widget.TextView textView2 = new android.widget.TextView(activity);
        textView2.setText("نسخة أحدث من نبض نزلت على جيت هاب. ننزّلها ونتأكد من بصمتها قبل التثبيت.");
        textView2.setTextSize(13.0f);
        textView2.setTextColor(-13416609);
        textView2.setTypeface(app.nabd.news.Ui.font(activity, false));
        textView2.setPadding(0, app.nabd.news.Ui.dp(activity, 6.0f), 0, 0);
        linearLayout.addView(textView2);
        final android.widget.TextView textView3 = new android.widget.TextView(activity);
        textView3.setTextSize(12.0f);
        textView3.setTextColor(-10324854);
        textView3.setTypeface(app.nabd.news.Ui.font(activity, false));
        textView3.setPadding(0, app.nabd.news.Ui.dp(activity, 6.0f), 0, 0);
        textView3.setVisibility(8);
        linearLayout.addView(textView3);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setLayoutDirection(1);
        linearLayout2.setPadding(0, app.nabd.news.Ui.dp(activity, 10.0f), 0, 0);
        final android.widget.TextView textView4 = new android.widget.TextView(activity);
        textView4.setText("تحديث");
        textView4.setTextSize(13.0f);
        textView4.setTextColor(-1);
        textView4.setTypeface(app.nabd.news.Ui.font(activity, true));
        textView4.setGravity(17);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setColor(-16032390);
        gradientDrawable2.setCornerRadius(app.nabd.news.Ui.dp(activity, 20.0f));
        textView4.setBackground(gradientDrawable2);
        textView4.setPadding(app.nabd.news.Ui.dp(activity, 20.0f), app.nabd.news.Ui.dp(activity, 8.0f), app.nabd.news.Ui.dp(activity, 20.0f), app.nabd.news.Ui.dp(activity, 8.0f));
        linearLayout2.addView(textView4);
        android.widget.TextView textView5 = new android.widget.TextView(activity);
        textView5.setText("لاحقًا");
        textView5.setTextSize(13.0f);
        textView5.setTextColor(-13416609);
        textView5.setTypeface(app.nabd.news.Ui.font(activity, false));
        textView5.setGravity(17);
        android.graphics.drawable.GradientDrawable gradientDrawable3 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable3.setColor(-1117449);
        gradientDrawable3.setCornerRadius(app.nabd.news.Ui.dp(activity, 20.0f));
        textView5.setBackground(gradientDrawable3);
        textView5.setPadding(app.nabd.news.Ui.dp(activity, 20.0f), app.nabd.news.Ui.dp(activity, 8.0f), app.nabd.news.Ui.dp(activity, 20.0f), app.nabd.news.Ui.dp(activity, 8.0f));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMargins(app.nabd.news.Ui.dp(activity, 10.0f), 0, 0, 0);
        linearLayout2.addView(textView5, layoutParams);
        linearLayout.addView(linearLayout2);
        android.widget.FrameLayout.LayoutParams layoutParams2 = new android.widget.FrameLayout.LayoutParams(-1, -2);
        layoutParams2.gravity = 48;
        layoutParams2.setMargins(app.nabd.news.Ui.dp(activity, 12.0f), app.nabd.news.Ui.dp(activity, 12.0f), app.nabd.news.Ui.dp(activity, 12.0f), 0);
        viewGroup.addView(linearLayout, layoutParams2);
        final java.lang.Runnable runnable = new java.lang.Runnable() { // from class: app.nabd.news.Updater.3
            @Override // java.lang.Runnable
            public void run() {
                app.nabd.news.Updater.prefs(activity).edit().putInt(app.nabd.news.Updater.KEY_DISMISSED, i).apply();
                try {
                    viewGroup.removeView(linearLayout);
                } catch (java.lang.Throwable th) {
                }
            }
        };
        textView5.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.Updater.4
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                runnable.run();
            }
        });
        textView4.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.Updater.5
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                textView4.setEnabled(false);
                textView4.setAlpha(0.6f);
                textView3.setVisibility(0);
                textView3.setText("بننزّل التحديث…");
                new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.Updater.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        app.nabd.news.Updater.download(activity, str3, str2, textView3, runnable, textView4);
                    }
                }, "nabd-updater-dl").start();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void download(android.app.Activity activity, java.lang.String str, java.lang.String str2, android.widget.TextView textView, java.lang.Runnable runnable, android.widget.TextView textView2) {
        java.net.HttpURLConnection httpURLConnection;
        int responseCode;
        java.io.File file = new java.io.File(activity.getCacheDir(), APK_NAME);
        java.net.HttpURLConnection httpURLConnection2 = null;
        try {
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setConnectTimeout(15000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.setRequestProperty("User-Agent", "nabd-updater");
                responseCode = httpURLConnection.getResponseCode();
            } catch (java.lang.Throwable th) {
            }
        } catch (java.lang.Throwable th2) {
        }
        try {
            if (responseCode < 200 || responseCode >= 300) {
                throw new java.io.IOException("HTTP " + responseCode);
            }
            long contentLength = httpURLConnection.getContentLength();
            java.security.MessageDigest messageDigest = java.security.MessageDigest.getInstance("SHA-256");
            java.io.InputStream inputStream = httpURLConnection.getInputStream();
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file);
            byte[] bArr = new byte[16384];
            int i = -1;
            long j = 0;
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    break;
                }
                fileOutputStream.write(bArr, 0, read);
                messageDigest.update(bArr, 0, read);
                j += read;
                if (contentLength > 0) {
                    int i2 = (int) ((100 * j) / contentLength);
                    if (i2 / 5 != i / 5) {
                        setStatus(textView, "بننزّل التحديث… " + i2 + "٪");
                        i = i2;
                    }
                }
            }
            fileOutputStream.close();
            inputStream.close();
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            byte[] digest = messageDigest.digest();
            for (byte b : digest) {
                sb.append(java.lang.String.format("%02x", java.lang.Byte.valueOf(b)));
            }
            java.lang.String sb2 = sb.toString();
            if (str2 != null && str2.length() != 0) {
                if (sb2.equalsIgnoreCase(str2)) {
                    setStatus(textView, "البصمة مطابقة. بنفتح التثبيت…");
                    install(activity, textView, textView2);
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                        return;
                    }
                    return;
                }
                file.delete();
                setStatus(textView, "الملف اللي نزل مش مطابق للبصمة. اترفض ومش هيتثبّت.");
                reset(textView2);
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                    return;
                }
                return;
            }
            file.delete();
            setStatus(textView, "الإصدار مش مكتوب فيه بصمة SHA-256، فمش هثبّت أي حاجة.");
            reset(textView2);
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
            }
        } catch (java.lang.Throwable th3) {
            httpURLConnection2 = httpURLConnection;
            try {
                file.delete();
            } catch (java.lang.Throwable th4) {
            }
            try {
                setStatus(textView, "معرفتش أنزّل التحديث. جرّب تاني بعد شوية.");
                reset(textView2);
            } finally {
                if (httpURLConnection2 != null) {
                    httpURLConnection2.disconnect();
                }
            }
        }
    }

    private static void install(android.app.Activity activity, android.widget.TextView textView, android.widget.TextView textView2) {
        try {
        } catch (java.lang.Throwable th) {
            setStatus(textView, "معرفتش أفتح المثبّت. نزّل النسخة من صفحة الإصدارات على جيت هاب.");
        }
        if (android.os.Build.VERSION.SDK_INT >= 26 && !activity.getPackageManager().canRequestPackageInstalls()) {
            setStatus(textView, "لازم تسمح لـنبض إنه يثبّت تطبيقات، وبعدها دوس تحديث تاني.");
            android.content.Intent intent = new android.content.Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", android.net.Uri.parse("package:" + activity.getPackageName()));
            intent.addFlags(268435456);
            activity.startActivity(intent);
            reset(textView2);
            return;
        }
        android.net.Uri parse = android.net.Uri.parse("content://app.nabd.news.apk/update.apk");
        android.content.Intent intent2 = new android.content.Intent("android.intent.action.VIEW");
        intent2.setDataAndType(parse, "application/vnd.android.package-archive");
        intent2.addFlags(268435457);
        activity.startActivity(intent2);
        setStatus(textView, "افتح التثبيت من الشاشة اللي ظهرت.");
        reset(textView2);
    }

    private static void reset(final android.widget.TextView textView) {
        textView.post(new java.lang.Runnable() { // from class: app.nabd.news.Updater.6
            @Override // java.lang.Runnable
            public void run() {
                textView.setEnabled(true);
                textView.setAlpha(1.0f);
            }
        });
    }

    private static void setStatus(final android.widget.TextView textView, final java.lang.String str) {
        textView.post(new java.lang.Runnable() { // from class: app.nabd.news.Updater.7
            @Override // java.lang.Runnable
            public void run() {
                textView.setVisibility(0);
                textView.setText(str);
            }
        });
    }

    static int versionCodeOf(java.lang.String str) {
        if (str == null) {
            return -1;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?im)^\\s*versionCode\\s*:\\s*(\\d+)\\s*$").matcher(str);
        if (!matcher.find()) {
            return -1;
        }
        try {
            return java.lang.Integer.parseInt(matcher.group(1));
        } catch (java.lang.Throwable th) {
            return -1;
        }
    }

    static java.lang.String shaOf(java.lang.String str) {
        if (str == null) {
            return null;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?i)SHA-256\\s*:\\s*([0-9a-f]{64})").matcher(str);
        if (matcher.find()) {
            return matcher.group(1).toLowerCase();
        }
        return null;
    }

    private static int versionCode(android.app.Activity activity) {
        try {
            return activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionCode;
        } catch (java.lang.Throwable th) {
            return -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static android.content.SharedPreferences prefs(android.content.Context context) {
        return context.getSharedPreferences(PREF, 0);
    }
}
