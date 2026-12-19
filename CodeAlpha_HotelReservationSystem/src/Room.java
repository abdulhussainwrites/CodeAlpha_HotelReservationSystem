/**
 * One physical room in the hotel, e.g. room 204 (Deluxe).
 */
public class Room {

    private final int number;
    private final RoomCategory category;

    public Room(int number, RoomCategory category) {
        this.number = number;
        this.category = category;
    }

    public int getNumber() {
        return number;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return category.getPricePerNight();
    }

    public int getCapacity() {
        return category.getCapacity();
    }
}
