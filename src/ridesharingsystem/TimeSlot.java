package ridesharingsystem;

public class TimeSlot implements ITimeSlot {

    private final IDateTime start;
    private final IDateTime end;

// Creates a time slot and checks that the start time is before the end time.
    public TimeSlot(IDateTime start, IDateTime end) {

        if (start==null || end==null ||  start.compareTo(end) >= 0) {
            throw new IllegalArgumentException("Invalid time slot");
        }

        this.start = start;
        this.end = end;
    }

    // Returns the start date and time of the slot.
public IDateTime getStart() {
        return start;
    }

   // Returns the end date and time of the slot.
 public IDateTime getEnd() {
        return end;
    }
    
// Compares this time slot with another time slot to determine
// whether they overlap.
    public int compareTo(ITimeSlot other) {

        if (end.compareTo(other.getStart()) <= 0) {
            return -1;
        }

        if (start.compareTo(other.getEnd()) >= 0) {
            return 1;
        }

        return 0;
    }

}
