package app.nabd.news;

/* loaded from: classes.dex */
public class ReaderActivity extends android.app.Activity {
    private android.widget.TextView banner;
    private android.widget.ImageButton btnSave;
    private android.view.View errorBox;
    private android.view.View progress;
    private android.webkit.WebView web;
    private java.lang.String link = "";
    private java.lang.String title = "";
    private java.lang.String source = "";
    private java.lang.String sourceId = "";
    private java.lang.String image = "";
    private java.lang.String category = "";
    private long publishedAt = 0;

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        setContentView(app.nabd.news.R.layout.activity_reader);
        app.nabd.news.Ui.fonts(findViewById(android.R.id.content), this);
        if (getIntent() != null) {
            this.link = safe(getIntent().getStringExtra("link"));
            this.title = safe(getIntent().getStringExtra("title"));
            this.source = safe(getIntent().getStringExtra("source"));
            this.sourceId = safe(getIntent().getStringExtra("sid"));
            this.image = safe(getIntent().getStringExtra("image"));
            this.category = safe(getIntent().getStringExtra("category"));
            this.publishedAt = getIntent().getLongExtra("ts", 0L);
        }
        android.widget.TextView textView = (android.widget.TextView) findViewById(app.nabd.news.R.id.readerSource);
        android.widget.TextView textView2 = (android.widget.TextView) findViewById(app.nabd.news.R.id.readerTitle);
        textView.setText(this.source);
        textView2.setText(this.title);
        this.btnSave = (android.widget.ImageButton) findViewById(app.nabd.news.R.id.btnSave);
        this.banner = (android.widget.TextView) findViewById(app.nabd.news.R.id.banner);
        this.progress = findViewById(app.nabd.news.R.id.webProgress);
        this.errorBox = findViewById(app.nabd.news.R.id.errorBox);
        this.web = (android.webkit.WebView) findViewById(app.nabd.news.R.id.web);
        findViewById(app.nabd.news.R.id.btnBack).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ReaderActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.ReaderActivity.this.finish();
            }
        });
        this.btnSave.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ReaderActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.ReaderActivity.this.toggleSave();
            }
        });
        findViewById(app.nabd.news.R.id.btnShare).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ReaderActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.ReaderActivity.this.share();
            }
        });
        findViewById(app.nabd.news.R.id.btnOpen).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ReaderActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.ReaderActivity.this.openInBrowser();
            }
        });
        findViewById(app.nabd.news.R.id.btnRetry).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ReaderActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.ReaderActivity.this.loadOriginal();
            }
        });
        android.webkit.WebSettings settings = this.web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(2);
        this.web.setBackgroundColor(app.nabd.news.Ui.isNight(this) ? -16117736 : -1);
        this.web.setWebViewClient(new android.webkit.WebViewClient() { // from class: app.nabd.news.ReaderActivity.6
            @Override // android.webkit.WebViewClient
            public void onPageFinished(android.webkit.WebView webView, java.lang.String str) {
                app.nabd.news.ReaderActivity.this.progress.setVisibility(8);
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(android.webkit.WebView webView, android.webkit.WebResourceRequest webResourceRequest, android.webkit.WebResourceError webResourceError) {
                if (webResourceRequest != null && webResourceRequest.isForMainFrame()) {
                    app.nabd.news.ReaderActivity.this.progress.setVisibility(8);
                    app.nabd.news.ReaderActivity readerActivity = app.nabd.news.ReaderActivity.this;
                    if (app.nabd.news.Store.hasHtml(readerActivity, readerActivity.link)) {
                        app.nabd.news.ReaderActivity.this.showSavedCopy();
                    } else {
                        app.nabd.news.ReaderActivity.this.showError();
                    }
                }
            }
        });
        updateSaveIcon();
        loadOriginal();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadOriginal() {
        this.errorBox.setVisibility(8);
        this.banner.setVisibility(8);
        this.web.setVisibility(0);
        this.progress.setVisibility(0);
        if (this.link.length() == 0) {
            showError();
        } else {
            this.web.loadUrl(this.link);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSavedCopy() {
        java.lang.String readHtml = app.nabd.news.Store.readHtml(this, this.link);
        if (readHtml == null || readHtml.length() < 200) {
            showError();
            return;
        }
        this.errorBox.setVisibility(8);
        this.web.setVisibility(0);
        this.banner.setText(app.nabd.news.R.string.saved_offline_note);
        this.banner.setVisibility(0);
        this.web.loadDataWithBaseURL(this.link, readHtml, "text/html", "UTF-8", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError() {
        this.web.setVisibility(8);
        this.progress.setVisibility(8);
        this.errorBox.setVisibility(0);
    }

    private void updateSaveIcon() {
        boolean isSaved = app.nabd.news.Store.isSaved(this, this.link);
        this.btnSave.setImageResource(isSaved ? app.nabd.news.R.drawable.ic_bookmark_on : app.nabd.news.R.drawable.ic_bookmark);
        this.btnSave.setColorFilter(getResources().getColor(isSaved ? app.nabd.news.R.color.accent2 : app.nabd.news.R.color.text, getTheme()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSave() {
        if (app.nabd.news.Store.isSaved(this, this.link)) {
            app.nabd.news.Store.unsave(this, this.link);
            updateSaveIcon();
            this.banner.setVisibility(8);
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.removed_toast));
            return;
        }
        app.nabd.news.Article article = new app.nabd.news.Article();
        article.link = this.link;
        article.title = this.title;
        article.sourceName = this.source;
        article.sourceId = this.sourceId;
        article.imageUrl = this.image;
        article.category = this.category;
        article.publishedAt = this.publishedAt;
        article.id = this.link;
        app.nabd.news.Store.saveArticle(this, article);
        updateSaveIcon();
        app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.saving_toast));
        app.nabd.news.Offline.fetch(this, article, new app.nabd.news.Offline.Done() { // from class: app.nabd.news.ReaderActivity.7
            @Override // app.nabd.news.Offline.Done
            public void done(boolean z) {
                app.nabd.news.ReaderActivity readerActivity = app.nabd.news.ReaderActivity.this;
                app.nabd.news.Ui.toast(readerActivity, readerActivity.getString(z ? app.nabd.news.R.string.saved_toast : app.nabd.news.R.string.saved_partial));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void share() {
        android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", this.title + "\n" + this.link);
        try {
            startActivity(android.content.Intent.createChooser(intent, getString(app.nabd.news.R.string.share)));
        } catch (java.lang.Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openInBrowser() {
        try {
            startActivity(new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse(this.link)));
        } catch (android.content.ActivityNotFoundException e) {
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.no_browser));
        } catch (java.lang.Exception e2) {
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.no_browser));
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        android.webkit.WebView webView = this.web;
        if (webView == null || !webView.canGoBack()) {
            super.onBackPressed();
        } else {
            this.web.goBack();
        }
    }

    private static java.lang.String safe(java.lang.String str) {
        return str == null ? "" : str;
    }
}
