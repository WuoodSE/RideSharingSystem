package ridesharingsystem;

public class PrivateRide extends Ride implements IPrivateRide {
    private final IRider rider;

    

    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,IRider rider ,IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }

    public IRider getRider() {
        return rider;
    }

    
// Checks whether the specified rider is assigned to the ride.
   public boolean hasRider(int riderId)
    {
        if (rider != null && rider.getId() == riderId)
            return true;
        return false;
    }
   
// Returns the ride details and assigned rider.
    @Override
    public String toString() {
        return super.toString() + "PrivateRide [rider=" + rider + "]";
    }
}