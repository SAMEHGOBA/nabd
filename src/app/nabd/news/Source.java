package app.nabd.news;

import java.util.ArrayList;
import java.util.List;

public class Source {
    public final String id;
    public final String name;
    public final String initial;
    public final int color;
    public final List<Feed> feeds = new ArrayList<>();

    public Source(String id, String name, String initial, int color) {
        this.id = id;
        this.name = name;
        this.initial = initial;
        this.color = color;
    }

    public Source feed(String url, String category) {
        feeds.add(new Feed(url, category));
        return this;
    }

    public static class Feed {
        public final String url;
        public final String category;

        public Feed(String url, String category) {
            this.url = url;
            this.category = category;
        }
    }
}
