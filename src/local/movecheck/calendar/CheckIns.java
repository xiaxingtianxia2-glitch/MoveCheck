package local.movecheck.calendar;

import android.content.SharedPreferences;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** One private set per calendar year, containing 1-based local day numbers. */
final class CheckIns {
    private final SharedPreferences storage;

    CheckIns(SharedPreferences storage) {
        this.storage = storage;
    }

    Set<String> days(int year) {
        return storage.getStringSet(Integer.toString(year), Collections.<String>emptySet());
    }

    boolean contains(LocalDate date) {
        return days(date.getYear()).contains(Integer.toString(date.getDayOfYear()));
    }

    void mark(LocalDate date) {
        // Android owns the value returned by getStringSet. Never modify it in place.
        Set<String> updated = new HashSet<>(days(date.getYear()));
        if (updated.add(Integer.toString(date.getDayOfYear()))) {
            storage.edit().putStringSet(Integer.toString(date.getYear()), updated).apply();
        }
    }
}
