package ridesharingsystem;

public abstract class Ride implements IRide {

    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver) {
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }
// Getters 
    public int getRideId() {
        return rideId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public IDriver getDriver() {
        return driver;
    }

    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    // Checks whether a rider belongs to this ride.
    public abstract boolean hasRider(int riderId);

    // Compares rides by id.
    public int compareTo(IRide other) {
        return rideId - other.getRideId();
    }
    // Returns the ride details as a string.

    public String toString() {
        return "Ride [rideId=" + rideId + ", pickupLocation=" + pickupLocation + ", dropoffLocation=" + dropoffLocation
                + ", timeSlot=" + timeSlot + ", driver=" + driver + "]";
    }
}
