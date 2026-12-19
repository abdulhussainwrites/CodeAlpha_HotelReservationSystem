/**
 * The ways a guest can pay.
 */
public enum PaymentMethod {

    CARD("Credit / Debit card"),
    UPI("UPI"),
    PAY_AT_HOTEL("Pay at hotel");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
