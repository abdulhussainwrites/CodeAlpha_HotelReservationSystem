/**
 * The three kinds of rooms. Each category has a price per night, a maximum
 * number of guests and a short list of features.
 */
public enum RoomCategory {

    STANDARD("Standard", 2500.00, 2, "Double bed, AC, TV, free Wi-Fi"),
    DELUXE("Deluxe", 4500.00, 3, "King bed, city view, mini-bar, work desk"),
    SUITE("Suite", 8500.00, 4, "Bedroom + living room, bathtub, lounge access");

    private final String label;
    private final double pricePerNight;
    private final int capacity;
    private final String features;

    RoomCategory(String label, double pricePerNight, int capacity, String features) {
        this.label = label;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.features = features;
    }

    public String getLabel() {
        return label;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getFeatures() {
        return features;
    }

    @Override
    public String toString() {
        return label;
    }
}
