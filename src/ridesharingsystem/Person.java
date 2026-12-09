package ridesharingsystem;

/**
    Person: Rider and Driver share a set of common fields and methods (name, phone number,
    ride history). These are factored out into a shared, abstract Person class that both Rider
    and Driver extend, so this common behavior only needs to be written once. Person is
    an abstract concept and must not be instantiated directly. * Common fields and behavior shared by every person in the ride-sharing
 
    * system (riders and drivers). IRider and IDriver both extend this interface.
 */



abstract class Person implements IPerson {

    private final int uniqueID; 
    private String name;
    private String phonenumber;
    private IBST<ITimeSlot, IRide> schedule = new BST<ITimeSlot, IRide>();
    
    Person (int ID, String name , String phoneNumber)
    {
         this.uniqueID = ID;
         this.name = name;
         setPhoneNumber(phoneNumber); 
    }

    //return the unique ID of this person.
    @Override
    public int getId()
    {
        return uniqueID;
    }

    //return the full name of this person.
    @Override
    public String getName()
    {
                return name;
    }

    //return the phone number of this person.
    @Override
    public String getPhoneNumber()
    {
        return phonenumber;
    }

    /**
     * Sets the phone number of this person.
     * The phone number must be exactly 10 digits (numeric characters only,
     * e.g., "0551234567"). Implementations must validate the format and
     * throw IllegalArgumentException if it does not match.
     */
    @Override
    public void setPhoneNumber(String phoneNumber)
    {
        if (phoneNumber == null || phoneNumber.length() != 10)
            throw new IllegalArgumentException("phone number must be exactly 10 digits");
        for ( int i = 0 ; i < phoneNumber.length() ; i++)
            if (! Character.isDigit(phoneNumber.charAt(i))) 
                throw new IllegalArgumentException("phone number must be exactly 10 digits");
        this.phonenumber = phoneNumber;
    }

    //return the list of rides associated with this person (as a rider, or as an assigned driver).
    @Override
    public IBST<ITimeSlot, IRide> getSchedule()
    {
        return schedule;
    }

    // Returns a formatted string describing this person.
    @Override
    public abstract String toString();
}