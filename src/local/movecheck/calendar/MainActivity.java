package local.movecheck.calendar;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;

public final class MainActivity extends Activity implements View.OnClickListener {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("yyyy年M月d日  E", Locale.SIMPLIFIED_CHINESE);

    private CheckIns records;
    private LocalDate today;
    private int year;
    private TextView date, heading, count;
    private Button check;
    private View previous, next;
    private YearView grid;

    private final BroadcastReceiver clock = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            syncDate();
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        records = new CheckIns(getSharedPreferences("movement", MODE_PRIVATE));
        date = (TextView) findViewById(R.id.date);
        heading = (TextView) findViewById(R.id.year);
        count = (TextView) findViewById(R.id.count);
        grid = (YearView) findViewById(R.id.grid);
        check = (Button) findViewById(R.id.check);
        previous = findViewById(R.id.previous);
        next = findViewById(R.id.next);
        previous.setOnClickListener(this);
        next.setOnClickListener(this);
        check.setOnClickListener(this);

        today = LocalDate.now();
        year = today.getYear();
        if (state != null && today.toString().equals(state.getString("date"))) {
            year = state.getInt("year", year);
        }
        render();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("year", year);
        state.putString("date", today.toString());
    }

    @Override protected void onStart() {
        super.onStart();
        // These three protected system broadcasts require no background service or alarm.
        IntentFilter changes = new IntentFilter(Intent.ACTION_DATE_CHANGED);
        changes.addAction(Intent.ACTION_TIME_CHANGED);
        changes.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        registerReceiver(clock, changes);
    }

    @Override protected void onResume() {
        super.onResume();
        syncDate();
    }

    @Override protected void onStop() {
        unregisterReceiver(clock);
        super.onStop();
    }

    private void syncDate() {
        LocalDate now = LocalDate.now();
        if (!now.equals(today)) {
            today = now;
            year = today.getYear();
            render();
        }
    }

    @Override public void onClick(View source) {
        // Sample the device clock at the tap, even if a midnight broadcast is still queued.
        syncDate();
        if (source == check) {
            records.mark(today);
            year = today.getYear();
        } else if (source == previous && year > 1) {
            year--;
        } else if (source == next && year < today.getYear()) {
            year++;
        }
        render();
    }

    private void render() {
        date.setText(DATE.format(today));
        boolean done = records.contains(today);
        int color = getColor(done ? R.color.checked_text : R.color.ink);
        check.setEnabled(!done);
        check.setText(done ? "今日已打卡" : "今日打卡");
        check.setTextColor(color);
        check.setCompoundDrawableTintList(ColorStateList.valueOf(color));

        heading.setText(year + " 年");
        setArrow(previous, year > 1);
        setArrow(next, year < today.getYear());
        Set<String> days = records.days(year);
        grid.show(year, today, days);
        String number = Integer.toString(days.size());
        SpannableString total = new SpannableString("累计 " + number + " 天");
        int end = 3 + number.length();
        total.setSpan(new ForegroundColorSpan(getColor(R.color.title)), 3, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        total.setSpan(new StyleSpan(Typeface.BOLD), 3, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        count.setText(total);
    }

    private static void setArrow(View arrow, boolean enabled) {
        arrow.setEnabled(enabled);
        arrow.setAlpha(enabled ? 1f : 0.3f);
    }
}
