import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * The hotel: its rooms and its reservations, plus all the rules
 * (availability, booking, cancellation and refunds).
 * Both the console and the GUI use this class.
 */
public class Hotel {

    public static final String NAME = "Grand Alpha Hotel";
    public static final int MAX_NIGHTS = 30;
    public static final int MAX_ADVANCE_DAYS = 365;

    private final List<Room> rooms = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private int nextBookingNumber = 1001;

    public Hotel() {
        for (int i = 1; i <= 8; i++) {
            rooms.add(new Room(100 + i, RoomCategory.STANDARD));   // 101-108
        }
        for (int i = 1; i <= 6; i++) {
            rooms.add(new Room(200 + i, RoomCategory.DELUXE));     // 201-206
        }
        for (int i = 1; i <= 4; i++) {
            rooms.add(new Room(300 + i, RoomCategory.SUITE));      // 301-304
        }
    }

    // ---------- Basic access ----------

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public Room findRoom(int number) {
        for (Room room : rooms) {
            if (room.getNumber() == number) {
                return room;
            }
        }
        return null;
    }

    public int getNextBookingNumber() {
        return nextBookingNumber;
    }

    public void setNextBookingNumber(int nextBookingNumber) {
        this.nextBookingNumber = nextBookingNumber;
    }

    /** Used when loading saved data. */
    public void addRestoredReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    // ---------- Searching ----------

