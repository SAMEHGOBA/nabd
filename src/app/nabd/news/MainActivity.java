package app.nabd.news;

/* loaded from: classes.dex */
public class MainActivity extends android.app.Activity implements app.nabd.news.ArticleAdapter.Listener {
    private static final int TAB_MIXED = 0;
    private static final int TAB_SAVED = 2;
    private static final int TAB_SOURCES = 1;
    private app.nabd.news.ArticleAdapter adapter;
    private android.widget.ImageButton btnLayout;
    private android.widget.ImageButton btnRefresh;
    private android.widget.TextView btnRetry;
    private android.widget.LinearLayout chipRow;
    private android.widget.HorizontalScrollView chipScroll;
    private android.widget.GridView grid;
    private app.nabd.news.GridAdapter gridAdapter;
    private boolean gridMode;
    private boolean lastDedupe;
    private java.util.Set<java.lang.String> lastEnabled;
    private int lastSourceCount;
    private android.widget.ListView list;
    private android.view.View progress;
    private android.widget.TextView pullHint;
    private boolean retryOpensSettings;
    private android.widget.TextView stateBody;
    private android.view.View stateBox;
    private android.widget.TextView stateTitle;
    private android.widget.TextView subline;
    private int tab = 0;
    private java.lang.String section = app.nabd.news.Catalog.CAT_ALL;
    private java.lang.String sourceId = null;

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        setContentView(app.nabd.news.R.layout.activity_main);
        app.nabd.news.Ui.fonts(findViewById(android.R.id.content), this);
        this.list = (android.widget.ListView) findViewById(app.nabd.news.R.id.list);
        this.grid = (android.widget.GridView) findViewById(app.nabd.news.R.id.grid);
        this.chipRow = (android.widget.LinearLayout) findViewById(app.nabd.news.R.id.chipRow);
        this.chipScroll = (android.widget.HorizontalScrollView) findViewById(app.nabd.news.R.id.chipScroll);
        this.stateBox = findViewById(app.nabd.news.R.id.stateBox);
        this.progress = findViewById(app.nabd.news.R.id.progress);
        this.stateTitle = (android.widget.TextView) findViewById(app.nabd.news.R.id.stateTitle);
        this.stateBody = (android.widget.TextView) findViewById(app.nabd.news.R.id.stateBody);
        this.btnRetry = (android.widget.TextView) findViewById(app.nabd.news.R.id.btnRetry);
        this.subline = (android.widget.TextView) findViewById(app.nabd.news.R.id.subline);
        this.pullHint = (android.widget.TextView) findViewById(app.nabd.news.R.id.pullHint);
        this.btnRefresh = (android.widget.ImageButton) findViewById(app.nabd.news.R.id.btnRefresh);
        this.btnLayout = (android.widget.ImageButton) findViewById(app.nabd.news.R.id.btnLayout);
        this.gridMode = "grid".equals(app.nabd.news.Store.layout(this));
        this.adapter = new app.nabd.news.ArticleAdapter(this, this);
        this.gridAdapter = new app.nabd.news.GridAdapter(this, this);
        this.list.setAdapter((android.widget.ListAdapter) this.adapter);
        this.grid.setAdapter((android.widget.ListAdapter) this.gridAdapter);
        findViewById(app.nabd.news.R.id.tabMixed).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.setTab(0);
            }
        });
        findViewById(app.nabd.news.R.id.tabSources).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.setTab(1);
            }
        });
        findViewById(app.nabd.news.R.id.tabSaved).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.setTab(app.nabd.news.MainActivity.TAB_SAVED);
            }
        });
        this.btnRefresh.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.refresh(true);
            }
        });
        this.btnLayout.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.gridMode = !r2.gridMode;
                app.nabd.news.MainActivity mainActivity = app.nabd.news.MainActivity.this;
                app.nabd.news.Store.setLayout(mainActivity, mainActivity.gridMode ? "grid" : "list");
                app.nabd.news.MainActivity.this.applyLayout();
                app.nabd.news.MainActivity.this.list.setSelection(0);
                app.nabd.news.MainActivity.this.grid.setSelection(0);
            }
        });
        findViewById(app.nabd.news.R.id.btnSettings).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.MainActivity.this.startActivity(new android.content.Intent(app.nabd.news.MainActivity.this, (java.lang.Class<?>) app.nabd.news.SettingsActivity.class));
            }
        });
        this.btnRetry.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                if (!app.nabd.news.MainActivity.this.retryOpensSettings) {
                    app.nabd.news.MainActivity.this.refresh(true);
                } else {
                    app.nabd.news.MainActivity.this.startActivity(new android.content.Intent(app.nabd.news.MainActivity.this, (java.lang.Class<?>) app.nabd.news.SettingsActivity.class));
                }
            }
        });
        setupPull(this.list);
        setupPull(this.grid);
        applyLayout();
        this.lastEnabled = app.nabd.news.Store.enabled(this);
        this.lastSourceCount = app.nabd.news.Catalog.allSources(this).size();
        this.lastDedupe = app.nabd.news.Store.dedupe(this);
        render();
        if (java.lang.System.currentTimeMillis() - app.nabd.news.Store.lastFetch(this) > 480000) {
        }
        refresh(true);
        app.nabd.news.Updater.check(this);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        java.util.Set<java.lang.String> enabled = app.nabd.news.Store.enabled(this);
        int size = app.nabd.news.Catalog.allSources(this).size();
        if (app.nabd.news.Store.dedupe(this) != this.lastDedupe) {
            this.lastDedupe = app.nabd.news.Store.dedupe(this);
            render();
        }
        if (!enabled.equals(this.lastEnabled) || size != this.lastSourceCount) {
            this.lastEnabled = enabled;
            this.lastSourceCount = size;
            java.lang.String str = this.sourceId;
            if (str != null && !enabled.contains(str)) {
                this.sourceId = null;
            }
            render();
            refresh(true);
        } else if (this.tab == TAB_SAVED) {
            render();
        }
        if (java.lang.System.currentTimeMillis() - app.nabd.news.Store.lastFetch(this) > 60000) {
            refresh(true);
        }
        app.nabd.news.Updater.check(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyLayout() {
        this.btnLayout.setImageResource(this.gridMode ? app.nabd.news.R.drawable.ic_view_list : app.nabd.news.R.drawable.ic_view_grid);
        this.btnLayout.setContentDescription(getString(this.gridMode ? app.nabd.news.R.string.layout_list : app.nabd.news.R.string.layout_grid));
        if (this.stateBox.getVisibility() == 0) {
            return;
        }
        this.list.setVisibility(this.gridMode ? 8 : 0);
        this.grid.setVisibility(this.gridMode ? 0 : 8);
    }

    private void setupPull(android.view.View view) {
        this.pullHint.setTranslationY(-app.nabd.news.Ui.dp(this, 40.0f));
        view.setOnTouchListener(new android.view.View.OnTouchListener() { // from class: app.nabd.news.MainActivity.8
            boolean active;
            float startY;

            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Code restructure failed: missing block: B:19:0x00c4, code lost:
            
                return false;
             */
            @Override // android.view.View.OnTouchListener
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public boolean onTouch(android.view.View r6, android.view.MotionEvent r7) {
                /*
                    r5 = this;
                    int r6 = r7.getActionMasked()
                    r0 = 1116995584(0x42940000, float:74.0)
                    r1 = 1109393408(0x42200000, float:40.0)
                    r2 = 0
                    r3 = 0
                    switch(r6) {
                        case 0: goto Lb5;
                        case 1: goto L73;
                        case 2: goto Lf;
                        case 3: goto L73;
                        default: goto Ld;
                    }
                Ld:
                    goto Lc4
                Lf:
                    boolean r6 = r5.active
                    if (r6 == 0) goto Lc4
                    float r6 = r7.getY()
                    float r7 = r5.startY
                    float r6 = r6 - r7
                    int r7 = (r6 > r2 ? 1 : (r6 == r2 ? 0 : -1))
                    if (r7 <= 0) goto L72
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    r2 = 1121714176(0x42dc0000, float:110.0)
                    int r7 = app.nabd.news.Ui.dp(r7, r2)
                    float r7 = (float) r7
                    float r6 = java.lang.Math.min(r6, r7)
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    android.widget.TextView r7 = app.nabd.news.MainActivity.access$800(r7)
                    app.nabd.news.MainActivity r2 = app.nabd.news.MainActivity.this
                    r4 = 1116471296(0x428c0000, float:70.0)
                    int r2 = app.nabd.news.Ui.dp(r2, r4)
                    float r2 = (float) r2
                    float r2 = r6 / r2
                    r4 = 1065353216(0x3f800000, float:1.0)
                    float r2 = java.lang.Math.min(r4, r2)
                    r7.setAlpha(r2)
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    android.widget.TextView r7 = app.nabd.news.MainActivity.access$800(r7)
                    app.nabd.news.MainActivity r2 = app.nabd.news.MainActivity.this
                    int r1 = app.nabd.news.Ui.dp(r2, r1)
                    float r1 = (float) r1
                    float r1 = r6 - r1
                    r7.setTranslationY(r1)
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    android.widget.TextView r7 = app.nabd.news.MainActivity.access$800(r7)
                    app.nabd.news.MainActivity r1 = app.nabd.news.MainActivity.this
                    int r0 = app.nabd.news.Ui.dp(r1, r0)
                    float r0 = (float) r0
                    int r6 = (r6 > r0 ? 1 : (r6 == r0 ? 0 : -1))
                    if (r6 <= 0) goto L6c
                    r6 = 2131099704(0x7f060038, float:1.7811769E38)
                    goto L6f
                L6c:
                    r6 = 2131099701(0x7f060035, float:1.7811763E38)
                L6f:
                    r7.setText(r6)
                L72:
                    goto Lc4
                L73:
                    boolean r6 = r5.active
                    if (r6 == 0) goto L8f
                    float r6 = r7.getY()
                    float r7 = r5.startY
                    float r6 = r6 - r7
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    int r7 = app.nabd.news.Ui.dp(r7, r0)
                    float r7 = (float) r7
                    int r6 = (r6 > r7 ? 1 : (r6 == r7 ? 0 : -1))
                    if (r6 <= 0) goto L8f
                    app.nabd.news.MainActivity r6 = app.nabd.news.MainActivity.this
                    r7 = 1
                    app.nabd.news.MainActivity.access$100(r6, r7)
                L8f:
                    r5.active = r3
                    app.nabd.news.MainActivity r6 = app.nabd.news.MainActivity.this
                    android.widget.TextView r6 = app.nabd.news.MainActivity.access$800(r6)
                    android.view.ViewPropertyAnimator r6 = r6.animate()
                    android.view.ViewPropertyAnimator r6 = r6.alpha(r2)
                    app.nabd.news.MainActivity r7 = app.nabd.news.MainActivity.this
                    int r7 = app.nabd.news.Ui.dp(r7, r1)
                    int r7 = -r7
                    float r7 = (float) r7
                    android.view.ViewPropertyAnimator r6 = r6.translationY(r7)
                    r0 = 180(0xb4, double:8.9E-322)
                    android.view.ViewPropertyAnimator r6 = r6.setDuration(r0)
                    r6.start()
                    goto Lc4
                Lb5:
                    app.nabd.news.MainActivity r6 = app.nabd.news.MainActivity.this
                    boolean r6 = app.nabd.news.MainActivity.access$700(r6)
                    r5.active = r6
                    float r6 = r7.getY()
                    r5.startY = r6
                Lc4:
                    return r3
                */
                throw new UnsupportedOperationException("Method not decompiled: app.nabd.news.MainActivity.AnonymousClass8.onTouch(android.view.View, android.view.MotionEvent):boolean");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean atTop() {
        return this.gridMode ? this.grid.getFirstVisiblePosition() == 0 && (this.grid.getChildCount() == 0 || this.grid.getChildAt(0).getTop() >= 0) : this.list.getFirstVisiblePosition() == 0 && (this.list.getChildCount() == 0 || this.list.getChildAt(0).getTop() >= 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTab(int i) {
        if (this.tab == i) {
            return;
        }
        this.tab = i;
        if (i == 1) {
            this.sourceId = null;
        }
        render();
        if (i == 0 && app.nabd.news.Repo.get(this).all().isEmpty()) {
            refresh(true);
        }
    }

    private void buildChips() {
        this.chipRow.removeAllViews();
        if (this.tab == TAB_SAVED) {
            this.chipScroll.setVisibility(8);
            return;
        }
        this.chipScroll.setVisibility(0);
        if (this.tab == 0) {
            addChip(getString(app.nabd.news.R.string.all), null, app.nabd.news.Catalog.CAT_ALL.equals(this.section), false);
            for (java.lang.String str : app.nabd.news.Store.sections(this)) {
                addChip(str, str, str.equals(this.section), false);
            }
            return;
        }
        java.util.Set<java.lang.String> enabled = app.nabd.news.Store.enabled(this);
        addChip(getString(app.nabd.news.R.string.all), null, this.sourceId == null, true);
        for (app.nabd.news.Source source : app.nabd.news.Catalog.ordered(this)) {
            if (enabled.contains(source.id)) {
                addChip(app.nabd.news.Catalog.displayName(this, source.id), source.id, source.id.equals(this.sourceId), true);
            }
        }
    }

    private void addChip(java.lang.String str, final java.lang.String str2, boolean z, final boolean z2) {
        android.widget.TextView textView = new android.widget.TextView(this);
        textView.setText(str);
        textView.setTextSize(12.5f);
        textView.setTypeface(app.nabd.news.Ui.font(this, z));
        textView.setTextColor(getResources().getColor(z ? app.nabd.news.R.color.chipTextSel : app.nabd.news.R.color.chipText, getTheme()));
        textView.setBackgroundResource(z ? app.nabd.news.R.drawable.bg_chip_sel : app.nabd.news.R.drawable.bg_chip);
        textView.setPadding(app.nabd.news.Ui.dp(this, 14.0f), app.nabd.news.Ui.dp(this, 7.0f), app.nabd.news.Ui.dp(this, 14.0f), app.nabd.news.Ui.dp(this, 7.0f));
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginEnd(app.nabd.news.Ui.dp(this, 8.0f));
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                if (z2) {
                    app.nabd.news.MainActivity.this.sourceId = str2;
                } else {
                    app.nabd.news.MainActivity mainActivity = app.nabd.news.MainActivity.this;
                    java.lang.String str3 = str2;
                    if (str3 == null) {
                        str3 = app.nabd.news.Catalog.CAT_ALL;
                    }
                    mainActivity.section = str3;
                }
                app.nabd.news.MainActivity.this.render();
                app.nabd.news.MainActivity.this.list.setSelection(0);
                app.nabd.news.MainActivity.this.grid.setSelection(0);
            }
        });
        this.chipRow.addView(textView);
    }

    private void updateTabs() {
        int color = getResources().getColor(app.nabd.news.R.color.text, getTheme());
        int color2 = getResources().getColor(app.nabd.news.R.color.text2, getTheme());
        int[] iArr = {app.nabd.news.R.id.iconMixed, app.nabd.news.R.id.iconSources, app.nabd.news.R.id.iconSaved};
        int[] iArr2 = {app.nabd.news.R.id.labelMixed, app.nabd.news.R.id.labelSources, app.nabd.news.R.id.labelSaved};
        int i = 0;
        while (i < 3) {
            android.widget.ImageView imageView = (android.widget.ImageView) findViewById(iArr[i]);
            android.widget.TextView textView = (android.widget.TextView) findViewById(iArr2[i]);
            int i2 = this.tab == i ? color : color2;
            imageView.setImageTintList(android.content.res.ColorStateList.valueOf(i2));
            textView.setTextColor(i2);
            textView.setTypeface(app.nabd.news.Ui.font(this, this.tab == i));
            i++;
        }
    }

    private void updateSubline() {
        java.lang.String string;
        java.lang.String str;
        int i = this.tab;
        if (i == TAB_SAVED) {
            string = getString(app.nabd.news.R.string.saved_count, new java.lang.Object[]{java.lang.Integer.valueOf(app.nabd.news.Store.loadSaved(this).size())});
        } else if (i == 1 && (str = this.sourceId) != null) {
            string = app.nabd.news.Catalog.nameOf(this, str);
        } else {
            string = getString(app.nabd.news.R.string.sources_count, new java.lang.Object[]{java.lang.Integer.valueOf(app.nabd.news.Store.enabled(this).size())});
            long lastFetch = app.nabd.news.Store.lastFetch(this);
            if (lastFetch > 0) {
                string = string + " · " + app.nabd.news.Dates.ago(lastFetch);
            }
        }
        this.subline.setText(string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void render() {
        java.util.List<app.nabd.news.Article> filter;
        if (this.tab == TAB_SAVED) {
            filter = app.nabd.news.Store.loadSaved(this);
        } else {
            app.nabd.news.Repo repo = app.nabd.news.Repo.get(this);
            int i = this.tab;
            filter = repo.filter(i == 0 ? this.section : app.nabd.news.Catalog.CAT_ALL, i == 1 ? this.sourceId : null);
        }
        this.adapter.setRows(rowsFor(filter));
        this.gridAdapter.setData(filter);
        buildChips();
        updateTabs();
        updateSubline();
        if (filter.isEmpty()) {
            if (this.tab == TAB_SAVED) {
                state(app.nabd.news.R.string.saved_empty_title, app.nabd.news.R.string.saved_empty_body, false, -1);
                return;
            }
            if (app.nabd.news.Store.enabled(this).isEmpty()) {
                state(app.nabd.news.R.string.empty_title, app.nabd.news.R.string.no_sources_on, false, app.nabd.news.R.string.settings);
                return;
            } else if (app.nabd.news.Repo.get(this).isLoading()) {
                state(app.nabd.news.R.string.loading, -1, true, -1);
                return;
            } else {
                state(app.nabd.news.R.string.empty_section_title, app.nabd.news.R.string.empty_section_body, false, app.nabd.news.R.string.retry);
                return;
            }
        }
        this.stateBox.setVisibility(8);
        applyLayout();
    }

    private java.util.List<app.nabd.news.Row> rowsFor(java.util.List<app.nabd.news.Article> list) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (!(this.tab == 0 && !this.gridMode)) {
            java.util.Iterator<app.nabd.news.Article> it = list.iterator();
            while (it.hasNext()) {
                arrayList.add(app.nabd.news.Row.of(it.next()));
            }
            return arrayList;
        }
        for (app.nabd.news.Source source : app.nabd.news.Catalog.ordered(this)) {
            java.util.ArrayList arrayList2 = new java.util.ArrayList();
            for (app.nabd.news.Article article : list) {
                if (source.id.equals(article.sourceId)) {
                    arrayList2.add(article);
                }
            }
            if (!arrayList2.isEmpty()) {
                arrayList.add(app.nabd.news.Row.header(app.nabd.news.Catalog.displayName(this, source.id), source.initial, source.color, arrayList2.size()));
                for (int i = 0; i < java.lang.Math.min(3, arrayList2.size()); i++) {
                    arrayList.add(app.nabd.news.Row.of((app.nabd.news.Article) arrayList2.get(i)));
                }
            }
        }
        return arrayList;
    }

    private void state(int i, int i2, boolean z, int i3) {
        this.stateBox.setVisibility(0);
        this.list.setVisibility(8);
        this.grid.setVisibility(8);
        this.progress.setVisibility(z ? 0 : 8);
        if (i > 0) {
            this.stateTitle.setVisibility(0);
            this.stateTitle.setText(i);
        } else {
            this.stateTitle.setVisibility(8);
        }
        if (i2 > 0) {
            this.stateBody.setVisibility(0);
            this.stateBody.setText(i2);
        } else {
            this.stateBody.setVisibility(8);
        }
        this.retryOpensSettings = i3 == app.nabd.news.R.string.settings;
        if (i3 > 0) {
            this.btnRetry.setVisibility(0);
            this.btnRetry.setText(i3);
        } else {
            this.btnRetry.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refresh(boolean z) {
        if (app.nabd.news.Repo.get(this).isLoading()) {
            return;
        }
        if (z && this.adapter.articleCount() == 0 && this.tab != TAB_SAVED) {
            state(app.nabd.news.R.string.loading, -1, true, -1);
        }
        this.btnRefresh.setAlpha(0.4f);
        app.nabd.news.Repo.get(this).refresh(new app.nabd.news.Repo.Cb() { // from class: app.nabd.news.MainActivity.10
            @Override // app.nabd.news.Repo.Cb
            public void done(boolean z2) {
                app.nabd.news.MainActivity.this.btnRefresh.setAlpha(1.0f);
                app.nabd.news.MainActivity.this.render();
                if (!z2) {
                    app.nabd.news.MainActivity mainActivity = app.nabd.news.MainActivity.this;
                    app.nabd.news.Ui.toast(mainActivity, mainActivity.getString(app.nabd.news.R.string.fetch_failed));
                }
            }
        });
    }

    @Override // app.nabd.news.ArticleAdapter.Listener
    public void onOpen(app.nabd.news.Article article) {
        android.content.Intent intent = new android.content.Intent(this, (java.lang.Class<?>) app.nabd.news.ReaderActivity.class);
        intent.putExtra("link", article.link);
        intent.putExtra("title", article.title);
        intent.putExtra("source", article.sourceName);
        intent.putExtra("sid", article.sourceId);
        intent.putExtra("image", article.imageUrl);
        intent.putExtra("category", article.category);
        intent.putExtra("ts", article.publishedAt);
        startActivity(intent);
    }

    @Override // app.nabd.news.ArticleAdapter.Listener
    public void onToggleSave(app.nabd.news.Article article) {
        if (app.nabd.news.Store.isSaved(this, article.link)) {
            app.nabd.news.Store.unsave(this, article.link);
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.removed_toast));
        } else {
            app.nabd.news.Store.saveArticle(this, article);
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.saving_toast));
            app.nabd.news.Offline.fetch(this, article, new app.nabd.news.Offline.Done() { // from class: app.nabd.news.MainActivity.11
                @Override // app.nabd.news.Offline.Done
                public void done(boolean z) {
                    app.nabd.news.MainActivity mainActivity = app.nabd.news.MainActivity.this;
                    app.nabd.news.Ui.toast(mainActivity, mainActivity.getString(z ? app.nabd.news.R.string.saved_toast : app.nabd.news.R.string.saved_partial));
                }
            });
        }
        this.adapter.notifyDataSetChanged();
        this.gridAdapter.notifyDataSetChanged();
        updateSubline();
        if (this.tab == TAB_SAVED) {
            render();
        }
    }

    @Override // app.nabd.news.ArticleAdapter.Listener
    public void onLongPress(app.nabd.news.Article article) {
        android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", article.title + "\n" + article.link);
        try {
            startActivity(android.content.Intent.createChooser(intent, getString(app.nabd.news.R.string.share)));
        } catch (java.lang.Exception e) {
        }
    }
}
