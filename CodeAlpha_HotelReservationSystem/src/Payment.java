/**
 * The result of a successful (simulated) payment for one reservation.
 * Only safe information is stored: a reference number and a masked description.
 */
public class Payment {

    private final PaymentMethod method;
    private final String reference;     // e.g. TXN48201937
    private final String detail;        // e.g. "Card ending 4242"
    private final double amountPaid;
    private double refundedAmount;

    public Payment(PaymentMethod method, String reference, String detail, double amountPaid, double refundedAmount) {
        this.method = method;
        this.reference = reference;
        this.detail = detail;
        this.amountPaid = amountPaid;
        this.refundedAmount = refundedAmount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getReference() {
        return reference;
    }

    public String getDetail() {
        return detail;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(double refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    /** Money the hotel keeps after any refund. */
    public double getNetPaid() {
        return Format.round2(amountPaid - refundedAmount);
    }

    /** A short sentence describing the payment state. */
    public String getStatusText(boolean cancelled) {
        if (method == PaymentMethod.PAY_AT_HOTEL) {
            return cancelled ? "Not charged" : "To be paid at the hotel";
        }
        if (refundedAmount <= 0) {
            return cancelled ? "Paid (no refund)" : "Paid";
        }
        return refundedAmount >= amountPaid - 0.005 ? "Fully refunded" : "Partially refunded";
    }
}
