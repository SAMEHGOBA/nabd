package app.nabd.news;

/* loaded from: classes.dex */
public class RoundedImageView extends android.widget.ImageView {
    private final float radius;

    public RoundedImageView(android.content.Context context) {
        this(context, null);
    }

    public RoundedImageView(android.content.Context context, android.util.AttributeSet attributeSet) {
        super(context, attributeSet);
        this.radius = context.getResources().getDisplayMetrics().density * 12.0f;
        setClipToOutline(true);
        setOutlineProvider(new android.view.ViewOutlineProvider() { // from class: app.nabd.news.RoundedImageView.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(android.view.View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), app.nabd.news.RoundedImageView.this.radius);
            }
        });
    }
}
