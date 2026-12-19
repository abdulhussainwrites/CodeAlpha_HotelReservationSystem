import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * One booking: who, which room, which dates, how much, and how it was paid.
 */
public class Reservation {

    public enum Status { CONFIRMED, CANCELLED }

    /** Tax added on top of the room price. */
    public static final double TAX_RATE = 0.12;

    private final String id;
    private final Guest guest;
    private final int roomNumber;
    private final RoomCategory category;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double nightlyRate;      // price per night at the time of booking
    private Status status;
    private final Payment payment;
    private final LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;

    public Reservation(String id, Guest guest, int roomNumber, RoomCategory category,
                       LocalDate checkIn, LocalDate checkOut, double nightlyRate,
                       Status status, Payment payment, LocalDateTime bookedAt, LocalDateTime cancelledAt) {
        this.id = id;
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.category = category;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nightlyRate = nightlyRate;
        this.status = status;
        this.payment = payment;
        this.bookedAt = bookedAt;
        this.cancelledAt = cancelledAt;
    }

    // ---------- Getters ----------

    public String getId() { return id; }
    public Guest getGuest() { return guest; }
    public int getRoomNumber() { return roomNumber; }
    public RoomCategory getCategory() { return category; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getNightlyRate() { return nightlyRate; }
    public Status getStatus() { return status; }
    public Payment getPayment() { return payment; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }

    public boolean isCancelled() {
        return status == Status.CANCELLED;
    }

    // ---------- Cost ----------

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getSubtotal() {
        return Format.round2(nightlyRate * getNights());
    }

    public double getTax() {
        return Format.round2(getSubtotal() * TAX_RATE);
    }

    public double getTotal() {
        return Format.round2(getSubtotal() + getTax());
    }

    // ---------- Status ----------

    /** Does this booking use the room at any time between checkIn (inclusive) and checkOut (exclusive)? */
    public boolean overlaps(LocalDate otherIn, LocalDate otherOut) {
        return !isCancelled() && otherIn.isBefore(checkOut) && otherOut.isAfter(checkIn);
    }

    /** The guest sleeps in the room on this night. */
    public boolean occupiesNight(LocalDate night) {
        return !isCancelled() && !night.isBefore(checkIn) && night.isBefore(checkOut);
    }

    /** A friendly status: Upcoming, In stay, Completed or Cancelled. */
    public String getDisplayStatus(LocalDate today) {
        if (isCancelled()) {
            return "Cancelled";
        }
        if (!today.isBefore(checkOut)) {
            return "Completed";
        }
        if (!today.isBefore(checkIn)) {
            return "In stay";
        }
        return "Upcoming";
    }

    public void cancel(LocalDateTime when, double refundAmount) {
        this.status = Status.CANCELLED;
        this.cancelledAt = when;
        this.payment.setRefundedAmount(refundAmount);
    }

    // ---------- Booking details (receipt) ----------

    public String getDetailsText(LocalDate today) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========== BOOKING DETAILS ===========\n");
        sb.append(String.format("Booking ID    : %s%n", id));
        sb.append(String.format("Status        : %s%n", getDisplayStatus(today)));
        sb.append(String.format("Guest         : %s%n", guest.getName()));
        sb.append(String.format("Phone         : %s%n", guest.getPhone()));
        sb.append(String.format("Email         : %s%n", guest.getEmail()));
        sb.append(String.format("Room          : %d (%s)%n", roomNumber, category.getLabel()));
        sb.append(String.format("Check-in      : %s (from 12:00)%n", Format.date(checkIn)));
        sb.append(String.format("Check-out     : %s (until 11:00)%n", Format.date(checkOut)));
        sb.append(String.format("Nights        : %d%n", getNights()));
        sb.append("---------------------------------------\n");
        sb.append(String.format("Rate / night  : %s%n", Format.money(nightlyRate)));
        sb.append(String.format("Subtotal      : %s%n", Format.money(getSubtotal())));
        sb.append(String.format("Tax (%d%%)     : %s%n", Math.round(TAX_RATE * 100), Format.money(getTax())));
        sb.append(String.format("TOTAL         : %s%n", Format.money(getTotal())));
        sb.append("---------------------------------------\n");
        sb.append(String.format("Payment       : %s%n", payment.getDetail()));
        sb.append(String.format("Payment status: %s%n", payment.getStatusText(isCancelled())));
        sb.append(String.format("Reference     : %s%n", payment.getReference()));
        if (payment.getAmountPaid() > 0) {
            sb.append(String.format("Amount paid   : %s%n", Format.money(payment.getAmountPaid())));
        }
        if (isCancelled()) {
            sb.append(String.format("Refunded      : %s%n", Format.money(payment.getRefundedAmount())));
            sb.append(String.format("Cancelled on  : %s%n", Format.dateTime(cancelledAt)));
        }
        sb.append(String.format("Booked on     : %s%n", Format.dateTime(bookedAt)));
        sb.append("=======================================");
        return sb.toString();
    }
}
