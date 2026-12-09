package ridesharingsystem;

/*
    Driver: This class extends Person and represents a single driver in the Ride-Sharing
   System. In addition to the inherited Person fields, it should have fields for the driver’s
   vehicle plate and vehicle type. The driver ID is unique and must be provided when the
   driver is created via the constructor. It must not be modified after creation.
*/


public class Driver extends Person implements IDriver {
    
    private String vehiclePlate; 
    private VehicleType vehicleType;

    
    // Driver constractor
    public Driver(int ID, String name, String phoneNumber , String vehiclePlate, VehicleType vehicleType) {
        super(ID, name, phoneNumber);
        setVehiclePlate(vehiclePlate);
        setVehicleType(vehicleType);
    }
    
    /**
     * return the driver's vehicle plate number.
     */
    @Override
    public String getVehiclePlate()
    {
        return vehiclePlate;
    }

    /**
     * Sets the driver's vehicle plate number.
     * The plate must follow the format of exactly 3 uppercase letters
     * followed by 4 digits (e.g., "ABC1234"). Implementations must
     * validate the format and throw IllegalArgumentException if it does
     * not match. Vehicle plate numbers must be unique across all drivers
     * in the system; enforcing that uniqueness is the responsibility of
     * IDriverList/IRideSharingSystem when a driver is added.
     */
    private void setVehiclePlate(String vehiclePlate)
    {
        if (vehiclePlate == null || vehiclePlate.length() != 7)
            throw new IllegalArgumentException("plate must follow the format of exactly 3 uppercase letters\n" +
"     * followed by 4 digits (e.g., \"ABC1234\")");
        
        for ( int i = 0 ; i < 3 ; i++)
            if (! Character.isAlphabetic(vehiclePlate.charAt(i)) || !Character.isUpperCase(vehiclePlate.charAt(i))) 
                throw new IllegalArgumentException("plate must follow the format of exactly 3 uppercase letters\n" +
"     * followed by 4 digits (e.g., \"ABC1234\")");
        
        for ( int i = 3 ; i < vehiclePlate.length() ; i++)
            if (! Character.isDigit(vehiclePlate.charAt(i))) 
                throw new IllegalArgumentException("plate must follow the format of exactly 3 uppercase letters\n" +
"     * followed by 4 digits (e.g., \"ABC1234\")");
        
        this.vehiclePlate = vehiclePlate;
    }

    //return the driver's vehicle type.
    @Override
    public VehicleType getVehicleType()
    {
        return vehicleType;
    }

    //Sets the driver's vehicle type.
    private void setVehicleType(VehicleType vehicleType)
    {
        this.vehicleType = vehicleType;
    }

    /**
     * Compares this driver with another driver based on driver ID.
     * Returns a negative integer, zero, or a positive integer as this
     * driver's ID is less than, equal to, or greater than the other
     * driver's ID. This ordering must be consistent with equality by ID.
     */
    @Override
    public int compareTo(IDriver other)
    {
        return ( this.getId() - other.getId());
    }
    
    // Returns a formatted string describing this deriver.
    @Override
    public String toString() {
        return (this.getId() + "," + this.getName() + "," + this.getPhoneNumber()+ "," + this.getVehiclePlate()+ "," + this.getVehicleType());
    }
}