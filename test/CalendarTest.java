package local.movecheck.calendar;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Runs on the build host with the API stubs. No test data is included in the APK. */
public final class CalendarTest {
    private static final Map<String, Set<String>> saved = new HashMap<>();
    private static int writes;

    @SuppressWarnings("unchecked")
    private static SharedPreferences fakeStorage() {
        ClassLoader loader = CalendarTest.class.getClassLoader();
        SharedPreferences.Editor editor = (SharedPreferences.Editor) Proxy.newProxyInstance(loader,
                new Class[]{SharedPreferences.Editor.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "putStringSet":
                            saved.put((String) args[0], new HashSet<>((Set<String>) args[1]));
                            return proxy;
                        case "apply": writes++; return null;
                        default: throw new AssertionError(method);
                    }
                });
        return (SharedPreferences) Proxy.newProxyInstance(loader,
                new Class[]{SharedPreferences.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getStringSet": return saved.getOrDefault(args[0], (Set<String>) args[1]);
                        case "edit": return editor;
                        default: throw new AssertionError(method);
                    }
                });
    }

    private static void verifyCalendar() {
        int total = 0;
        for (int year = 2000; year < 2400; year++) {
            for (int bands : new int[]{1, 2, 3}) {
                YearGrid g = new YearGrid(year, bands);
                int seen = 0;
                for (int b = 0; b < bands; b++) {
                    boolean[] taken = new boolean[7 * g.columns];
                    for (int day = g.start(b); day < g.start(b + 1); day++) {
                        LocalDate date = LocalDate.ofYearDay(year, day);
                        int slot = g.slot(b, day);
                        assert slot % 7 == date.getDayOfWeek().getValue() % 7;
                        assert !taken[slot];
                        taken[slot] = true;
                        assert (date.getMonthValue() - 1) * bands / 12 == b;
                        if (date.getDayOfMonth() == 1) assert g.first[date.getMonthValue() - 1] == day;
                        seen++;
                    }
                }
                assert seen == LocalDate.of(year, 1, 1).lengthOfYear();
                total += seen;
            }
        }
        assert total == 438291;
        assert new YearGrid(2000, 1).columns == 54;
        assert new YearGrid(2100, 1).length == 365;
        System.out.println("PASS: 400 years, 3 display widths, " + total + " dates, no duplicates or gaps");
    }

    private static void verifyCheckIns() {
        CheckIns log = new CheckIns(fakeStorage());
        LocalDate leap = LocalDate.of(2028, 2, 29);
        assert !log.contains(leap);
        log.mark(leap);
        log.mark(leap);
        assert log.contains(leap) && writes == 1;
        assert !log.contains(leap.plusDays(1));
        assert !log.contains(leap.minusDays(1));
        assert !log.contains(LocalDate.of(2027, 3, 1));
        ZoneId shanghai = ZoneId.of("Asia/Shanghai");
        Instant moment = Instant.parse("2028-12-31T15:59:59Z");
        LocalDate before = moment.atZone(shanghai).toLocalDate();
        LocalDate after = moment.plusSeconds(1).atZone(shanghai).toLocalDate();
        assert !before.equals(after);
        assert before.equals(moment.plusSeconds(1).atZone(ZoneId.of("America/New_York")).toLocalDate());
        log.mark(before);
        assert !log.contains(after);
        log.mark(after);
        log = new CheckIns(fakeStorage());
        assert log.days(2028).equals(new HashSet<>(Arrays.asList("60", "366")));
        assert log.days(2029).equals(new HashSet<>(Arrays.asList("1")));
        assert log.contains(before) && log.contains(after) && log.contains(leap);
        assert writes == 3;
        System.out.println("PASS: manual check-in, duplicate, missed days, leap day, local midnight, year and zone changes, record reload");
    }

    public static void main(String[] args) {
        if (!CalendarTest.class.desiredAssertionStatus()) throw new IllegalStateException("Run with -ea");
        verifyCalendar();
        verifyCheckIns();
    }
}
