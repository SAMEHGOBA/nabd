package app.nabd.news;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;
import java.util.Set;

public class MainActivity extends Activity implements ArticleAdapter.Listener {

    private static final int TAB_MIXED = 0;
    private static final int TAB_SOURCES = 1;
    private static final int TAB_SAVED = 2;

    private int tab = TAB_MIXED;
    private String category = Catalog.CAT_ALL;
    private String sourceId = null;

    private ListView list;
    private ArticleAdapter adapter;
    private LinearLayout chipRow;
    private HorizontalScrollView chipScroll;
    private View stateBox;
    private View progress;
    private TextView stateTitle;
    private TextView stateBody;
    private TextView btnRetry;
    private TextView subline;
    private TextView pullHint;
    private ImageButton btnRefresh;
    private Set<String> lastEnabled;
    private boolean retryOpensSettings;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        Ui.fonts(findViewById(android.R.id.content), this);

        list = (ListView) findViewById(R.id.list);
        chipRow = (LinearLayout) findViewById(R.id.chipRow);
        chipScroll = (HorizontalScrollView) findViewById(R.id.chipScroll);
        stateBox = findViewById(R.id.stateBox);
        progress = findViewById(R.id.progress);
        stateTitle = (TextView) findViewById(R.id.stateTitle);
        stateBody = (TextView) findViewById(R.id.stateBody);
        btnRetry = (TextView) findViewById(R.id.btnRetry);
        subline = (TextView) findViewById(R.id.subline);
        pullHint = (TextView) findViewById(R.id.pullHint);
        btnRefresh = (ImageButton) findViewById(R.id.btnRefresh);

        adapter = new ArticleAdapter(this, this);
        list.setAdapter(adapter);

