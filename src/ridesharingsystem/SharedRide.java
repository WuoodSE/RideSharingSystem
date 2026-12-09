package ridesharingsystem;

public class SharedRide extends Ride implements ISharedRide {

    private IBST<Integer, IRider> participants;

    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, IDriver driver) {

        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);

        participants = new BST<Integer, IRider>();
    }

    @Override
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

// Adds a rider if they are not already participating.
    public boolean addParticipant(IRider rider) {

        if (rider == null) {
            return false;
        }

        return participants.insert(rider.getId(), rider);
    }
// Removes a participant by rider ID.
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    public boolean isEmpty() {
        return participants.empty();
    }

// Checks whether a rider is participating in the ride.
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    public String toString() {

        String result = super.toString();
        result += ", Participants: ";

       LinkedList<IRider> list = getParticipants();

if (list.empty()) {
    result += "No participants";
} else {
    String separator = "";
    list.findFirst();
    while (true) {
        result += separator + list.retrieve().getName();
        separator = ", ";
        if (list.last())
            break;
        list.findNext();
    }
}

        return result;
    }
}