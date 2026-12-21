package app.nabd.news;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.TextView;

public class ReaderActivity extends Activity {

    private String link = "";
    private String title = "";
    private String source = "";
    private String sourceId = "";
    private String image = "";
    private String category = "";
    private long publishedAt = 0L;

    private WebView web;
    private View progress;
    private View errorBox;
    private TextView banner;
    private ImageButton btnSave;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_reader);
        Ui.fonts(findViewById(android.R.id.content), this);

        if (getIntent() != null) {
            link = safe(getIntent().getStringExtra("link"));
            title = safe(getIntent().getStringExtra("title"));
            source = safe(getIntent().getStringExtra("source"));
            sourceId = safe(getIntent().getStringExtra("sid"));
            image = safe(getIntent().getStringExtra("image"));
            category = safe(getIntent().getStringExtra("category"));
            publishedAt = getIntent().getLongExtra("ts", 0L);
        }

        TextView srcView = (TextView) findViewById(R.id.readerSource);
        TextView titleView = (TextView) findViewById(R.id.readerTitle);
        srcView.setText(source);
        titleView.setText(title);
        btnSave = (ImageButton) findViewById(R.id.btnSave);
        banner = (TextView) findViewById(R.id.banner);
        progress = findViewById(R.id.webProgress);
        errorBox = findViewById(R.id.errorBox);
        web = (WebView) findViewById(R.id.web);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                toggleSave();
            }
        });
        findViewById(R.id.btnShare).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                share();
            }
        });
        findViewById(R.id.btnOpen).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openInBrowser();
            }
        });
        findViewById(R.id.btnRetry).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                loadOriginal();
            }
        });

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        web.setBackgroundColor(Ui.isNight(this) ? 0xFF0A1018 : 0xFFFFFFFF);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    progress.setVisibility(View.GONE);
                    if (Store.hasHtml(ReaderActivity.this, link)) showSavedCopy();
                    else showError();
                }
            }
        });

        updateSaveIcon();
        loadOriginal();
    }

    private void loadOriginal() {
        errorBox.setVisibility(View.GONE);
        banner.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        progress.setVisibility(View.VISIBLE);
        if (link.length() == 0) {
            showError();
            return;
        }
        web.loadUrl(link);
    }

    private void showSavedCopy() {
        String html = Store.readHtml(this, link);
        if (html == null || html.length() < 200) {
            showError();
            return;
        }
        errorBox.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        banner.setText(R.string.saved_offline_note);
        banner.setVisibility(View.VISIBLE);
        web.loadDataWithBaseURL(link, html, "text/html", "UTF-8", null);
    }

    private void showError() {
        web.setVisibility(View.GONE);
        progress.setVisibility(View.GONE);
        errorBox.setVisibility(View.VISIBLE);
    }

    private void updateSaveIcon() {
        boolean saved = Store.isSaved(this, link);
        btnSave.setImageResource(saved ? R.drawable.ic_bookmark_on : R.drawable.ic_bookmark);
        btnSave.setColorFilter(getResources().getColor(saved ? R.color.accent2 : R.color.text, getTheme()));
    }

    private void toggleSave() {
        if (Store.isSaved(this, link)) {
            Store.unsave(this, link);
            updateSaveIcon();
            banner.setVisibility(View.GONE);
            Ui.toast(this, getString(R.string.removed_toast));
            return;
        }
        final Article a = new Article();
        a.link = link;
        a.title = title;
        a.sourceName = source;
        a.sourceId = sourceId;
        a.imageUrl = image;
        a.category = category;
        a.publishedAt = publishedAt;
        a.id = link;
        Store.saveArticle(this, a);
        updateSaveIcon();
        Ui.toast(this, getString(R.string.saving_toast));
        Offline.fetch(this, a, new Offline.Done() {
            @Override
            public void done(boolean ok) {
                Ui.toast(ReaderActivity.this, getString(ok ? R.string.saved_toast : R.string.saved_partial));
            }
        });
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, title + "\n" + link);
        try {
            startActivity(Intent.createChooser(i, getString(R.string.share)));
        } catch (Exception ignored) {
        }
    }

    private void openInBrowser() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (ActivityNotFoundException e) {
            Ui.toast(this, getString(R.string.no_browser));
        } catch (Exception e) {
            Ui.toast(this, getString(R.string.no_browser));
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
