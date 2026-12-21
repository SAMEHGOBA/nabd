package app.nabd.news;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class ArticleAdapter extends BaseAdapter {

    public interface Listener {
        void onOpen(Article a);

        void onToggleSave(Article a);

        void onLongPress(Article a);
    }

    private final Context ctx;
    private final Listener listener;
    private List<Article> data = new ArrayList<>();

    public ArticleAdapter(Context c, Listener l) {
        ctx = c;
        listener = l;
    }

    public void setData(List<Article> list) {
        data = list == null ? new ArrayList<Article>() : list;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Article getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            v = LayoutInflater.from(ctx).inflate(R.layout.item_article, parent, false);
            Holder h = new Holder();
            h.box = (FrameLayout) v.findViewById(R.id.thumbBox);
            h.thumb = (ImageView) v.findViewById(R.id.thumb);
            h.initial = (TextView) v.findViewById(R.id.thumbInitial);
            h.title = (TextView) v.findViewById(R.id.title);
            h.pill = (TextView) v.findViewById(R.id.sourcePill);
            h.time = (TextView) v.findViewById(R.id.time);
            h.save = (ImageButton) v.findViewById(R.id.btnSave);
            v.setTag(h);
            Ui.fonts(v, ctx);
        }
        Holder h = (Holder) v.getTag();
        final Article a = getItem(position);

        h.title.setText(a.title);
        h.pill.setText(a.sourceName);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(Catalog.colorOf(a.sourceId));
        pillBg.setCornerRadius(Ui.dp(ctx, 6));
        h.pill.setBackground(pillBg);
        h.time.setText(Dates.ago(a.publishedAt));

        int color = Catalog.colorOf(a.sourceId);
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(color);
        boxBg.setCornerRadius(Ui.dp(ctx, 12));
        h.box.setBackground(boxBg);
        Source src = Catalog.byId(a.sourceId);
        h.initial.setText(src == null ? "" : src.initial);

        if (a.imageUrl != null && a.imageUrl.length() > 0) {
            h.thumb.setVisibility(View.VISIBLE);
            h.initial.setVisibility(View.GONE);
            ImageLoader.get().load(a.imageUrl, h.thumb);
        } else {
            h.thumb.setVisibility(View.GONE);
            h.thumb.setImageDrawable(null);
            h.initial.setVisibility(View.VISIBLE);
        }

        boolean saved = Store.isSaved(ctx, a.link);
        h.save.setImageResource(saved ? R.drawable.ic_bookmark_on : R.drawable.ic_bookmark);
        h.save.setColorFilter(ctx.getResources().getColor(
                saved ? R.color.accent2 : R.color.text2, ctx.getTheme()));

        h.save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onToggleSave(a);
            }
        });
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onOpen(a);
            }
        });
        v.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                listener.onLongPress(a);
                return true;
            }
        });
        return v;
    }

    private static class Holder {
        FrameLayout box;
        ImageView thumb;
        TextView initial;
        TextView title;
        TextView pill;
        TextView time;
        ImageButton save;
    }
}
