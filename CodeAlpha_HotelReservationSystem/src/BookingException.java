/**
 * Thrown when a booking, payment or cancellation is not allowed.
 * The message is written for the user, so it can be shown directly.
 */
public class BookingException extends Exception {

    public BookingException(String message) {
        super(message);
    }
}
