package app.nabd.news;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SettingsActivity extends Activity {

    private final List<Source> sources = Catalog.sources();
    private Set<String> enabled;
    private BaseAdapter adapter;
    private ListView list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        Ui.fonts(findViewById(android.R.id.content), this);

        enabled = new LinkedHashSet<>(Store.enabled(this));
        list = (ListView) findViewById(R.id.sourceList);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btnAll).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                for (Source s : sources) enabled.add(s.id);
                persist();
            }
        });
        findViewById(R.id.btnNone).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                enabled.clear();
                persist();
            }
        });

        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return sources.size();
            }

            @Override
            public Object getItem(int position) {
                return sources.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = convertView;
                if (v == null) {
                    v = LayoutInflater.from(SettingsActivity.this)
                            .inflate(R.layout.item_source_setting, parent, false);
                    Ui.fonts(v, SettingsActivity.this);
                }
                final Source s = sources.get(position);
                TextView initial = (TextView) v.findViewById(R.id.srcInitial);
                TextView name = (TextView) v.findViewById(R.id.srcName);
                TextView meta = (TextView) v.findViewById(R.id.srcMeta);
                Switch sw = (Switch) v.findViewById(R.id.srcSwitch);

                initial.setText(s.initial);
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                bg.setColor(s.color);
                initial.setBackground(bg);
                name.setText(s.name);
                meta.setText(metaFor(s));

                sw.setOnCheckedChangeListener(null);
                sw.setChecked(enabled.contains(s.id));
                sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton button, boolean checked) {
                        if (checked) enabled.add(s.id);
                        else enabled.remove(s.id);
                        Store.setEnabled(SettingsActivity.this, enabled);
                    }
                });
                return v;
            }
        };
        list.setAdapter(adapter);

        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            ((TextView) findViewById(R.id.versionLine)).setText(getString(R.string.version_line, version));
        } catch (Exception ignored) {
        }
    }

    private String metaFor(Source s) {
        StringBuilder sb = new StringBuilder();
        Set<String> cats = new LinkedHashSet<>();
        for (Source.Feed f : s.feeds) cats.add(f.category);
        boolean first = true;
        for (String c : cats) {
            if (!first) sb.append(" · ");
            sb.append(c);
            first = false;
        }
        return sb.toString();
    }

    private void persist() {
        Store.setEnabled(this, enabled);
        adapter.notifyDataSetChanged();
    }
}
