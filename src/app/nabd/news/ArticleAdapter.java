package app.nabd.news;

/* loaded from: classes.dex */
public class ArticleAdapter extends android.widget.BaseAdapter {
    private final android.content.Context ctx;
    private java.util.List<app.nabd.news.Row> data = new java.util.ArrayList();
    private final app.nabd.news.ArticleAdapter.Listener listener;

    public interface Listener {
        void onLongPress(app.nabd.news.Article article);

        void onOpen(app.nabd.news.Article article);

        void onToggleSave(app.nabd.news.Article article);
    }

    public ArticleAdapter(android.content.Context context, app.nabd.news.ArticleAdapter.Listener listener) {
        this.ctx = context;
        this.listener = listener;
    }

    public void setRows(java.util.List<app.nabd.news.Row> list) {
        if (list == null) {
            list = new java.util.ArrayList<>();
        }
        this.data = list;
        notifyDataSetChanged();
    }

    public int articleCount() {
        java.util.Iterator<app.nabd.news.Row> it = this.data.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().type == 0) {
                i++;
            }
        }
        return i;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.data.size();
    }

    @Override // android.widget.Adapter
    public java.lang.Object getItem(int i) {
        return this.data.get(i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 2;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int i) {
        return this.data.get(i).type;
    }

    @Override // android.widget.Adapter
    public android.view.View getView(int i, android.view.View view, android.view.ViewGroup viewGroup) {
        app.nabd.news.Row row = this.data.get(i);
        return row.type == 1 ? header(row, view, viewGroup) : article(row.article, view, viewGroup);
    }

    private android.view.View header(app.nabd.news.Row row, android.view.View view, android.view.ViewGroup viewGroup) {
        if (view == null || view.findViewById(app.nabd.news.R.id.hdrName) == null) {
            view = android.view.LayoutInflater.from(this.ctx).inflate(app.nabd.news.R.layout.item_header, viewGroup, false);
            app.nabd.news.Ui.fonts(view, this.ctx);
        }
        android.widget.TextView textView = (android.widget.TextView) view.findViewById(app.nabd.news.R.id.hdrInitial);
        textView.setText(row.initial);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(row.color);
        textView.setBackground(gradientDrawable);
        ((android.widget.TextView) view.findViewById(app.nabd.news.R.id.hdrName)).setText(row.title);
        ((android.widget.TextView) view.findViewById(app.nabd.news.R.id.hdrCount)).setText(row.count + " خبر");
        view.setOnClickListener(null);
        view.setOnLongClickListener(null);
        return view;
    }

    private android.view.View article(final app.nabd.news.Article article, android.view.View view, android.view.ViewGroup viewGroup) {
        java.lang.String string;
        if (view == null || view.findViewById(app.nabd.news.R.id.title) == null) {
            view = android.view.LayoutInflater.from(this.ctx).inflate(app.nabd.news.R.layout.item_article, viewGroup, false);
            app.nabd.news.ArticleAdapter.Holder holder = new app.nabd.news.ArticleAdapter.Holder();
            holder.box = (android.widget.FrameLayout) view.findViewById(app.nabd.news.R.id.thumbBox);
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
        app.nabd.news.ArticleAdapter.Holder holder2 = (app.nabd.news.ArticleAdapter.Holder) view.getTag();
        holder2.title.setText(article.title);
        java.lang.String displayName = app.nabd.news.Catalog.displayName(this.ctx, article.sourceId);
        android.widget.TextView textView = holder2.pill;
        if (displayName.length() <= 0) {
            displayName = article.sourceName;
        }
        textView.setText(displayName);
        android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable();
        gradientDrawable.setColor(app.nabd.news.Catalog.colorOf(this.ctx, article.sourceId));
        gradientDrawable.setCornerRadius(app.nabd.news.Ui.dp(this.ctx, 6.0f));
        holder2.pill.setBackground(gradientDrawable);
        holder2.time.setText(app.nabd.news.Dates.ago(article.publishedAt));
        if (article.alsoCount > 0) {
            holder2.also.setVisibility(0);
            int i = article.alsoCount + 1;
            android.widget.TextView textView2 = holder2.also;
            if (i == 2) {
                string = this.ctx.getString(app.nabd.news.R.string.dedupe_badge_two);
            } else {
                string = this.ctx.getString(app.nabd.news.R.string.dedupe_badge, java.lang.Integer.valueOf(i));
            }
            textView2.setText(string);
            holder2.also.setContentDescription(this.ctx.getString(app.nabd.news.R.string.dedupe_also, article.alsoNames));
        } else {
            holder2.also.setVisibility(8);
            holder2.also.setText("");
        }
        int colorOf = app.nabd.news.Catalog.colorOf(this.ctx, article.sourceId);
        android.graphics.drawable.GradientDrawable gradientDrawable2 = new android.graphics.drawable.GradientDrawable();
        gradientDrawable2.setColor(colorOf);
        gradientDrawable2.setCornerRadius(app.nabd.news.Ui.dp(this.ctx, 12.0f));
        holder2.box.setBackground(gradientDrawable2);
        app.nabd.news.Source byId = app.nabd.news.Catalog.byId(this.ctx, article.sourceId);
        holder2.initial.setText(byId != null ? byId.initial : "");
        if (article.imageUrl != null && article.imageUrl.length() > 0) {
            holder2.thumb.setVisibility(0);
            holder2.initial.setVisibility(8);
            app.nabd.news.ImageLoader.get().load(article.imageUrl, holder2.thumb);
        } else {
            holder2.thumb.setVisibility(8);
            holder2.thumb.setImageDrawable(null);
            holder2.initial.setVisibility(0);
        }
        boolean isSaved = app.nabd.news.Store.isSaved(this.ctx, article.link);
        holder2.save.setImageResource(isSaved ? app.nabd.news.R.drawable.ic_bookmark_on : app.nabd.news.R.drawable.ic_bookmark);
        holder2.save.setColorFilter(this.ctx.getResources().getColor(isSaved ? app.nabd.news.R.color.accent2 : app.nabd.news.R.color.text2, this.ctx.getTheme()));
        holder2.save.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ArticleAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view2) {
                app.nabd.news.ArticleAdapter.this.listener.onToggleSave(article);
            }
        });
        view.setOnClickListener(new android.view.View.OnClickListener() { // from class: app.nabd.news.ArticleAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view2) {
                app.nabd.news.ArticleAdapter.this.listener.onOpen(article);
            }
        });
        view.setOnLongClickListener(new android.view.View.OnLongClickListener() { // from class: app.nabd.news.ArticleAdapter.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(android.view.View view2) {
                app.nabd.news.ArticleAdapter.this.listener.onLongPress(article);
                return true;
            }
        });
        return view;
    }

    private static class Holder {
        android.widget.TextView also;
        android.widget.FrameLayout box;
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
