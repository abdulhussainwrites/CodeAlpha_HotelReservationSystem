/**
 * What the guest typed in the payment form. It is only used for checking the payment
 * and is never saved: after payment only a masked version (like "Card ending 4242") is kept.
 */
public class PaymentRequest {

    public final PaymentMethod method;
    public final String cardNumber;
    public final String expiry;     // MM/YY
    public final String cvv;
    public final String upiId;

    private PaymentRequest(PaymentMethod method, String cardNumber, String expiry, String cvv, String upiId) {
        this.method = method;
        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvv = cvv;
        this.upiId = upiId;
    }

    public static PaymentRequest card(String cardNumber, String expiry, String cvv) {
        return new PaymentRequest(PaymentMethod.CARD, cardNumber, expiry, cvv, null);
    }

    public static PaymentRequest upi(String upiId) {
        return new PaymentRequest(PaymentMethod.UPI, null, null, null, upiId);
    }

    public static PaymentRequest payAtHotel() {
        return new PaymentRequest(PaymentMethod.PAY_AT_HOTEL, null, null, null, null);
    }
}
