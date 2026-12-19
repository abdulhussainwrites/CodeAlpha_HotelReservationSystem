import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Hotel Reservation System (Console version) - CodeAlpha Java Internship, Task 4
 *
 * Search rooms, book them, pay (simulated), view booking details, cancel with a refund,
 * and keep everything saved in hotel_data.txt.
 * Run the GUI version with: java HotelGUI
 */
public class HotelReservationSystem {

    private static final String DATA_FILE = "hotel_data.txt";

    private static final Hotel hotel = new Hotel();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("   " + Hotel.NAME.toUpperCase() + " - RESERVATION SYSTEM");
        System.out.println("===========================================");

        boolean loaded = loadData();
        if (loaded) {
            System.out.println("Loaded " + hotel.getReservations().size() + " booking(s) from " + DATA_FILE);
        } else if (readYesNo("First run! Load a few demo bookings so you can try everything? (y/n): ")) {
            hotel.seedSampleData(LocalDate.now());
            autoSave();
            System.out.println("Demo bookings added.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    searchRooms(true);
                    break;
                case 2:
                    bookRoom();
                    break;
                case 3:
                    viewBookingDetails();
                    break;
                case 4:
                    cancelBooking();
                    break;
                case 5:
                    showMyBookings();
                    break;
                case 6:
                    showAllBookings();
                    break;
                case 7:
                    showRoomStatus();
                    break;
                case 8:
                    autoSave();
                    running = false;
                    System.out.println("Data saved. Thank you for choosing " + Hotel.NAME + "!");
                    break;
                default:
                    System.out.println("Invalid choice. Please pick 1-8.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Search available rooms");
        System.out.println("2. Book a room");
        System.out.println("3. View booking details");
        System.out.println("4. Cancel a booking");
        System.out.println("5. My bookings (search by phone number)");
        System.out.println("6. All bookings (admin)");
        System.out.println("7. Room status on a date");
        System.out.println("8. Save & Exit");
        System.out.println("----------------------------------------");
    }

    // ---------- Search and booking ----------

    /** What the guest is looking for. */
    private static class SearchRequest {
        LocalDate checkIn;
        LocalDate checkOut;
        int guests;
        List<Room> rooms;
    }

    /** Asks for dates, guests and category, then lists the free rooms. Returns null if nothing to show. */
    private static SearchRequest searchRooms(boolean offerBooking) {
        LocalDate today = LocalDate.now();
        System.out.println("\nDates can be typed as dd-MM-yyyy, or 'today', 'tomorrow', '+3' (3 days from now).");

        LocalDate checkIn = readDate("Check-in date : ", today);
        LocalDate checkOut = readDate("Check-out date: ", today);
        try {
            hotel.validateStay(checkIn, checkOut, today);
        } catch (BookingException e) {
            System.out.println("Problem: " + e.getMessage());
            return null;
        }

        int guests = readIntInRange("Number of guests (1-4): ", 1, 4);
        RoomCategory category = readCategory();

        List<Room> rooms = hotel.findAvailableRooms(checkIn, checkOut, guests, category);
        if (rooms.isEmpty()) {
            System.out.println("Sorry, no rooms are available for those dates. Try other dates or another category.");
            return null;
        }

        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        System.out.println("\nAvailable rooms: " + Format.date(checkIn) + " to " + Format.date(checkOut)
                + " (" + nights + " night(s), " + guests + " guest(s))");
        System.out.println(String.format("%-6s %-9s %-7s %14s %16s   %s",
                "Room", "Category", "Sleeps", "Price/night", "Total (+tax)", "Features"));
        System.out.println("---------------------------------------------------------------------------------------");
        for (Room room : rooms) {
            double subtotal = room.getPricePerNight() * nights;
            double total = Format.round2(subtotal + Format.round2(subtotal * Reservation.TAX_RATE));
            System.out.println(String.format("%-6d %-9s %-7d %14s %16s   %s",
                    room.getNumber(), room.getCategory().getLabel(), room.getCapacity(),
                    Format.money(room.getPricePerNight()), Format.money(total), room.getCategory().getFeatures()));
        }

        SearchRequest request = new SearchRequest();
        request.checkIn = checkIn;
        request.checkOut = checkOut;
        request.guests = guests;
        request.rooms = rooms;

        if (offerBooking) {
            if (readYesNo("\nWould you like to book one of these rooms? (y/n): ")) {
                completeBooking(request);
            }
            return null;
        }
        return request;
    }

    private static void bookRoom() {
        SearchRequest request = searchRooms(false);
        if (request != null) {
            completeBooking(request);
        }
    }

    /** Asks which room, the guest's details and the payment, then books. */
    private static void completeBooking(SearchRequest request) {
        int roomNumber = readInt("\nEnter the room number to book (0 to cancel): ");
        if (roomNumber == 0) {
            System.out.println("Booking cancelled.");
            return;
        }
        Room room = null;
        for (Room candidate : request.rooms) {
            if (candidate.getNumber() == roomNumber) {
                room = candidate;
            }
        }
        if (room == null) {
            System.out.println("Room " + roomNumber + " is not in the list above.");
            return;
        }

        // Guest details
        System.out.println("\n--- Guest details ---");
        String name = readValidated("Full name : ", "Please use letters only (2-50 characters).", Validator::isValidName);
        String phone = readValidated("Phone     : ", "Enter a valid phone number (10-13 digits).", Validator::isValidPhone);
        String email = readValidated("Email     : ", "Enter a valid email like name@example.com.", Validator::isValidEmail);
        Guest guest = new Guest(name.trim(), phone.trim(), email.trim());

        // Price summary
        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(request.checkIn, request.checkOut);
        double subtotal = Format.round2(room.getPricePerNight() * nights);
        double tax = Format.round2(subtotal * Reservation.TAX_RATE);
        System.out.println("\n--- Price summary ---");
        System.out.println(String.format("Room %d (%s) x %d night(s) = %s", room.getNumber(),
                room.getCategory().getLabel(), nights, Format.money(subtotal)));
        System.out.println("Tax (" + Math.round(Reservation.TAX_RATE * 100) + "%)                    = " + Format.money(tax));
        System.out.println("TOTAL                         = " + Format.money(subtotal + tax));

        PaymentRequest payment = askPayment();
        if (payment == null) {
            System.out.println("Booking cancelled.");
            return;
        }

        try {
            Reservation reservation = hotel.book(guest, roomNumber, request.checkIn, request.checkOut,
                    request.guests, payment);
            autoSave();
            System.out.println("\nPayment successful! Your booking is confirmed.\n");
            System.out.println(reservation.getDetailsText(LocalDate.now()));
        } catch (BookingException e) {
            System.out.println("\nBooking failed: " + e.getMessage());
        }
    }

    /** Asks how the guest wants to pay and collects the details. Returns null if the guest backs out. */
    private static PaymentRequest askPayment() {
        System.out.println("\n--- Payment (simulation, no real money is used) ---");
        System.out.println("1. Credit / Debit card");
        System.out.println("2. UPI");
        System.out.println("3. Pay at hotel");
        System.out.println("0. Cancel");
        int choice = readIntInRange("Choose a payment method: ", 0, 3);

        switch (choice) {
            case 1:
                System.out.println("(Demo card: 4242 4242 4242 4242, any future expiry, any 3-digit CVV)");
                String number = readLine("Card number    : ");
                String expiry = readLine("Expiry (MM/YY) : ");
                String cvv = readLine("CVV            : ");
                return PaymentRequest.card(number, expiry, cvv);
            case 2:
                return PaymentRequest.upi(readLine("UPI id (name@bank): "));
            case 3:
                return PaymentRequest.payAtHotel();
            default:
                return null;
        }
    }

    // ---------- Viewing and cancelling ----------

    private static void viewBookingDetails() {
        Reservation reservation = askForReservation();
        if (reservation != null) {
            System.out.println("\n" + reservation.getDetailsText(LocalDate.now()));
        }
    }

    private static void cancelBooking() {
        Reservation reservation = askForReservation();
        if (reservation == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        System.out.println("\n" + reservation.getDetailsText(today));

        if (reservation.isCancelled()) {
            System.out.println("This booking is already cancelled.");
            return;
        }
        if (today.isAfter(reservation.getCheckIn())) {
            System.out.println("The stay has already started, so it can no longer be cancelled.");
            return;
        }

        int percent = hotel.getRefundPercent(reservation, today);
        double refund = hotel.getRefundAmount(reservation, today);
        System.out.println("\nCancellation policy: 100% refund up to 2 days before check-in, 50% one day before, none on the day.");
        System.out.println("If you cancel now you get " + percent + "% back: " + Format.money(refund));

        if (!readYesNo("Cancel this booking? (y/n): ")) {
            System.out.println("Booking kept.");
            return;
        }
        try {
            double refunded = hotel.cancel(reservation.getId(), today);
            autoSave();
            System.out.println("Booking " + reservation.getId() + " cancelled. Refund: " + Format.money(refunded));
        } catch (BookingException e) {
            System.out.println("Could not cancel: " + e.getMessage());
        }
    }

    private static void showMyBookings() {
        String phone = readLine("Enter the phone number used for booking: ");
        List<Reservation> list = hotel.findByPhone(phone);
        if (list.isEmpty()) {
            System.out.println("No bookings found for that phone number.");
            return;
        }
        printReservationTable(list);
    }

    private static void showAllBookings() {
        if (hotel.getReservations().isEmpty()) {
            System.out.println("There are no bookings yet.");
            return;
        }
        printReservationTable(hotel.getReservations());
        System.out.println("\nActive bookings: " + hotel.countActiveBookings(LocalDate.now())
                + "   |   Revenue (after refunds): " + Format.money(hotel.getRevenue()));
    }

    private static void printReservationTable(List<Reservation> list) {
        LocalDate today = LocalDate.now();
        System.out.println(String.format("\n%-8s %-18s %-5s %-11s %-11s %-6s %14s  %-10s",
                "ID", "Guest", "Room", "Check-in", "Check-out", "Nights", "Total", "Status"));
        System.out.println("---------------------------------------------------------------------------------------");
        for (Reservation r : list) {
            System.out.println(String.format("%-8s %-18s %-5d %-11s %-11s %-6d %14s  %-10s",
                    r.getId(), r.getGuest().getName(), r.getRoomNumber(), Format.date(r.getCheckIn()),
                    Format.date(r.getCheckOut()), r.getNights(), Format.money(r.getTotal()),
                    r.getDisplayStatus(today)));
        }
    }

    private static void showRoomStatus() {
        LocalDate today = LocalDate.now();
        LocalDate date = readDate("Date to check (dd-MM-yyyy, 'today', '+2'...): ", today);

        System.out.println("\nROOM STATUS for the night of " + Format.date(date));
        System.out.println(String.format("%-6s %-9s %s", "Room", "Category", "Status"));
        System.out.println("-----------------------------------------------");
        for (Room room : hotel.getRooms()) {
            Reservation r = hotel.getReservationOn(room, date);
            String status = r == null ? "Available" : "Booked - " + r.getId() + " (" + r.getGuest().getName() + ")";
            System.out.println(String.format("%-6d %-9s %s", room.getNumber(), room.getCategory().getLabel(), status));
        }
        int occupied = hotel.countOccupied(date);
        System.out.println("-----------------------------------------------");
        System.out.println(String.format("Occupied: %d of %d rooms (%.0f%%)", occupied, hotel.getRooms().size(),
                occupied * 100.0 / hotel.getRooms().size()));
    }

    // ---------- Helper methods ----------

    private static Reservation askForReservation() {
        String id = readLine("Enter the booking ID (e.g. BK1001): ");
        Reservation reservation = hotel.findById(id);
        if (reservation == null) {
            System.out.println("No booking found with ID " + id.trim().toUpperCase() + ".");
        }
        return reservation;
    }

    private static boolean loadData() {
        try {
            return HotelStorage.load(DATA_FILE, hotel);
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            return false;
        }
    }

    private static void autoSave() {
        try {
            HotelStorage.save(DATA_FILE, hotel);
        } catch (IOException e) {
            System.out.println("Warning: could not save data - " + e.getMessage());
        }
    }

    private static LocalDate readDate(String prompt, LocalDate today) {
        while (true) {
            System.out.print(prompt);
            LocalDate date = Validator.parseDate(scanner.nextLine(), today);
            if (date != null) {
                return date;
            }
            System.out.println("Please type a real date like 25-12-2026, or 'today', 'tomorrow', '+3'.");
        }
    }

    /** Asks for a room category; returns null for "any". */
    private static RoomCategory readCategory() {
        System.out.println("Room type:  0 = Any   1 = Standard   2 = Deluxe   3 = Suite");
        int choice = readIntInRange("Choose: ", 0, 3);
        return choice == 0 ? null : RoomCategory.values()[choice - 1];
    }

    private static String readValidated(String prompt, String error, java.util.function.Predicate<String> check) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (check.test(input)) {
                return input;
            }
            System.out.println(error);
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) return true;
            if (input.equals("n") || input.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
