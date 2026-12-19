import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Saves and loads all bookings in a plain text file so nothing is lost when the program closes.
 * Rooms are fixed (they live in the Hotel class), so room availability is rebuilt from the bookings.
 *
 * Each line starts with a label:
 *   NEXT;1007
 *   RES;id;name;phone;email;room;category;checkIn;checkOut;rate;status;method;reference;detail;paid;refunded;bookedAt;cancelledAt
 *
 * Card numbers and CVVs are never saved - only a masked text like "Card ending 4242".
 */
public class HotelStorage {

    public static void save(String filePath, Hotel hotel) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.UTF_8)) {
            writer.write("NEXT;" + hotel.getNextBookingNumber());
            writer.newLine();

            for (Reservation r : hotel.getReservations()) {
                Guest g = r.getGuest();
                Payment p = r.getPayment();
                String line = String.join(";",
                        "RES", r.getId(), clean(g.getName()), clean(g.getPhone()), clean(g.getEmail()),
                        String.valueOf(r.getRoomNumber()), r.getCategory().name(),
                        r.getCheckIn().toString(), r.getCheckOut().toString(),
                        String.valueOf(r.getNightlyRate()), r.getStatus().name(),
                        p.getMethod().name(), p.getReference(), clean(p.getDetail()),
                        String.valueOf(p.getAmountPaid()), String.valueOf(p.getRefundedAmount()),
                        r.getBookedAt().toString(),
                        r.getCancelledAt() == null ? "" : r.getCancelledAt().toString());
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /** Loads saved bookings into the hotel. Returns false if there is no save file yet (first run). */
    public static boolean load(String filePath, Hotel hotel) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return false;
        }

        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] p = line.split(";", -1);   // -1 keeps empty fields at the end

            try {
                if (p[0].equals("NEXT")) {
                    hotel.setNextBookingNumber(Integer.parseInt(p[1]));
                } else if (p[0].equals("RES")) {
                    Guest guest = new Guest(p[2], p[3], p[4]);
                    Payment payment = new Payment(PaymentMethod.valueOf(p[11]), p[12], p[13],
                            Double.parseDouble(p[14]), Double.parseDouble(p[15]));
                    LocalDateTime cancelledAt = p[17].isEmpty() ? null : LocalDateTime.parse(p[17]);

                    hotel.addRestoredReservation(new Reservation(p[1], guest, Integer.parseInt(p[5]),
                            RoomCategory.valueOf(p[6]), LocalDate.parse(p[7]), LocalDate.parse(p[8]),
                            Double.parseDouble(p[9]), Reservation.Status.valueOf(p[10]), payment,
                            LocalDateTime.parse(p[16]), cancelledAt));
                }
            } catch (RuntimeException e) {
                // A damaged line is skipped instead of crashing the whole program
            }
        }
        return true;
    }

    /** The file uses ';' as a separator, so it must never appear inside a value. */
    private static String clean(String text) {
        return text == null ? "" : text.replace(";", " ").replace("\n", " ");
    }
}
