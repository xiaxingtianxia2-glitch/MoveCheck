package local.movecheck.calendar;

import java.time.LocalDate;

/** Months stay intact when a narrow screen needs more than one strip. */
final class YearGrid {
    final int year, bands, columns, length;
    final int[] first = new int[13]; // day of year for each month, plus the end sentinel
    final int[] offset; // weekday of the first square of each strip, Sunday = 0

    YearGrid(int year, int bands) {
        this.year = year;
        this.bands = bands;
        offset = new int[bands];
        LocalDate jan = LocalDate.of(year, 1, 1);
        length = jan.lengthOfYear();
        for (int m = 0; m < 12; m++) first[m] = jan.withMonth(m + 1).getDayOfYear();
        first[12] = length + 1;
        int widest = 0;
        for (int b = 0; b < bands; b++) {
            offset[b] = (jan.getDayOfWeek().getValue() + start(b) - 1) % 7;
            int slots = offset[b] + start(b + 1) - start(b);
            widest = Math.max(widest, (slots + 6) / 7);
        }
        columns = widest;
    }

    int start(int band) {
        return first[band * 12 / bands];
    }

    int slot(int band, int day) {
        return offset[band] + day - start(band);
    }
}
