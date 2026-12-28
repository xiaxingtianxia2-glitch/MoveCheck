package local.movecheck.calendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

final class DayTile {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int empty, marked, outline;

    DayTile(Context context) {
        empty = context.getColor(R.color.empty_day);
        marked = context.getColor(R.color.active_day);
        outline = context.getColor(R.color.title);
        paint.setStrokeWidth(1.45f * context.getResources().getDisplayMetrics().density);
    }

    void draw(Canvas canvas, float x, float y, float side, boolean checked, boolean today) {
        float half = side / 2;
        float radius = side * 0.19f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(checked ? marked : empty);
        canvas.drawRoundRect(x - half, y - half, x + half, y + half, radius, radius, paint);
        if (today) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(outline);
            canvas.drawRoundRect(x - half, y - half, x + half, y + half, radius, radius, paint);
        }
    }
}
