import java.time.YearMonth;
import java.util.Random;

/**
 * Simulates a payment gateway. No real money moves: it only CHECKS the details
 * (card number with the Luhn rule, expiry date, CVV, UPI id format) and creates a payment record.
 *
 * Demo card that passes the checks: 4242 4242 4242 4242, any future expiry, any 3-digit CVV.
 */
public final class PaymentProcessor {

    private PaymentProcessor() {
    }

    private static final Random RANDOM = new Random();

    public static Payment process(PaymentRequest request, double amount) throws BookingException {
        switch (request.method) {
            case CARD:
                return payByCard(request, amount);
            case UPI:
                return payByUpi(request, amount);
            default:
                return new Payment(PaymentMethod.PAY_AT_HOTEL, "PAYLATER", "Pay at hotel", 0, 0);
        }
    }

    private static Payment payByCard(PaymentRequest request, double amount) throws BookingException {
        String number = request.cardNumber == null ? "" : request.cardNumber.replaceAll("[ -]", "");
        if (!number.matches("\\d{16}") || !passesLuhn(number)) {
            throw new BookingException("Card number is not valid. (Demo card: 4242 4242 4242 4242)");
        }
        if (!isValidExpiry(request.expiry)) {
            throw new BookingException("Card expiry must be in the future and written as MM/YY, e.g. 12/30.");
        }
        if (request.cvv == null || !request.cvv.trim().matches("\\d{3}")) {
            throw new BookingException("CVV must be 3 digits.");
        }
        String last4 = number.substring(12);
        return new Payment(PaymentMethod.CARD, newReference(), "Card ending " + last4, amount, 0);
    }

    private static Payment payByUpi(PaymentRequest request, double amount) throws BookingException {
        String upi = request.upiId == null ? "" : request.upiId.trim();
        if (!upi.matches("[A-Za-z0-9._-]{2,}@[A-Za-z0-9]{2,}")) {
            throw new BookingException("UPI id looks wrong. Use a format like name@bank.");
        }
        String masked = upi.charAt(0) + "***" + upi.substring(upi.indexOf('@'));
        return new Payment(PaymentMethod.UPI, newReference(), "UPI " + masked, amount, 0);
    }

    private static boolean isValidExpiry(String expiry) {
        if (expiry == null || !expiry.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return false;
        }
        String[] parts = expiry.trim().split("/");
        YearMonth card = YearMonth.of(2000 + Integer.parseInt(parts[1]), Integer.parseInt(parts[0]));
        return !card.isBefore(YearMonth.now());
    }

    /** The Luhn checksum used by real card numbers to catch typing mistakes. */
    static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    private static String newReference() {
        return "TXN" + (10000000 + RANDOM.nextInt(90000000));
    }
}
