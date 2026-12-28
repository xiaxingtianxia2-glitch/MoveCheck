package local.movecheck.calendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public final class LegendView extends View {
    private final DayTile tile;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;
    private static final String[] NAMES = {"未打卡", "已打卡", "今天"};

    public LegendView(Context context, AttributeSet attrs) {
        super(context, attrs);
        tile = new DayTile(context);
        dp = getResources().getDisplayMetrics().density;
        text.setColor(context.getColor(R.color.muted));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float unit = Math.min(dp, getWidth() / 182f);
        text.setTextSize(12 * unit);
        float y = getHeight() / 2f;
        float baseline = y - (text.ascent() + text.descent()) / 2;
        for (int i = 0; i < NAMES.length; i++) {
            float x = i * 65 * unit;
            tile.draw(canvas, x + 6 * unit, y, 10 * unit, i == 1, i == 2);
            canvas.drawText(NAMES[i], x + 17 * unit, baseline, text);
        }
    }
}
