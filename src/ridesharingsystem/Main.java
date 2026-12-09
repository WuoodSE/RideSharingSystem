package ridesharingsystem;

import java.util.Scanner;

public class Main {
   
    public static Scanner input = new Scanner (System.in);
    public static IRideSharingSystem rideSharingSystem = new RideSharingSystem();
    
    public static void main(String[] args) {
        // TODO code application logic here
    
        int count = rideSharingSystem.loadRidersFromCSV("riders_100.csv");
        System.out.println("Reading Riders file Successfully, number of riders is " + count);
        
        count = rideSharingSystem.loadDriversFromCSV("drivers_30.csv");
        System.out.println("Reading Drivers file Successfully, number of drivers is " + count);
        
        count = rideSharingSystem.loadRidesFromCSV("rides_40.csv");
        System.out.println("Reading Rides file Successfully, number of rides is " + count);
       
       int choice;
        System.out.println("Welcome to the Ride Sharing System!");
        
        do {
            
            System.out.println("\n\nPlease choose an option:");
            System.out.println("    1. List all riders.");
            System.out.println("    2. Search for a rider by ID, and show the number of key comparisons the search made.");
            System.out.println("    3. Search for riders by home city.");
            System.out.println("    4. List all rides alphabetically by pickup location.");
            System.out.println("    5. Show the schedule of a rider or a driver (ask which, then the ID), in time order. Print the rides of the person’s schedule BST, obtained with getSchedule().");
            System.out.println("    6. Show the size, the height, and the smallest possible height log2(n + 1) of each of the nine indexes.");
            System.out.println("    7. Add a rider.");
            System.out.println("    8. List the rides whose pickup time falls in a given range.");
            System.out.println("    9. Find the available drivers of a given vehicle type for a given time slot.");
            System.out.println("    10. Add a ride (ask whether it is private or shared, then prompt accordingly).");
            System.out.println("    11. Cancel a ride (ask for the ride ID).");
            System.out.println("    12. Remove a rider (and cascade to their rides).");
            System.out.println("    0. Exit the program.");
            
            System.out.println("\nEnter your choice:"); 
            choice = input.nextInt();
            input.nextLine();
            
            switch (choice)
            {
                case 1: //List all riders
                {
                    if (rideSharingSystem.getAllRiders() != null 
                            && rideSharingSystem.getAllRiders().getSize() != 0 )
                        rideSharingSystem.getAllRiders().printList();
                    else
                        System.out.println("no results");
                }
                break;
                case 2: //Search for a rider by ID, and show the number of key comparisons the search made.
                {
                    System.out.println("enter rider id");
                    int uniqueID = input.nextInt();

                    IRider rider = rideSharingSystem.searchRiderById(uniqueID);
                    if (rider == null)
                        System.out.println("Rider not found ");
                    else
                    {
                        System.out.println(rider);
                    }
                    int comp = rideSharingSystem.nbKeyCompRiderById(uniqueID);
                    System.out.println("Number of key comparisons the search made for (" + uniqueID + ") is " + comp);
                       
                }
                break;
                
                case 3: //Search for riders by home city
                {
                    System.out.println("Enter home city ");
                    
                    String homeCity = input.nextLine();
                    
                    if (rideSharingSystem.searchRidersByHomeCity(homeCity) != null 
                            && rideSharingSystem.searchRidersByHomeCity(homeCity).getSize() != 0)
                        rideSharingSystem.searchRidersByHomeCity(homeCity).printList();
                    else
                        System.out.println("no results");
                }
                break;
             
                case 4: //List all rides alphabetically by pickup location.
                {
                    if (rideSharingSystem.getAllRidesAlphabetically() != null &&
                            rideSharingSystem.getAllRidesAlphabetically().getSize() != 0)
                        rideSharingSystem.getAllRidesAlphabetically().printList();
                    else
                        System.out.println("no results");
                }
                break;
                
                case 5: // Show the schedule of a rider or a driver (ask which, then the ID), in time order. Print
                            //the rides of the person’s schedule BST, obtained with getSchedule().
                {
                    System.out.println("Show the schedule for (d) driver or (r) rider ");
                    char ch;
                    ch = input.next().charAt(0);
                    
                    System.out.println("enter id");
                    int uniqueID = input.nextInt();

                    if ( ch == 'd' || ch == 'D')
                        if ( rideSharingSystem.searchDriverById(uniqueID) != null )
                            rideSharingSystem.searchDriverById(uniqueID).getSchedule().inOrder().printList();
                        else
                            System.out.println("No such driver");
                    else
                        if ( rideSharingSystem.searchRiderById(uniqueID) != null )
                            rideSharingSystem.searchRiderById(uniqueID).getSchedule().inOrder().printList();
                        else
                            System.out.println("No such rider");
                }
                break;    
                
                case 6: // Show the size, the height, and the smallest possible height ⌈log2(n + 1)⌉ of each of the
                            // nine indexes
                {

                    for (IndexName myVar : IndexName.values())
                    {
                        System.out.println(myVar.name() + " size is " + rideSharingSystem.indexSize(myVar));
                        System.out.println(myVar.name() + " height is " + rideSharingSystem.indexHeight(myVar));
                    
                        // smallest possible hright = ceil (log2 (n+1))
                        int smallest = 0;
                        int capicity = 0;
                        while ( capicity < rideSharingSystem.indexSize(myVar))
                        {
                            smallest ++;
                            capicity = capicity * 2 + 1;
                        }
                        System.out.println("smallest possible height is " + smallest);
                    }
                }
                break;
                
                case 7: // add rider
                {
                    System.out.println("enter rider id");
                    int uniqueID = input.nextInt();
                    input.nextLine();
                    
                    System.out.println("enter rider name");
                    String name = input.nextLine();
                   // name = input.nextLine();

                    System.out.println("enter rider phone number");
                    String phonenumber = input.nextLine();
                    //phonenumber = input.nextLine();

                    System.out.println("enter rider email");
                    String email = input.nextLine();
                     //email = input.nextLine();
                     
                    System.out.println("enter rider home city");
                    String homecity = input.nextLine();
                    //homecity = input.nextLine();

                    if (( rideSharingSystem.searchRiderById(uniqueID) != null) )
                        System.out.println("rider added before " + uniqueID );
                    else
                    {
                    
                        try{
                            IRider rider = new Rider( uniqueID, name, email, phonenumber , homecity); 

                            if (rideSharingSystem.addRider(rider) == false)
                                System.out.println("rider could not be added" );
                            else
                                System.out.println("rider added successfully");
                        }
                        catch( IllegalArgumentException e)
                        {
                            System.out.println(e.getMessage());
                        }
                    }
                }
                break;
                
                case 8: //List the rides whose pickup time falls in a given range
                {
                    System.out.println("enter range ");
                    System.out.println("enter from Time (MM/DD/YYYY HH:MM) ");
                    String d = input.nextLine();
                    IDateTime pickupDateTime = new DateTime (d.trim());
                    input.nextLine();
                    System.out.println("enter to Time (MM/DD/YYYY HH:MM:) ");
                    d = input.nextLine();
                    IDateTime dropOffDateTime = new DateTime (d.trim());
                    
                    LinkedList <IRide> ridesInRange = rideSharingSystem.searchRidesByPickupTimeRange(pickupDateTime, dropOffDateTime);
                    if ( ridesInRange != null && ridesInRange.getSize() != 0)
                        ridesInRange.printList();
                    else
                        System.out.println("no results");
                }
                break;
                
                case 9: // Find the available drivers of a given vehicle type for a given time slot.
                {
                    System.out.println("enter driver vehicle typetype (SEDAN, LUXURY_SEDAN, SUV, VAN )");
                    String value = input.nextLine();
                     //value = input.nextLine();
                    VehicleType vehicleType = VehicleType.valueOf(value);
                    
                     System.out.println("enter pickup Date Time (MM/DD/YYYY HH:MM) ");
                    IDateTime pickupDateTime = new DateTime (  input.nextLine());
                    //pickupDateTime = new DateTime (  input.nextLine());
                    input.nextLine();
                    System.out.println("enter dropoff Date Time (MM/DD/YYYY HH:MM:) ");
                    IDateTime dropOffDateTime = new DateTime (  input.nextLine());
                    //dropOffDateTime = new DateTime (  input.nextLine());

                    ITimeSlot timeslot = new TimeSlot (pickupDateTime, dropOffDateTime);

                    LinkedList <IDriver> driversAvailable = rideSharingSystem.findAvailableDrivers(timeslot, vehicleType);
                    if ( driversAvailable != null && driversAvailable.getSize() != 0)
                        driversAvailable.printList();
                    else
                        System.out.println("no results");
                }
                break;

                case 10: //Add a ride (ask the user whether it is private or shared, then prompt accordingly).
                {
                    System.out.println("Enter (S)Shared Ride or (P)Private Ride  ");
                    char ch = input.next().charAt(0);
                    input.nextLine();
                    
                    System.out.println("enter pickup Date Time (MM/DD/YYYY HH:MM) ");
                    IDateTime pickupDateTime = new DateTime (  input.nextLine());
                    input.nextLine();
                    
                    System.out.println("enter pickup Location");
                    String pickupLocation = input.nextLine();
                    input.nextLine();

                    System.out.println("enter dropoff Date Time (MM/DD/YYYY HH:MM:) ");
                    IDateTime dropOffDateTime = new DateTime (  input.nextLine());
                    input.nextLine();
                    
                    System.out.println("enter drop Off Location");
                    String dropOffLocation = input.nextLine();
                    input.nextLine();
                    
                    try {
                    
                        ITimeSlot timeSlot = new TimeSlot (pickupDateTime, dropOffDateTime);

                        System.out.println("enter driver id");
                        int driverId = input.nextInt();
                        input.nextLine();

                        if ( ch == 'S' || ch =='s')
                        {
                            System.out.println("enter list of rider ids separate by ;");
                            String ids =  input.nextLine();
                            input.nextLine();

                            String [] riderIDs_s =  ids.trim().split(";");
                            int [] riderIDs = new int[riderIDs_s.length];
                            for ( int i = 0 ; i < riderIDs_s.length ; i++ )
                            {
                                riderIDs [ i ]  = Integer.parseInt( riderIDs_s[i]);
                            }
                            int rideID = rideSharingSystem.scheduleSharedRide(pickupLocation, dropOffLocation, timeSlot, riderIDs, driverId);
                            if ( rideID == -1)
                                System.out.println("could not add Shared ride");
                            else
                                System.out.println("Shared ride ID (" + rideID + ") added successfully");
                        }
                        else
                        { // private ride

                            System.out.println("enter rider id ;");
                            int riderId =  input.nextInt();

                            int rideID = rideSharingSystem.schedulePrivateRide(pickupLocation, dropOffLocation, timeSlot, riderId, driverId);
                            if ( rideID == -1)
                                System.out.println("could not add private ride");
                            else
                                System.out.println("Private ride ID (" + rideID + ") added successfully");
                        }
                    }
                    catch( IllegalArgumentException e)
                    {
                        System.out.println(e.getMessage());
                    }
                }
                break;
                
                case 11: // Cancel a ride (ask for the ride ID)
                {
                    System.out.println("enter ride id");
                    int uniqueID = input.nextInt();
                    
                    if (rideSharingSystem.cancelRide(uniqueID))
                        System.out.println("Ride has been cancelled succefully");
                    else
                        System.out.println("could not be cancelled");
                }
                break;

                case 12:// Remove a rider (and cascade to their rides)
                {
                    System.out.println("enter rider id");
                    int uniqueID = input.nextInt();
                    
                    if (rideSharingSystem.removeRider(uniqueID))
                        System.out.println("Rider had been deleted succefully");
                    else
                        System.out.println("could not be deleted");
                }
                break;
                
                case 0:
                    System.out.println("Goodbye!");    
                    break;

                default:
                    System.out.println("Bad choice! Try again `");
            }
        }while ( choice != 0);
        
    }
    
}