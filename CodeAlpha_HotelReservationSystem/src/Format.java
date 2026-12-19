import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Helper for printing money and dates the same way everywhere.
 * Change CURRENCY here if you want a different currency symbol.
 */
public final class Format {

    private Format() {
    }

    public static final String CURRENCY = "Rs. ";

    /** dd-MM-yyyy, strict: 31-02-2026 is rejected instead of silently fixed. */
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static String money(double value) {
        String text = String.format(Locale.US, "%,.2f", Math.abs(value));
        return (value < 0 ? "-" : "") + CURRENCY + text;
    }

    public static String date(LocalDate date) {
        return date.format(DATE);
    }

    public static String dateTime(LocalDateTime time) {
        return time.format(DATE_TIME);
    }

    /** Rounds to 2 decimal places (like paise). */
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
