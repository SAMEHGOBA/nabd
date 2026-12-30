package app.nabd.news;

/* loaded from: classes.dex */
public class AddSourceActivity extends android.app.Activity {
    private static final int[] PALETTE = {-15906911, -14983648, -9823334, -16750244, -4776932, -1683200, -13154481, -15374912};
    private static final java.lang.String[][] PRESETS = {new java.lang.String[]{"BBC عربي", "https://feeds.bbci.co.uk/arabic/rss.xml"}, new java.lang.String[]{"الجزيرة", "https://www.aljazeera.net/rss"}, new java.lang.String[]{"سكاي نيوز عربية", "https://www.skynewsarabia.com/rss"}, new java.lang.String[]{"CNN عربي", "https://arabic.cnn.com/api/v1/rss/rss.xml"}, new java.lang.String[]{"DW عربية", "https://rss.dw.com/rdf/rss-ar-all"}, new java.lang.String[]{"فرانس 24", "https://www.france24.com/ar/rss"}, new java.lang.String[]{"المصري اليوم", "https://www.almasryalyoum.com/rss/rssfeed"}, new java.lang.String[]{"مصراوي", "https://www.masrawy.com/rss/feed/202/%D8%B9%D8%B1%D8%A8-%D9%88%D8%B9%D8%A7%D9%84%D9%85"}, new java.lang.String[]{"الشرق الأوسط", "https://aawsat.com/feed"}, new java.lang.String[]{"RT عربي", "https://arabic.rt.com/rss/"}, new java.lang.String[]{"عرب هاردوير", "https://www.arabhardware.net/feed"}, new java.lang.String[]{"آي تي بيزنس", "https://www.aitnews.com/feed"}, new java.lang.String[]{"BBC News", "https://feeds.bbci.co.uk/news/rss.xml"}};
    private android.widget.Button btnCheck;
    private android.widget.TextView errorText;
    private app.nabd.news.FeedDiscovery.Result found;
    private android.widget.EditText nameInput;
    private android.widget.ProgressBar progress;
    private android.view.View resultBox;
    private android.widget.TextView resultMeta;
    private android.widget.TextView resultTitle;
    private java.lang.String section;
    private android.widget.TextView sectionPick;
    private android.widget.EditText urlInput;

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        setContentView(app.nabd.news.R.layout.activity_add_source);
        app.nabd.news.Ui.fonts(findViewById(android.R.id.content), this);
        this.urlInput = (android.widget.EditText) findViewById(app.nabd.news.R.id.urlInput);
        this.nameInput = (android.widget.EditText) findViewById(app.nabd.news.R.id.nameInput);
        this.sectionPick = (android.widget.TextView) findViewById(app.nabd.news.R.id.sectionPick);
        this.errorText = (android.widget.TextView) findViewById(app.nabd.news.R.id.errorText);
        this.resultTitle = (android.widget.TextView) findViewById(app.nabd.news.R.id.resultTitle);
        this.resultMeta = (android.widget.TextView) findViewById(app.nabd.news.R.id.resultMeta);
        this.resultBox = findViewById(app.nabd.news.R.id.resultBox);
        this.progress = (android.widget.ProgressBar) findViewById(app.nabd.news.R.id.checkProgress);
        this.btnCheck = (android.widget.Button) findViewById(app.nabd.news.R.id.btnCheck);
        java.util.List<java.lang.String> sections = app.nabd.news.Store.sections(this);
        java.lang.String str = sections.isEmpty() ? app.nabd.news.Catalog.CAT_WORLD : sections.get(0);
        this.section = str;
        this.sectionPick.setText(str);
        findViewById(app.nabd.news.R.id.btnBack).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.AddSourceActivity.this.finish();
            }
        });
        this.btnCheck.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.AddSourceActivity.this.check();
            }
        });
        this.sectionPick.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.AddSourceActivity.this.pickSection();
            }
        });
        buildPresets();
        findViewById(app.nabd.news.R.id.btnSave).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.AddSourceActivity.this.save();
            }
        });
    }

    private void buildPresets() {
        android.widget.LinearLayout linearLayout = (android.widget.LinearLayout) findViewById(app.nabd.news.R.id.presetRow);
        if (linearLayout == null) {
            return;
        }
        for (final java.lang.String[] strArr : PRESETS) {
            android.widget.TextView textView = new android.widget.TextView(this);
            textView.setText(strArr[0]);
            textView.setTextSize(12.5f);
            textView.setTextColor(getResources().getColor(app.nabd.news.R.color.text));
            textView.setBackgroundResource(app.nabd.news.R.drawable.bg_chip);
            int i = (int) (getResources().getDisplayMetrics().density * 12.0f);
            int i2 = (int) (getResources().getDisplayMetrics().density * 7.0f);
            textView.setPadding(i, i2, i, i2);
            android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, -2);
            layoutParams.setMarginEnd((int) (getResources().getDisplayMetrics().density * 7.0f));
            textView.setLayoutParams(layoutParams);
            textView.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(android.view.View view) {
                    app.nabd.news.AddSourceActivity.this.urlInput.setText(strArr[1]);
                    app.nabd.news.AddSourceActivity.this.check();
                }
            });
            linearLayout.addView(textView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void check() {
        final java.lang.String trim = this.urlInput.getText().toString().trim();
        this.errorText.setVisibility(8);
        this.resultBox.setVisibility(8);
        this.found = null;
        final java.lang.String handleFromInput = app.nabd.news.XTimeline.handleFromInput(trim);
        if (handleFromInput != null) {
            this.progress.setVisibility(0);
            this.btnCheck.setEnabled(false);
            new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.AddSourceActivity.6
                @Override // java.lang.Runnable
                public void run() {
                    final java.util.List<app.nabd.news.Article> fetch = app.nabd.news.XTimeline.fetch(handleFromInput, new app.nabd.news.Source("x_" + handleFromInput, "@" + handleFromInput, "@", -14835214), app.nabd.news.AddSourceActivity.this.section);
                    app.nabd.news.AddSourceActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: app.nabd.news.AddSourceActivity.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            app.nabd.news.AddSourceActivity.this.progress.setVisibility(8);
                            app.nabd.news.AddSourceActivity.this.btnCheck.setEnabled(true);
                            if (fetch.isEmpty()) {
                                app.nabd.news.AddSourceActivity.this.showError(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.err_x));
                                return;
                            }
                            app.nabd.news.AddSourceActivity.this.found = new app.nabd.news.FeedDiscovery.Result();
                            app.nabd.news.AddSourceActivity.this.found.feedUrl = app.nabd.news.XTimeline.feedUrl(handleFromInput);
                            app.nabd.news.AddSourceActivity.this.found.title = "@" + handleFromInput;
                            app.nabd.news.AddSourceActivity.this.found.count = fetch.size();
                            app.nabd.news.AddSourceActivity.this.resultTitle.setText("@" + handleFromInput);
                            app.nabd.news.AddSourceActivity.this.resultMeta.setText(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.x_experimental) + " · " + app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.feed_items, new java.lang.Object[]{java.lang.Integer.valueOf(fetch.size())}));
                            if (app.nabd.news.AddSourceActivity.this.nameInput.getText().toString().trim().length() == 0) {
                                app.nabd.news.AddSourceActivity.this.nameInput.setText("@" + handleFromInput);
                            }
                            app.nabd.news.AddSourceActivity.this.resultBox.setVisibility(0);
                        }
                    });
                }
            }).start();
        } else {
            if (app.nabd.news.FeedDiscovery.normalize(trim) != null) {
                this.progress.setVisibility(0);
                this.btnCheck.setEnabled(false);
                new java.lang.Thread(new java.lang.Runnable() { // from class: app.nabd.news.AddSourceActivity.7
                    @Override // java.lang.Runnable
                    public void run() {
                        final app.nabd.news.FeedDiscovery.Result discover = app.nabd.news.FeedDiscovery.discover(trim);
                        app.nabd.news.AddSourceActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: app.nabd.news.AddSourceActivity.7.1
                            @Override // java.lang.Runnable
                            public void run() {
                                app.nabd.news.AddSourceActivity.this.progress.setVisibility(8);
                                app.nabd.news.AddSourceActivity.this.btnCheck.setEnabled(true);
                                if (discover.ok()) {
                                    app.nabd.news.AddSourceActivity.this.found = discover;
                                    java.lang.String str = discover.title.length() > 0 ? discover.title : trim;
                                    app.nabd.news.AddSourceActivity.this.resultTitle.setText(str);
                                    app.nabd.news.AddSourceActivity.this.resultMeta.setText(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.feed_items, new java.lang.Object[]{java.lang.Integer.valueOf(discover.count)}) + "\n" + discover.feedUrl);
                                    if (app.nabd.news.AddSourceActivity.this.nameInput.getText().toString().trim().length() == 0) {
                                        app.nabd.news.AddSourceActivity.this.nameInput.setText(str);
                                    }
                                    app.nabd.news.AddSourceActivity.this.resultBox.setVisibility(0);
                                    return;
                                }
                                if ("network".equals(discover.error)) {
                                    app.nabd.news.AddSourceActivity.this.showError(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.err_network));
                                } else if ("url".equals(discover.error)) {
                                    app.nabd.news.AddSourceActivity.this.showError(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.err_url));
                                } else {
                                    app.nabd.news.AddSourceActivity.this.showError(app.nabd.news.AddSourceActivity.this.getString(app.nabd.news.R.string.err_no_feed));
                                }
                            }
                        });
                    }
                }).start();
                return;
            }
            showError(getString(app.nabd.news.R.string.err_url));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(java.lang.String str) {
        this.errorText.setText(str);
        this.errorText.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickSection() {
        final java.util.List<java.lang.String> sections = app.nabd.news.Store.sections(this);
        java.util.ArrayList arrayList = new java.util.ArrayList(sections);
        arrayList.add(getString(app.nabd.news.R.string.new_section_dots));
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.section).setItems((java.lang.CharSequence[]) arrayList.toArray(new java.lang.String[0]), new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                if (i >= sections.size()) {
                    app.nabd.news.AddSourceActivity.this.askNewSection();
                    return;
                }
                app.nabd.news.AddSourceActivity.this.section = (java.lang.String) sections.get(i);
                app.nabd.news.AddSourceActivity.this.sectionPick.setText(app.nabd.news.AddSourceActivity.this.section);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askNewSection() {
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(1);
        editText.setHint(app.nabd.news.R.string.new_section_hint);
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.add_section).setView(editText).setPositiveButton(app.nabd.news.R.string.ok, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.AddSourceActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                java.lang.String trim = editText.getText().toString().trim();
                if (trim.length() == 0) {
                    return;
                }
                java.util.List<java.lang.String> sections = app.nabd.news.Store.sections(app.nabd.news.AddSourceActivity.this);
                if (!sections.contains(trim)) {
                    sections.add(trim);
                    app.nabd.news.Store.setSections(app.nabd.news.AddSourceActivity.this, sections);
                }
                app.nabd.news.AddSourceActivity.this.section = trim;
                app.nabd.news.AddSourceActivity.this.sectionPick.setText(app.nabd.news.AddSourceActivity.this.section);
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        app.nabd.news.FeedDiscovery.Result result = this.found;
        if (result == null || !result.ok()) {
            showError(getString(app.nabd.news.R.string.err_no_feed));
            return;
        }
        java.lang.String trim = this.nameInput.getText().toString().trim();
        if (trim.length() == 0) {
            trim = this.found.title.length() > 0 ? this.found.title : this.found.feedUrl;
        }
        boolean z = false;
        java.lang.String str = "custom_" + app.nabd.news.Store.sha1(this.found.feedUrl).substring(0, 10);
        java.lang.String substring = trim.length() > 0 ? trim.substring(0, 1) : "؟";
        int[] iArr = PALETTE;
        int i = iArr[java.lang.Math.abs(str.hashCode()) % iArr.length];
        java.util.List<app.nabd.news.Source> customSources = app.nabd.news.Store.customSources(this);
        java.util.ArrayList arrayList = new java.util.ArrayList();
        for (app.nabd.news.Source source : customSources) {
            if (source.id.equals(str)) {
                arrayList.add(new app.nabd.news.Source(str, trim, substring, i).feed(this.found.feedUrl, this.section));
                z = true;
            } else {
                arrayList.add(source);
            }
        }
        if (!z) {
            arrayList.add(new app.nabd.news.Source(str, trim, substring, i).feed(this.found.feedUrl, this.section));
        }
        app.nabd.news.Store.saveCustomSources(this, arrayList);
        java.util.Set<java.lang.String> enabled = app.nabd.news.Store.enabled(this);
        enabled.add(str);
        app.nabd.news.Store.setEnabled(this, enabled);
        app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.source_added));
        finish();
    }
}
