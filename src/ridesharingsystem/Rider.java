package ridesharingsystem;

/*
    Rider: This class extends Person and represents a single rider in the Ride-Sharing System.
    In addition to the inherited Person fields, it should have fields for the rider’s email address
    and home city. The rider ID is unique and must be provided when the rider is created
    via the constructor. It must not be modified after creation.
*/


public class Rider extends Person implements IRider {
    
    private String email;
    private String homeCity; 
    
    
    // Rider constractor
    public Rider( int ID, String name, String email, String phoneNumber , String homeCity) 
    {
        super(ID, name, phoneNumber);
        setEmail(email);
        setHomeCity(homeCity);
        
    }
    
    //return the rider's email address.
    @Override
    public String getEmail()
    {
        return email;
    }

    //Sets the rider's email address.
    private void setEmail(String email)
    {
        this.email = email;
    }

    //return the rider's home city.
    @Override
    public String getHomeCity()
    {
        return homeCity;
    }

    //Sets the rider's home city.
    private void setHomeCity(String homeCity)
    {
        this.homeCity = homeCity;
    }

    /**
     * Compares this rider with another rider based on rider ID.
     * Returns a negative integer, zero, or a positive integer as this
     * rider's ID is less than, equal to, or greater than the other
     * rider's ID. This ordering must be consistent with equality by ID.
     */
    @Override
    public int compareTo(IRider other)
    {
        return (this.getId() - other.getId());
    }

    // Returns a formatted string describing this rider.
    @Override
    public String toString() {
        return (this.getId() + "," + this.getName() + "," + this.getEmail() + "," + this.getPhoneNumber() + "," + this.getHomeCity());
    }
} 