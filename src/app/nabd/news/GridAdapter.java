package app.nabd.news;

/* loaded from: classes.dex */
public class GridAdapter extends android.widget.BaseAdapter {
    private final android.content.Context ctx;
    private java.util.List<app.nabd.news.Article> data = new java.util.ArrayList();
    private final app.nabd.news.ArticleAdapter.Listener listener;

    public GridAdapter(android.content.Context context, app.nabd.news.ArticleAdapter.Listener listener) {
        this.ctx = context;
        this.listener = listener;
    }

    public void setData(java.util.List<app.nabd.news.Article> list) {
        if (list == null) {
            list = new java.util.ArrayList<>();
        }
        this.data = list;
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.data.size();
    }

    @Override // android.widget.Adapter
    public app.nabd.news.Article getItem(int i) {
        return this.data.get(i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public android.view.View getView(int i, android.view.View view, android.view.ViewGroup viewGroup) {
        java.lang.String string;
        if (view == null) {
            view = android.view.LayoutInflater.from(this.ctx).inflate(app.nabd.news.R.layout.item_card, viewGroup, false);
            app.nabd.news.GridAdapter.Holder holder = new app.nabd.news.GridAdapter.Holder();
            holder.thumb = (android.widget.ImageView) view.findViewById(app.nabd.news.R.id.thumb);
            holder.initial = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.thumbInitial);
            holder.title = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.title);
            holder.pill = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.sourcePill);
            holder.also = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.alsoBadge);
            holder.time = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.time);
            holder.save = (android.widget.ImageButton) view.findViewById(app.nabd.news.R.id.btnSave);
            view.setTag(holder);
            app.nabd.news.Ui.fonts(view, this.ctx);
        }
        app.nabd.news.GridAdapter.Holder holder2 = (app.nabd.news.GridAdapter.Holder) view.getTag();
        final app.nabd.news.Article item = getItem(i);
        holder2.title.setText(item.title);
        java.lang.String displayName = app.nabd.news.Catalog.displayName(this.ctx, item.sourceId);
        android.widget.TextView textView = holder2.pill;
        if (displayName.length() <= 0) {
            displayName = item.sourceName;
        }
        textView.setText(displayName);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setColor(app.nabd.news.Catalog.colorOf(this.ctx, item.sourceId));
        gradientDrawable.setCornerRadius(app.nabd.news.Ui.dp(this.ctx, 5.0f));
        holder2.pill.setBackground(gradientDrawable);
        holder2.time.setText(app.nabd.news.Dates.ago(item.publishedAt));
        if (item.alsoCount > 0) {
            holder2.also.setVisibility(0);
            int i2 = item.alsoCount + 1;
            android.widget.TextView textView2 = holder2.also;
            if (i2 == 2) {
                string = this.ctx.getString(app.nabd.news.R.string.dedupe_badge_two);
            } else {
                string = this.ctx.getString(app.nabd.news.R.string.dedupe_badge, java.lang.Integer.valueOf(i2));
            }
            textView2.setText(string);
            holder2.also.setContentDescription(this.ctx.getString(app.nabd.news.R.string.dedupe_also, item.alsoNames));
        } else {
            holder2.also.setVisibility(8);
            holder2.also.setText("");
        }
        int colorOf = app.nabd.news.Catalog.colorOf(this.ctx, item.sourceId);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setColor(colorOf);
        gradientDrawable2.setCornerRadius(app.nabd.news.Ui.dp(this.ctx, 12.0f));
        holder2.thumb.setBackground(gradientDrawable2);
        app.nabd.news.Source byId = app.nabd.news.Catalog.byId(this.ctx, item.sourceId);
        holder2.initial.setText(byId != null ? byId.initial : "");
        if (item.imageUrl != null && item.imageUrl.length() > 0) {
            holder2.thumb.setVisibility(0);
            holder2.initial.setVisibility(8);
            app.nabd.news.ImageLoader.get().load(item.imageUrl, holder2.thumb);
        } else {
            holder2.thumb.setVisibility(8);
            holder2.thumb.setImageDrawable(null);
            holder2.initial.setVisibility(0);
        }
        boolean isSaved = app.nabd.news.Store.isSaved(this.ctx, item.link);
        holder2.save.setImageResource(isSaved ? app.nabd.news.R.drawable.ic_bookmark_on : app.nabd.news.R.drawable.ic_bookmark);
        holder2.save.setColorFilter(this.ctx.getResources().getColor(isSaved ? app.nabd.news.R.color.accent2 : app.nabd.news.R.color.text2, this.ctx.getTheme()));
        holder2.save.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.GridAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view2) {
                app.nabd.news.GridAdapter.this.listener.onToggleSave(item);
            }
        });
        view.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.GridAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view2) {
                app.nabd.news.GridAdapter.this.listener.onOpen(item);
            }
        });
        view.setOnLongClickListener(new android.view.View.OnLongClickListener() { // from class: app.nabd.news.GridAdapter.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(android.view.View view2) {
                app.nabd.news.GridAdapter.this.listener.onLongPress(item);
                return true;
            }
        });
        return view;
    }

    private static class Holder {
        android.widget.TextView also;
        android.widget.TextView initial;
        android.widget.TextView pill;
        android.widget.ImageButton save;
        android.widget.ImageView thumb;
        android.widget.TextView time;
        android.widget.TextView title;

        private Holder() {
        }
    }
}
