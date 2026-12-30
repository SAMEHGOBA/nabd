package app.nabd.news;

/* loaded from: classes.dex */
public class SettingsActivity extends android.app.Activity {
    private android.widget.BaseAdapter adapter;
    private java.util.Set<java.lang.String> enabled;
    private java.util.List<app.nabd.news.Source> sources;

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        setContentView(app.nabd.news.R.layout.activity_settings);
        app.nabd.news.Ui.fonts(findViewById(android.R.id.content), this);
        this.sources = app.nabd.news.Catalog.ordered(this);
        this.enabled = new java.util.LinkedHashSet(app.nabd.news.Store.enabled(this));
        android.widget.ListView listView = (android.widget.ListView) findViewById(app.nabd.news.R.id.sourceList);
        findViewById(app.nabd.news.R.id.btnBack).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SettingsActivity.this.finish();
            }
        });
        findViewById(app.nabd.news.R.id.btnAddSource).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SettingsActivity.this.startActivity(new android.content.Intent(app.nabd.news.SettingsActivity.this, (java.lang.Class<?>) app.nabd.news.AddSourceActivity.class));
            }
        });
        findViewById(app.nabd.news.R.id.btnSections).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SettingsActivity.this.startActivity(new android.content.Intent(app.nabd.news.SettingsActivity.this, (java.lang.Class<?>) app.nabd.news.SectionsActivity.class));
            }
        });
        findViewById(app.nabd.news.R.id.btnAll).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                java.util.Iterator it = app.nabd.news.SettingsActivity.this.sources.iterator();
                while (it.hasNext()) {
                    app.nabd.news.SettingsActivity.this.enabled.add(((app.nabd.news.Source) it.next()).id);
                }
                app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                app.nabd.news.Store.setEnabled(settingsActivity, settingsActivity.enabled);
                app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
            }
        });
        findViewById(app.nabd.news.R.id.btnNone).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SettingsActivity.this.enabled.clear();
                app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                app.nabd.news.Store.setEnabled(settingsActivity, settingsActivity.enabled);
                app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
            }
        });
        final android.widget.Switch r0 = (android.widget.Switch) findViewById(app.nabd.news.R.id.swDedupe);
        r0.setChecked(app.nabd.news.Store.dedupe(this));
        r0.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() { // from class: app.nabd.news.SettingsActivity.6
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(android.widget.CompoundButton compoundButton, boolean z) {
                app.nabd.news.Store.setDedupe(app.nabd.news.SettingsActivity.this, z);
            }
        });
        findViewById(app.nabd.news.R.id.dedupeCard).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                r0.setChecked(!r2.isChecked());
            }
        });
        findViewById(app.nabd.news.R.id.creditLine).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                try {
                    app.nabd.news.SettingsActivity.this.startActivity(new android.content.Intent("android.intent.action.VIEW", android.net.Uri.parse("https://facebook.com/samehgoba")));
                } catch (java.lang.Exception e) {
                    app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                    app.nabd.news.Ui.toast(settingsActivity, settingsActivity.getString(app.nabd.news.R.string.no_browser));
                }
            }
        });
        android.widget.BaseAdapter baseAdapter = new android.widget.BaseAdapter() { // from class: app.nabd.news.SettingsActivity.9
            @Override // android.widget.Adapter
            public int getCount() {
                return app.nabd.news.SettingsActivity.this.sources.size();
            }

            @Override // android.widget.Adapter
            public java.lang.Object getItem(int i) {
                return app.nabd.news.SettingsActivity.this.sources.get(i);
            }

            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            @Override // android.widget.Adapter
            public android.view.View getView(final int i, android.view.View view, android.view.ViewGroup viewGroup) {
                if (view == null) {
                    view = android.view.LayoutInflater.from(app.nabd.news.SettingsActivity.this).inflate(app.nabd.news.R.layout.item_source_setting, viewGroup, false);
                    app.nabd.news.Ui.fonts(view, app.nabd.news.SettingsActivity.this);
                }
                final app.nabd.news.Source source = (app.nabd.news.Source) app.nabd.news.SettingsActivity.this.sources.get(i);
                android.widget.TextView textView = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.srcInitial);
                android.widget.TextView textView2 = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.srcName);
                android.widget.TextView textView3 = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.srcMeta);
                android.widget.Switch r3 = (android.widget.Switch) view.findViewById(app.nabd.news.R.id.srcSwitch);
                ((android.widget.TextView) view.findViewById(app.nabd.news.R.id.srcPos)).setText(java.lang.String.valueOf(i + 1));
                textView.setText(source.initial);
                android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
                gradientDrawable.setShape(1);
                gradientDrawable.setColor(source.color);
                textView.setBackground(gradientDrawable);
                java.lang.String displayName = app.nabd.news.Catalog.displayName(app.nabd.news.SettingsActivity.this, source.id);
                if (displayName.length() <= 0) {
                    displayName = source.name;
                }
                textView2.setText(displayName);
                textView3.setText(app.nabd.news.SettingsActivity.this.metaFor(source));
                r3.setOnCheckedChangeListener(null);
                r3.setChecked(app.nabd.news.SettingsActivity.this.enabled.contains(source.id));
                r3.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() { // from class: app.nabd.news.SettingsActivity.9.1
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public void onCheckedChanged(android.widget.CompoundButton compoundButton, boolean z) {
                        if (z) {
                            app.nabd.news.SettingsActivity.this.enabled.add(source.id);
                        } else {
                            app.nabd.news.SettingsActivity.this.enabled.remove(source.id);
                        }
                        app.nabd.news.Store.setEnabled(app.nabd.news.SettingsActivity.this, app.nabd.news.SettingsActivity.this.enabled);
                    }
                });
                view.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.9.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(android.view.View view2) {
                        app.nabd.news.SettingsActivity.this.editSource(source, i);
                    }
                });
                return view;
            }
        };
        this.adapter = baseAdapter;
        listView.setAdapter((android.widget.ListAdapter) baseAdapter);
        try {
            ((android.widget.TextView) findViewById(app.nabd.news.R.id.versionLine)).setText(getString(app.nabd.news.R.string.version_line, new java.lang.Object[]{getPackageManager().getPackageInfo(getPackageName(), 0).versionName}));
        } catch (java.lang.Exception e) {
        }
        findViewById(app.nabd.news.R.id.checkUpdate).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SettingsActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                app.nabd.news.Ui.toast(settingsActivity, "بندور على تحديث…");
                app.nabd.news.Updater.checkNow(settingsActivity);
            }
        });
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.sources = app.nabd.news.Catalog.ordered(this);
        android.widget.BaseAdapter baseAdapter = this.adapter;
        if (baseAdapter != null) {
            baseAdapter.notifyDataSetChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public java.lang.String metaFor(app.nabd.news.Source source) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        java.util.LinkedHashSet<java.lang.String> linkedHashSet = new java.util.LinkedHashSet();
        java.util.Iterator<app.nabd.news.Source.Feed> it = source.feeds.iterator();
        while (it.hasNext()) {
            linkedHashSet.add(app.nabd.news.Catalog.sectionOf(this, source, it.next()));
        }
        boolean z = true;
        for (java.lang.String str : linkedHashSet) {
            if (!z) {
                sb.append(" · ");
            }
            sb.append(str);
            z = false;
        }
        if (app.nabd.news.Catalog.byId(source.id) == null) {
            sb.append(" · ").append(getString(app.nabd.news.R.string.custom_badge));
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editSource(final app.nabd.news.Source source, final int i) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        arrayList.add(getString(app.nabd.news.R.string.rename));
        arrayList.add(getString(app.nabd.news.R.string.move_to_section));
        arrayList.add(getString(app.nabd.news.R.string.change_position));
        final boolean z = app.nabd.news.Catalog.byId(source.id) == null;
        arrayList.add(getString(z ? app.nabd.news.R.string.delete : app.nabd.news.R.string.hide_from_feed));
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.Catalog.displayName(this, source.id)).setItems((java.lang.CharSequence[]) arrayList.toArray(new java.lang.String[0]), new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i2) {
                if (i2 == 0) {
                    app.nabd.news.SettingsActivity.this.rename(source);
                    return;
                }
                if (i2 == 1) {
                    app.nabd.news.SettingsActivity.this.chooseFeed(source);
                    return;
                }
                if (i2 == 2) {
                    app.nabd.news.SettingsActivity.this.changePosition(source, i);
                } else if (z) {
                    app.nabd.news.SettingsActivity.this.deleteSource(source);
                } else {
                    app.nabd.news.SettingsActivity.this.hideSource(source);
                }
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseFeed(final app.nabd.news.Source source) {
        if (source.feeds.size() == 1) {
            pickSection(source, source.feeds.get(0));
            return;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        for (app.nabd.news.Source.Feed feed : source.feeds) {
            arrayList.add(app.nabd.news.Catalog.sectionOf(this, source, feed) + " — " + feed.url);
        }
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.move_to_section).setItems((java.lang.CharSequence[]) arrayList.toArray(new java.lang.String[0]), new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                app.nabd.news.Source source2 = source;
                settingsActivity.pickSection(source2, source2.feeds.get(i));
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changePosition(final app.nabd.news.Source source, int i) {
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(2);
        editText.setHint(app.nabd.news.R.string.position_hint);
        editText.setText(java.lang.String.valueOf(i + 1));
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.change_position).setView(editText).setPositiveButton(app.nabd.news.R.string.ok, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i2) {
                try {
                    app.nabd.news.Store.moveTo(app.nabd.news.SettingsActivity.this, source.id, java.lang.Integer.parseInt(editText.getText().toString().trim()) - 1);
                    app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                    settingsActivity.sources = app.nabd.news.Catalog.ordered(settingsActivity);
                    app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
                } catch (java.lang.Exception e) {
                }
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideSource(app.nabd.news.Source source) {
        this.enabled.remove(source.id);
        app.nabd.news.Store.setEnabled(this, this.enabled);
        this.adapter.notifyDataSetChanged();
        app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.source_hidden));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pickSection(final app.nabd.news.Source source, final app.nabd.news.Source.Feed feed) {
        final java.util.List<java.lang.String> sections = app.nabd.news.Store.sections(this);
        java.util.ArrayList arrayList = new java.util.ArrayList(sections);
        arrayList.add(getString(app.nabd.news.R.string.new_section_dots));
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.section).setItems((java.lang.CharSequence[]) arrayList.toArray(new java.lang.String[0]), new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                if (i >= sections.size()) {
                    app.nabd.news.SettingsActivity.this.askNewSection(source, feed);
                } else {
                    app.nabd.news.Store.setOverride(app.nabd.news.SettingsActivity.this, source.id + "|" + feed.url, (java.lang.String) sections.get(i));
                    app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
                }
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void askNewSection(final app.nabd.news.Source source, final app.nabd.news.Source.Feed feed) {
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(1);
        editText.setHint(app.nabd.news.R.string.new_section_hint);
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.add_section).setView(editText).setPositiveButton(app.nabd.news.R.string.ok, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                java.lang.String trim = editText.getText().toString().trim();
                if (trim.length() == 0) {
                    return;
                }
                java.util.List<java.lang.String> sections = app.nabd.news.Store.sections(app.nabd.news.SettingsActivity.this);
                if (!sections.contains(trim)) {
                    sections.add(trim);
                    app.nabd.news.Store.setSections(app.nabd.news.SettingsActivity.this, sections);
                }
                app.nabd.news.Store.setOverride(app.nabd.news.SettingsActivity.this, source.id + "|" + feed.url, trim);
                app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rename(final app.nabd.news.Source source) {
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(1);
        editText.setText(app.nabd.news.Catalog.displayName(this, source.id));
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.rename).setView(editText).setPositiveButton(app.nabd.news.R.string.ok, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                java.lang.String trim = editText.getText().toString().trim();
                if (trim.length() == 0) {
                    return;
                }
                app.nabd.news.Store.setName(app.nabd.news.SettingsActivity.this, source.id, trim);
                app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteSource(final app.nabd.news.Source source) {
        new android.app.AlertDialog.Builder(this).setMessage(getString(app.nabd.news.R.string.delete_source_q, new java.lang.Object[]{source.name})).setPositiveButton(app.nabd.news.R.string.delete, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SettingsActivity.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                java.util.List<app.nabd.news.Source> customSources = app.nabd.news.Store.customSources(app.nabd.news.SettingsActivity.this);
                java.util.ArrayList arrayList = new java.util.ArrayList();
                for (app.nabd.news.Source source2 : customSources) {
                    if (!source2.id.equals(source.id)) {
                        arrayList.add(source2);
                    }
                }
                app.nabd.news.Store.saveCustomSources(app.nabd.news.SettingsActivity.this, arrayList);
                java.util.Set<java.lang.String> enabled = app.nabd.news.Store.enabled(app.nabd.news.SettingsActivity.this);
                enabled.remove(source.id);
                app.nabd.news.Store.setEnabled(app.nabd.news.SettingsActivity.this, enabled);
                app.nabd.news.SettingsActivity.this.enabled.remove(source.id);
                app.nabd.news.SettingsActivity settingsActivity = app.nabd.news.SettingsActivity.this;
                settingsActivity.sources = app.nabd.news.Catalog.allSources(settingsActivity);
                app.nabd.news.SettingsActivity.this.adapter.notifyDataSetChanged();
                app.nabd.news.SettingsActivity settingsActivity2 = app.nabd.news.SettingsActivity.this;
                app.nabd.news.Ui.toast(settingsActivity2, settingsActivity2.getString(app.nabd.news.R.string.source_removed));
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }
}
