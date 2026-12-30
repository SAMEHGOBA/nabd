package app.nabd.news;

/* loaded from: classes.dex */
public class SectionsActivity extends android.app.Activity {
    private android.widget.BaseAdapter adapter;
    private java.util.List<java.lang.String> sections;

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        setContentView(app.nabd.news.R.layout.activity_sections);
        app.nabd.news.Ui.fonts(findViewById(android.R.id.content), this);
        this.sections = app.nabd.news.Store.sections(this);
        android.widget.ListView listView = (android.widget.ListView) findViewById(app.nabd.news.R.id.sectionList);
        final android.widget.EditText editText = (android.widget.EditText) findViewById(app.nabd.news.R.id.newSectionInput);
        findViewById(app.nabd.news.R.id.btnBack).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SectionsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                app.nabd.news.SectionsActivity.this.finish();
            }
        });
        findViewById(app.nabd.news.R.id.btnAddSection).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SectionsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                java.lang.String trim = editText.getText().toString().trim();
                if (trim.length() == 0) {
                    return;
                }
                if (!app.nabd.news.SectionsActivity.this.sections.contains(trim)) {
                    app.nabd.news.SectionsActivity.this.sections.add(trim);
                    app.nabd.news.SectionsActivity sectionsActivity = app.nabd.news.SectionsActivity.this;
                    app.nabd.news.Store.setSections(sectionsActivity, sectionsActivity.sections);
                    editText.setText("");
                    app.nabd.news.SectionsActivity.this.adapter.notifyDataSetChanged();
                    return;
                }
                app.nabd.news.SectionsActivity sectionsActivity2 = app.nabd.news.SectionsActivity.this;
                app.nabd.news.Ui.toast(sectionsActivity2, sectionsActivity2.getString(app.nabd.news.R.string.section_exists));
            }
        });
        android.widget.BaseAdapter baseAdapter = new android.widget.BaseAdapter() { // from class: app.nabd.news.SectionsActivity.3
            @Override // android.widget.Adapter
            public int getCount() {
                return app.nabd.news.SectionsActivity.this.sections.size();
            }

            @Override // android.widget.Adapter
            public java.lang.Object getItem(int i) {
                return app.nabd.news.SectionsActivity.this.sections.get(i);
            }

            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            @Override // android.widget.Adapter
            public android.view.View getView(int i, android.view.View view, android.view.ViewGroup viewGroup) {
                if (view == null) {
                    view = android.view.LayoutInflater.from(app.nabd.news.SectionsActivity.this).inflate(app.nabd.news.R.layout.item_section, viewGroup, false);
                    app.nabd.news.Ui.fonts(view, app.nabd.news.SectionsActivity.this);
                }
                final java.lang.String str = (java.lang.String) app.nabd.news.SectionsActivity.this.sections.get(i);
                ((android.widget.TextView) view.findViewById(app.nabd.news.R.id.secName)).setText(str);
                ((android.widget.TextView) view.findViewById(app.nabd.news.R.id.secMeta)).setText(app.nabd.news.SectionsActivity.this.feedCount(str) + " مصدر");
                view.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SectionsActivity.3.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(android.view.View view2) {
                        app.nabd.news.SectionsActivity.this.rename(str);
                    }
                });
                ((android.widget.ImageButton) view.findViewById(app.nabd.news.R.id.btnDelete)).setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.SectionsActivity.3.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(android.view.View view2) {
                        app.nabd.news.SectionsActivity.this.confirmDelete(str);
                    }
                });
                return view;
            }
        };
        this.adapter = baseAdapter;
        listView.setAdapter((android.widget.ListAdapter) baseAdapter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int feedCount(java.lang.String str) {
        int i = 0;
        for (app.nabd.news.Source source : app.nabd.news.Catalog.allSources(this)) {
            java.util.Iterator<app.nabd.news.Source.Feed> it = source.feeds.iterator();
            while (it.hasNext()) {
                if (str.equals(app.nabd.news.Catalog.sectionOf(this, source, it.next()))) {
                    i++;
                }
            }
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rename(final java.lang.String str) {
        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(1);
        editText.setText(str);
        new android.app.AlertDialog.Builder(this).setTitle(app.nabd.news.R.string.rename).setView(editText).setPositiveButton(app.nabd.news.R.string.ok, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SectionsActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(android.content.DialogInterface dialogInterface, int i) {
                java.lang.String trim = editText.getText().toString().trim();
                if (trim.length() != 0 && !trim.equals(str)) {
                    if (!app.nabd.news.SectionsActivity.this.sections.contains(trim)) {
                        int indexOf = app.nabd.news.SectionsActivity.this.sections.indexOf(str);
                        if (indexOf >= 0) {
                            app.nabd.news.SectionsActivity.this.sections.set(indexOf, trim);
                        }
                        app.nabd.news.SectionsActivity sectionsActivity = app.nabd.news.SectionsActivity.this;
                        app.nabd.news.Store.setSections(sectionsActivity, sectionsActivity.sections);
                        app.nabd.news.SectionsActivity.this.moveFeeds(str, trim);
                        app.nabd.news.SectionsActivity.this.adapter.notifyDataSetChanged();
                        return;
                    }
                    app.nabd.news.SectionsActivity sectionsActivity2 = app.nabd.news.SectionsActivity.this;
                    app.nabd.news.Ui.toast(sectionsActivity2, sectionsActivity2.getString(app.nabd.news.R.string.section_exists));
                }
            }
        }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveFeeds(java.lang.String str, java.lang.String str2) {
        for (app.nabd.news.Source source : app.nabd.news.Catalog.allSources(this)) {
            for (app.nabd.news.Source.Feed feed : source.feeds) {
                if (str.equals(app.nabd.news.Catalog.sectionOf(this, source, feed))) {
                    app.nabd.news.Store.setOverride(this, source.id + "|" + feed.url, str2);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDelete(final java.lang.String str) {
        if (this.sections.size() <= 1) {
            app.nabd.news.Ui.toast(this, getString(app.nabd.news.R.string.need_one_section));
        } else {
            new android.app.AlertDialog.Builder(this).setMessage(getString(app.nabd.news.R.string.delete_section_q, new java.lang.Object[]{str})).setPositiveButton(app.nabd.news.R.string.delete, new android.content.DialogInterface.OnClickListener() { // from class: app.nabd.news.SectionsActivity.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(android.content.DialogInterface dialogInterface, int i) {
                    app.nabd.news.SectionsActivity.this.sections.remove(str);
                    app.nabd.news.SectionsActivity sectionsActivity = app.nabd.news.SectionsActivity.this;
                    app.nabd.news.Store.setSections(sectionsActivity, sectionsActivity.sections);
                    java.lang.String str2 = (java.lang.String) app.nabd.news.SectionsActivity.this.sections.get(0);
                    for (app.nabd.news.Source source : app.nabd.news.Catalog.allSources(app.nabd.news.SectionsActivity.this)) {
                        for (app.nabd.news.Source.Feed feed : source.feeds) {
                            if (str.equals(app.nabd.news.Catalog.sectionOf(app.nabd.news.SectionsActivity.this, source, feed))) {
                                app.nabd.news.Store.setOverride(app.nabd.news.SectionsActivity.this, source.id + "|" + feed.url, str2);
                            }
                        }
                    }
                    app.nabd.news.SectionsActivity.this.adapter.notifyDataSetChanged();
                }
            }).setNegativeButton(app.nabd.news.R.string.cancel, (android.content.DialogInterface.OnClickListener) null).show();
        }
    }
}