    /** Throws a friendly error if the dates cannot be used for a stay. */
    public void validateStay(LocalDate checkIn, LocalDate checkOut, LocalDate today) throws BookingException {
        if (checkIn.isBefore(today)) {
            throw new BookingException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BookingException("Check-out must be after the check-in date.");
        }
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights > MAX_NIGHTS) {
            throw new BookingException("The longest stay is " + MAX_NIGHTS + " nights.");
        }
        if (ChronoUnit.DAYS.between(today, checkIn) > MAX_ADVANCE_DAYS) {
            throw new BookingException("Bookings open only " + MAX_ADVANCE_DAYS + " days in advance.");
        }
    }

    /** A room is free if no confirmed reservation overlaps the requested dates. */
    public boolean isRoomFree(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation r : reservations) {
            if (r.getRoomNumber() == room.getNumber() && r.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    /** All rooms that are free for the dates and big enough for the guests. category may be null (= any). */
    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guests, RoomCategory category) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            boolean categoryOk = category == null || room.getCategory() == category;
            if (categoryOk && room.getCapacity() >= guests && isRoomFree(room, checkIn, checkOut)) {
                result.add(room);
            }
        }
        return result;
    }

    // ---------- Booking ----------

    public Reservation book(Guest guest, int roomNumber, LocalDate checkIn, LocalDate checkOut,
                            int guests, PaymentRequest paymentRequest) throws BookingException {
        validateStay(checkIn, checkOut, LocalDate.now());

        Room room = findRoom(roomNumber);
        if (room == null) {
            throw new BookingException("Room " + roomNumber + " does not exist.");
        }
        if (guests > room.getCapacity()) {
            throw new BookingException("Room " + roomNumber + " sleeps at most " + room.getCapacity() + " guests.");
        }
        if (!isRoomFree(room, checkIn, checkOut)) {
            throw new BookingException("Room " + roomNumber + " is already booked for those dates.");
        }

        // Work out the price, then "charge" it
        int nights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
        double subtotal = Format.round2(room.getPricePerNight() * nights);
        double total = Format.round2(subtotal + Format.round2(subtotal * Reservation.TAX_RATE));
        Payment payment = PaymentProcessor.process(paymentRequest, total);

        String id = "BK" + nextBookingNumber++;
        Reservation reservation = new Reservation(id, guest, roomNumber, room.getCategory(), checkIn, checkOut,
                room.getPricePerNight(), Reservation.Status.CONFIRMED, payment, LocalDateTime.now().withNano(0), null);
        reservations.add(reservation);
        return reservation;
    }

    // ---------- Cancelling ----------

    /** Free cancellation up to 2 days before check-in, 50% refund 1 day before, none on the day. */
    public int getRefundPercent(Reservation reservation, LocalDate today) {
        long daysBefore = ChronoUnit.DAYS.between(today, reservation.getCheckIn());
        if (daysBefore >= 2) {
            return 100;
        }
        return daysBefore == 1 ? 50 : 0;
    }

    public double getRefundAmount(Reservation reservation, LocalDate today) {
        return Format.round2(reservation.getPayment().getAmountPaid() * getRefundPercent(reservation, today) / 100.0);
    }

    /** Cancels a booking and returns the refund amount. */
    public double cancel(String bookingId, LocalDate today) throws BookingException {
        Reservation reservation = findById(bookingId);
        if (reservation == null) {
            throw new BookingException("No booking found with ID " + bookingId + ".");
        }
        if (reservation.isCancelled()) {
            throw new BookingException("This booking is already cancelled.");
        }
        if (today.isAfter(reservation.getCheckIn())) {
            throw new BookingException("The stay has already started, so it can no longer be cancelled.");
        }
        double refund = getRefundAmount(reservation, today);
        reservation.cancel(LocalDateTime.now().withNano(0), refund);
        return refund;
    }

    // ---------- Finding reservations ----------

    public Reservation findById(String id) {
        if (id == null) {
            return null;
        }
        for (Reservation r : reservations) {
            if (r.getId().equalsIgnoreCase(id.trim())) {
                return r;
            }
        }
        return null;
    }

    /** Finds bookings by phone number (only the digits are compared). */
    public List<Reservation> findByPhone(String phone) {
        String wanted = Validator.digitsOnly(phone);
        List<Reservation> result = new ArrayList<>();
        if (wanted.length() < 10) {
            return result;
        }
        for (Reservation r : reservations) {
            String stored = Validator.digitsOnly(r.getGuest().getPhone());
            if (stored.endsWith(wanted) || wanted.endsWith(stored)) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------- Room status and statistics ----------

    /** The reservation that occupies this room on the given night, or null if it is free. */
    public Reservation getReservationOn(Room room, LocalDate night) {
        for (Reservation r : reservations) {
            if (r.getRoomNumber() == room.getNumber() && r.occupiesNight(night)) {
                return r;
            }
        }
        return null;
    }

    public int countOccupied(LocalDate night) {
        int count = 0;
        for (Room room : rooms) {
            if (getReservationOn(room, night) != null) {
                count++;
            }
        }
        return count;
    }

    /** Bookings that are confirmed and not finished yet. */
    public int countActiveBookings(LocalDate today) {
        int count = 0;
        for (Reservation r : reservations) {
            if (!r.isCancelled() && r.getCheckOut().isAfter(today)) {
                count++;
            }
        }
        return count;
    }

    /** Money received minus refunds. */
    public double getRevenue() {
        double total = 0;
        for (Reservation r : reservations) {
            total += r.getPayment().getNetPaid();
        }
        return Format.round2(total);
    }

    // ---------- Demo data ----------

    /** Adds a few example bookings around today so there is something to search, cancel and view. */
    public void seedSampleData(LocalDate today) {
        String[][] guests = {
                {"Aarav Mehta", "9000000001", "aarav@example.com"},
                {"Diya Shah", "9000000002", "diya@example.com"},
                {"Kabir Patel", "9000000003", "kabir@example.com"},
                {"Ananya Rao", "9000000004", "ananya@example.com"},
                {"Rohan Iyer", "9000000005", "rohan@example.com"},
                {"Meera Joshi", "9000000006", "meera@example.com"}
        };
        // room, start offset (days from today), nights, guests
        int[][] stays = {
                {101, 0, 2, 2}, {103, 1, 3, 2}, {202, 0, 4, 2}, {204, 2, 2, 3}, {301, 1, 3, 3}, {105, 3, 2, 1}
        };
        for (int i = 0; i < stays.length; i++) {
            Guest guest = new Guest(guests[i][0], guests[i][1], guests[i][2]);
            LocalDate in = today.plusDays(stays[i][1]);
            LocalDate out = in.plusDays(stays[i][2]);
            try {
                PaymentRequest payment = (i % 3 == 2)
                        ? PaymentRequest.payAtHotel()
                        : PaymentRequest.upi("guest" + (i + 1) + "@demo");
                book(guest, stays[i][0], in, out, stays[i][3], payment);
            } catch (BookingException e) {
                // a demo booking that does not fit is simply skipped
            }
        }
    }
}