        findViewById(R.id.tabMixed).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                setTab(TAB_MIXED);
            }
        });
        findViewById(R.id.tabSources).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                setTab(TAB_SOURCES);
            }
        });
        findViewById(R.id.tabSaved).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                setTab(TAB_SAVED);
            }
        });
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                refresh(true);
            }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        btnRetry.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (retryOpensSettings) startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                else refresh(true);
            }
        });

        setupPull();
        lastEnabled = Store.enabled(this);
        render();

        long last = Store.lastFetch(this);
        boolean stale = System.currentTimeMillis() - last > 8 * 60 * 1000L;
        if (stale || Repo.get(this).all().isEmpty()) refresh(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Set<String> now = Store.enabled(this);
        if (!now.equals(lastEnabled)) {
            lastEnabled = now;
            if (sourceId != null && !now.contains(sourceId)) sourceId = null;
            render();
            refresh(true);
        } else if (tab == TAB_SAVED) {
            render();
        }
    }

    private void setupPull() {
        pullHint.setTranslationY(-Ui.dp(this, 40));
        list.setOnTouchListener(new View.OnTouchListener() {
            float startY;
            boolean active;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        active = list.getFirstVisiblePosition() == 0
                                && (list.getChildCount() == 0 || list.getChildAt(0).getTop() >= 0);
                        startY = e.getY();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (active) {
                            float dy = e.getY() - startY;
                            if (dy > 0) {
                                float cap = Ui.dp(MainActivity.this, 110);
                                float pull = Math.min(dy, cap);
                                pullHint.setAlpha(Math.min(1f, pull / Ui.dp(MainActivity.this, 70)));
                                pullHint.setTranslationY(pull - Ui.dp(MainActivity.this, 40));
                                pullHint.setText(pull > Ui.dp(MainActivity.this, 74)
                                        ? R.string.release_hint : R.string.pull_hint);
                            }
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (active && e.getY() - startY > Ui.dp(MainActivity.this, 74)) refresh(true);
                        active = false;
                        resetPull();
                        break;
                }
                return false;
            }
        });
    }

    private void resetPull() {
        pullHint.animate().alpha(0f).translationY(-Ui.dp(this, 40)).setDuration(180).start();
    }

    private void setTab(int t) {
        if (tab == t) return;
        tab = t;
        if (t == TAB_SOURCES) sourceId = null;
        render();
        if (t == TAB_MIXED && Repo.get(this).all().isEmpty()) refresh(true);
    }

    private void buildChips() {
        chipRow.removeAllViews();
        if (tab == TAB_SAVED) {
            chipScroll.setVisibility(View.GONE);
            return;
        }
        chipScroll.setVisibility(View.VISIBLE);
        if (tab == TAB_MIXED) {
            for (String c : Catalog.CATEGORIES) {
                addChip(c, c, c.equals(category), false);
            }
        } else {
            Set<String> enabled = Store.enabled(this);
            addChip(getString(R.string.all), null, sourceId == null, true);
            for (Source s : Catalog.sources()) {
                if (enabled.contains(s.id)) addChip(s.name, s.id, s.id.equals(sourceId), true);
            }
        }
    }

    private void addChip(String label, final String key, boolean selected, final boolean isSource) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(12.5f);
        t.setTypeface(Ui.font(this, selected));
        t.setTextColor(getResources().getColor(selected ? R.color.chipTextSel : R.color.chipText, getTheme()));
        t.setBackgroundResource(selected ? R.drawable.bg_chip_sel : R.drawable.bg_chip);
        t.setPadding(Ui.dp(this, 14), Ui.dp(this, 7), Ui.dp(this, 14), Ui.dp(this, 7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(Ui.dp(this, 8));
        t.setLayoutParams(lp);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (isSource) sourceId = key;
                else category = key == null ? Catalog.CAT_ALL : key;
                render();
                list.setSelection(0);
            }
        });
        chipRow.addView(t);
    }

    private void updateTabs() {
        int on = getResources().getColor(R.color.text, getTheme());
        int off = getResources().getColor(R.color.text2, getTheme());
        int[] icons = {R.id.iconMixed, R.id.iconSources, R.id.iconSaved};
        int[] labels = {R.id.labelMixed, R.id.labelSources, R.id.labelSaved};
        for (int i = 0; i < 3; i++) {
            ImageView icon = (ImageView) findViewById(icons[i]);
            TextView label = (TextView) findViewById(labels[i]);
            int color = (tab == i) ? on : off;
            icon.setImageTintList(android.content.res.ColorStateList.valueOf(color));
            label.setTextColor(color);
            label.setTypeface(Ui.font(this, tab == i));
        }
    }

    private void updateSubline() {
        String txt;
        if (tab == TAB_SAVED) {
            txt = getString(R.string.saved_count, Store.loadSaved(this).size());
        } else if (tab == TAB_SOURCES && sourceId != null) {
            txt = Catalog.nameOf(sourceId);
        } else {
            txt = getString(R.string.sources_count, Store.enabled(this).size());
            long last = Store.lastFetch(this);
            if (last > 0) txt = txt + " · " + Dates.ago(last);
        }
        subline.setText(txt);
    }

    private void render() {
        List<Article> data;
        if (tab == TAB_SAVED) {
            data = Store.loadSaved(this);
        } else {
            data = Repo.get(this).filter(tab == TAB_MIXED ? category : Catalog.CAT_ALL,
                    tab == TAB_SOURCES ? sourceId : null);
        }
        adapter.setData(data);
        buildChips();
        updateTabs();
        updateSubline();

        if (data.isEmpty()) {
            if (tab == TAB_SAVED) {
                state(R.string.saved_empty_title, R.string.saved_empty_body, false, -1);
            } else if (Store.enabled(this).isEmpty()) {
                state(R.string.empty_title, R.string.no_sources_on, false, R.string.settings);
            } else if (Repo.get(this).isLoading()) {
                state(R.string.loading, -1, true, -1);
            } else {
                state(R.string.empty_title, R.string.empty_body, false, R.string.retry);
            }
        } else {
            stateBox.setVisibility(View.GONE);
            list.setVisibility(View.VISIBLE);
        }
    }

    private void state(int titleRes, int bodyRes, boolean spinner, int btnRes) {
        stateBox.setVisibility(View.VISIBLE);
        list.setVisibility(View.GONE);
        progress.setVisibility(spinner ? View.VISIBLE : View.GONE);
        if (titleRes > 0) {
            stateTitle.setVisibility(View.VISIBLE);
            stateTitle.setText(titleRes);
        } else {
            stateTitle.setVisibility(View.GONE);
        }
        if (bodyRes > 0) {
            stateBody.setVisibility(View.VISIBLE);
            stateBody.setText(bodyRes);
        } else {
            stateBody.setVisibility(View.GONE);
        }
        retryOpensSettings = btnRes == R.string.settings;
        if (btnRes > 0) {
            btnRetry.setVisibility(View.VISIBLE);
            btnRetry.setText(btnRes);
        } else {
            btnRetry.setVisibility(View.GONE);
        }
    }

    private void refresh(final boolean showState) {
        if (Repo.get(this).isLoading()) return;
        if (showState && adapter.getCount() == 0 && tab != TAB_SAVED) {
            state(R.string.loading, -1, true, -1);
        }
        btnRefresh.setAlpha(0.4f);
        Repo.get(this).refresh(new Repo.Cb() {
            @Override
            public void done(boolean ok) {
                btnRefresh.setAlpha(1f);
                render();
                if (!ok) Ui.toast(MainActivity.this, getString(R.string.fetch_failed));
            }
        });
    }

    @Override
    public void onOpen(Article a) {
        Intent i = new Intent(this, ReaderActivity.class);
        i.putExtra("link", a.link);
        i.putExtra("title", a.title);
        i.putExtra("source", a.sourceName);
        i.putExtra("sid", a.sourceId);
        i.putExtra("image", a.imageUrl);
        i.putExtra("category", a.category);
        i.putExtra("ts", a.publishedAt);
        startActivity(i);
    }

    @Override
    public void onToggleSave(Article a) {
        if (Store.isSaved(this, a.link)) {
            Store.unsave(this, a.link);
            Ui.toast(this, getString(R.string.removed_toast));
        } else {
            Store.saveArticle(this, a);
            adapter.notifyDataSetChanged();
            Ui.toast(this, getString(R.string.saving_toast));
            Offline.fetch(this, a, new Offline.Done() {
                @Override
                public void done(boolean ok) {
                    Ui.toast(MainActivity.this, getString(ok ? R.string.saved_toast : R.string.saved_partial));
                }
            });
        }
        adapter.notifyDataSetChanged();
        updateSubline();
        if (tab == TAB_SAVED) render();
    }

    @Override
    public void onLongPress(Article a) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, a.title + "\n" + a.link);
        try {
            startActivity(Intent.createChooser(i, getString(R.string.share)));
        } catch (Exception ignored) {
        }
    }
}
