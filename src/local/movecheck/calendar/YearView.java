package local.movecheck.calendar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.time.LocalDate;
import java.util.Set;

/** Draw the entire calendar in one view rather than laying out 365 child views. */
public final class YearView extends View {
    private static final String[] WEEK = {"一", "三", "五"};
    private static final String[] MONTH = {"1月", "2月", "3月", "4月", "5月", "6月",
            "7月", "8月", "9月", "10月", "11月", "12月"};
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean[] marks = new boolean[367];
    private final DayTile tile;
    private final float dp, gap;
    private final int muted, mint;
    private YearGrid grid;
    private int year, currentDay, currentMonth;
    private float pitch, step, axis, labelSpace, textSize;

    public YearView(Context context, AttributeSet attrs) {
        super(context, attrs);
        tile = new DayTile(context);
        dp = getResources().getDisplayMetrics().density;
        gap = getResources().getDimension(R.dimen.row_gap);
        muted = context.getColor(R.color.muted);
        mint = context.getColor(R.color.mint);
    }

    void show(int year, LocalDate now, Set<String> entries) {
        this.year = year;
        currentDay = now.getYear() == year ? now.getDayOfYear() : -1;
        currentMonth = currentDay == -1 ? -1 : now.getMonthValue() - 1;
        for (int i = 1; i <= 366; i++) marks[i] = entries.contains(Integer.toString(i));
        setContentDescription(year + "年运动记录，灰色未打卡，绿色已打卡。" +
                (currentDay < 0 ? "" : marks[currentDay] ? "今日已打卡" : "今日未打卡"));
        requestLayout();
        invalidate();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int bands = width >= 610 * dp ? 1 : width >= 405 * dp ? 2 : 3;
        if (grid == null || grid.year != year || grid.bands != bands) {
            grid = new YearGrid(year, bands);
        }
        axis = 21 * dp;
        pitch = Math.min(24 * dp, (width - axis) / grid.columns);
        axis += (width - axis - pitch * grid.columns) / 2;
        textSize = Math.min(13 * dp, Math.max(11 * dp, pitch * 0.77f));
        labelSpace = textSize + 10 * dp;
        step = labelSpace + 7 * pitch + gap;
        setMeasuredDimension(width, resolveSize((int) Math.ceil(step * bands - gap), heightSpec));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float side = pitch * 0.80f;
        for (int band = 0; band < grid.bands; band++) {
            float top = band * step;
            label.setTextSize(textSize);
            label.setTextAlign(Paint.Align.LEFT);
            for (int month = band * 12 / grid.bands; month < (band + 1) * 12 / grid.bands; month++) {
                int column = grid.slot(band, grid.first[month]) / 7;
                label.setColor(month == currentMonth ? mint : muted);
                label.setFakeBoldText(month == currentMonth);
                canvas.drawText(MONTH[month], axis + column * pitch, top + textSize, label);
            }
            top += labelSpace;
            label.setTextAlign(Paint.Align.CENTER);
            label.setColor(muted);
            label.setFakeBoldText(false);
            label.setTextSize(Math.min(textSize, pitch * 0.86f));
            float center = -(label.ascent() + label.descent()) / 2;
            for (int i = 0; i < WEEK.length; i++) {
                canvas.drawText(WEEK[i], axis - 14 * dp, top + (2 * i + 1.5f) * pitch + center, label);
            }
            for (int day = grid.start(band); day < grid.start(band + 1); day++) {
                int slot = grid.slot(band, day);
                float x = axis + (slot / 7 + 0.5f) * pitch;
                float y = top + (slot % 7 + 0.5f) * pitch;
                tile.draw(canvas, x, y, side, marks[day], day == currentDay);
            }
        }
    }
}
