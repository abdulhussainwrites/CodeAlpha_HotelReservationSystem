import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Checks what the user types: names, phone numbers, e-mails and dates.
 */
public final class Validator {

    private Validator() {
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().matches("[\\p{L} .'-]{2,50}");
    }

    /** Keeps only the digits, e.g. "+91 98765-43210" -> "919876543210". */
    public static String digitsOnly(String phone) {
        return phone == null ? "" : phone.replaceAll("\\D", "");
    }

    public static boolean isValidPhone(String phone) {
        int length = digitsOnly(phone).length();
        return length >= 10 && length <= 13;
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.trim().matches("[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]+");
    }

    /**
     * Understands dd-MM-yyyy and the shortcuts "today", "tomorrow" and "+3" (3 days from today).
     * Returns null if the text is not a valid date.
     */
    public static LocalDate parseDate(String text, LocalDate today) {
        if (text == null) {
            return null;
        }
        String value = text.trim().toLowerCase();
        if (value.equals("today")) {
            return today;
        }
        if (value.equals("tomorrow")) {
            return today.plusDays(1);
        }
        if (value.matches("\\+\\d{1,3}")) {
            return today.plusDays(Integer.parseInt(value.substring(1)));
        }
        try {
            return LocalDate.parse(value, Format.DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
