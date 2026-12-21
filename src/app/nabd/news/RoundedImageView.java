package app.nabd.news;

import android.content.Context;
import android.graphics.Outline;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;

public class RoundedImageView extends ImageView {

    private final float radius;

    public RoundedImageView(Context c) {
        this(c, null);
    }

    public RoundedImageView(Context c, AttributeSet attrs) {
        super(c, attrs);
        radius = 12f * c.getResources().getDisplayMetrics().density;
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
            }
        });
    }
}
