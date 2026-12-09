package ridesharingsystem;

import java.io.File;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {
    
    
         int RideCounter = 1;   
    
         IBST<Integer, IRider> riders  = new  BST<Integer, IRider>();
         IBST<String, IBST<Integer, IRider>> riders_byname = new BST<String, IBST<Integer, IRider>>();
         IBST<String, IBST<Integer, IRider>> riders_byhomecity = new BST<String, IBST<Integer, IRider>>();

         IBST<Integer, IDriver> drivers  = new  BST<Integer, IDriver>();
         IBST<String, IDriver> drivers_byplatenumber  = new  BST<String, IDriver>();
         IBST<VehicleType, IBST<Integer, IDriver>> drivers_byvehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

         IBST<Integer, IRide> rides  = new  BST<Integer, IRide>();
         IBST<String, IBST<Integer, IRide>> rides_bypickuplocation  = new  BST<String, IBST<Integer, IRide>>();
         IBST <IDateTime, IBST<Integer, IRide>> rides_bypickuptime  = new  BST<IDateTime, IBST<Integer, IRide>>();

        
        // Loads the riders so that the rider-ID index is balanced (bonus).
        // The valid lines are first collected in a temporary BST (it rejects duplicate IDs and
        // returns the riders sorted by ID); they are then added median first (see addRidersBalanced).
        @Override
        public int loadRidersFromCSV(String ridersFilePath)
        {
            IBST<Integer, IRider> temp = new BST<Integer, IRider>();   // temporary, used only here
            try{
                    File docsfile = new File(ridersFilePath);
                    Scanner reader = new Scanner (docsfile);
                    String line;

                    while (reader.hasNext())
                    {
                        try{
                            line = reader.nextLine();
                            String [] data = line.split(",");

                            Integer uniqueID = Integer.parseInt(data[0].trim());
                            String name = data[1].trim();
                            String email = data[2].trim();
                            String phonenumber = data[3].trim();
                            String homeCity = data[4].trim();

                            // the first line with an ID wins, later duplicates are skipped
                            if ( ! riders.findKey(uniqueID) && ! temp.findKey(uniqueID) )
                                temp.insert(uniqueID, new Rider(uniqueID, name, email , phonenumber , homeCity));
                        }
                        catch (Exception ex)
                        {
                            // line skipped
                        }
                    }
                    reader.close();
            }
            catch (Exception ex)
            {
                return -1;
            }

            if (temp.empty())
                return 0;

            // copy the riders (already sorted by ID) from the list to an array
            IRider [] sorted = new IRider [temp.size()];
            LinkedList<IRider> list = temp.inOrder();
            list.findFirst();
            for (int i = 0; i < sorted.length; i++)
            {
                sorted[i] = list.retrieve();
                list.findNext();
            }
            return addRidersBalanced(sorted, 0, sorted.length - 1);
        }

        // Adds sorted[low..high] (sorted by ID) median first, then the left half, then the right half,
        // so the rider-ID BST gets the smallest possible height. Returns the number of riders added.
        private int addRidersBalanced(IRider [] sorted, int low, int high)
        {
            if (low > high)
                return 0;
            int mid = (low + high) / 2;
            int added = addRider(sorted[mid]) ? 1 : 0;       // updates all three rider indexes
            added += addRidersBalanced(sorted, low, mid - 1);
            added += addRidersBalanced(sorted, mid + 1, high);
            return added;
        }

        // Loads the drivers so that the driver-ID index is balanced (bonus); same method as the riders.
        @Override
        public int loadDriversFromCSV(String driversFilePath)
        {
            IBST<Integer, IDriver> tempIds = new BST<Integer, IDriver>();      // temporary, used only here
            IBST<String, IDriver> tempPlates = new BST<String, IDriver>();     // temporary, used only here
            try{
                File docsfile = new File(driversFilePath);
                Scanner reader = new Scanner (docsfile);
                String line;

                while (reader.hasNext())
                {
                    try{
                        line = reader.nextLine();
                        String [] data = line.split(",");

                        int uniqueID = Integer.parseInt(data[0].trim());
                        String name = data[1].trim();
                        String phonenumber = data[2].trim();
                        String vehiclePlate  = data[3].trim();
                        VehicleType vehicleType  = VehicleType.valueOf(data[4].trim());

                        // the first line with an ID or a plate wins, later duplicates are skipped
                        if ( ! drivers.findKey(uniqueID) && ! drivers_byplatenumber.findKey(vehiclePlate)
                             && ! tempIds.findKey(uniqueID) && ! tempPlates.findKey(vehiclePlate) )
                        {
                            IDriver driver = new Driver (uniqueID, name, phonenumber , vehiclePlate, vehicleType);
                            tempIds.insert(uniqueID, driver);
                            tempPlates.insert(vehiclePlate, driver);
                        }
                    }
                    catch (Exception ex)
                    {
                        // line skipped
                    }
                }
                reader.close();
            }
            catch (Exception ex)
            {
                return -1;
            }

            if (tempIds.empty())
                return 0;

            IDriver [] sorted = new IDriver [tempIds.size()];
            LinkedList<IDriver> list = tempIds.inOrder();
            list.findFirst();
            for (int i = 0; i < sorted.length; i++)
            {
                sorted[i] = list.retrieve();
                list.findNext();
            }
            return addDriversBalanced(sorted, 0, sorted.length - 1);
        }

        // Adds sorted[low..high] (sorted by ID) median first, so the driver-ID BST is balanced.
        // Returns the number of drivers added.
        private int addDriversBalanced(IDriver [] sorted, int low, int high)
        {
            if (low > high)
                return 0;
            int mid = (low + high) / 2;
            int added = addDriver(sorted[mid]) ? 1 : 0;      // updates all three driver indexes
            added += addDriversBalanced(sorted, low, mid - 1);
            added += addDriversBalanced(sorted, mid + 1, high);
            return added;
        }

        
        // Schedules each line with schedulePrivateRide/scheduleSharedRide, in file order.
        @Override
        public int loadRidesFromCSV(String ridesFilePath)
        {
            int rides_added = 0 ;
            try{
                File docsfile = new File(ridesFilePath);
                Scanner reader = new Scanner (docsfile);
                String line;

                 while (reader.hasNext())   
                {
                    try{
                            line = reader.nextLine();
                            String [] data = line.split(",");
                            
                            String rideType = data[0].trim();
                            String pickupLocation  = data[1].trim();

                            IDateTime pickupDateTime = new DateTime (  data[2].trim());
                            IDateTime dropOffDateTime = new DateTime (  data[3].trim());
                            ITimeSlot timeslot = new TimeSlot (pickupDateTime, dropOffDateTime );

                            String dropOffLocation  = data[4].trim();

                            int driverId = Integer.parseInt( data[5].trim());

                             if (rideType.compareToIgnoreCase("SHARED") == 0) // shared ride
                            {
                                String [] riderIDs_s =  data[6].trim().split(";");
                                int [] riderIDs = new int[riderIDs_s.length];
                                for ( int i = 0 ; i < riderIDs_s.length ; i++ )
                                {
                                    riderIDs [ i ]  = Integer.parseInt( riderIDs_s[i]);
                                }

                                if ( scheduleSharedRide(pickupLocation, dropOffLocation, timeslot, riderIDs, driverId) != -1)
                                    rides_added ++;
                            }
                            else
                            { // private ride

                                int riderId =  Integer.parseInt( data[6].trim());
                                if (schedulePrivateRide(pickupLocation, dropOffLocation, timeslot, riderId, driverId) != -1 )
                                    rides_added ++;
                            }
                        }
                        catch (Exception ex) 
                        {
                            // error
                        }
                    }
                    reader.close();
                }
                catch (Exception ex) 
                {
                    // error
                    return -1;
                }
                return rides_added;
        }

        // Returns false if a rider with the same ID already exists.
        @Override
        public boolean addRider(IRider rider)
        {
            boolean added = riders.insert(rider.getId(), rider);
            if ( added )
            {
                    if (riders_byname.findKey(rider.getName()))
                        riders_byname.retrieve().insert(rider.getId(), rider);
                    else
                    {
                        IBST<Integer, IRider> mini_riders = new BST<Integer, IRider>();
                        mini_riders.insert(rider.getId(), rider);
                        riders_byname.insert(rider.getName(), mini_riders);
                    }

                    if (riders_byhomecity.findKey(rider.getHomeCity()))
                        riders_byhomecity.retrieve().insert(rider.getId(), rider);
                    else
                    {
                        IBST<Integer, IRider> mini_riders = new BST<Integer, IRider>();
                        mini_riders.insert(rider.getId(), rider);
                        riders_byhomecity.insert(rider.getHomeCity(), mini_riders);
                    }
            }
            return added;
        }

        // Returns null if not found.
        @Override
        public IRider searchRiderById(int riderId)
        {
            if ( riders.findKey(riderId))
                return riders.retrieve();
            
            return null;
        }

        // Riders whose full name exactly matches, sorted by ID.
        @Override
        public LinkedList<IRider> searchRidersByName(String fullName)
        {
            LinkedList<IRider> result = new LinkedList<IRider>();
            if (riders_byname.findKey(fullName))
                result =  riders_byname.retrieve().inOrder();
            
            return result;
        }

        // Riders from the home city, sorted by ID.
        @Override
        public LinkedList<IRider> searchRidersByHomeCity(String homeCity)
        {
            LinkedList<IRider> result = new LinkedList<IRider>();
     
            if (riders_byhomecity.findKey(homeCity))
                result =  riders_byhomecity.retrieve().inOrder();
            
            return result;
        }

        // All riders, sorted by ID.
        @Override
        public LinkedList<IRider> getAllRiders()
        {
                return riders.inOrder();
        }

        // Removes the rider: their private rides are deleted, they are removed from
        // their shared rides, and shared rides left with no riders are deleted.
        // Deleted rides are removed from every index and schedule.
        @Override
        public boolean removeRider(int riderId)
        {
            if (! riders.findKey(riderId))
                return false;
            
            IRider rider = riders.retrieve();
            LinkedList<IRide> rider_rides = riders.retrieve().getSchedule().inOrder();
            
            if (! rider_rides.empty())
            {
                rider_rides.findFirst();
            
                while (! rider_rides.last())
                {
                 
                    //delete ride from driver schedule
                    IRide ride = rider_rides.retrieve();
                    boolean deletedRide = true;
                    
                    // delete ride if it was shared
                    if (rider_rides.retrieve() instanceof SharedRide)
                    {
                        ((SharedRide) rider_rides.retrieve()).removeParticipantById(riderId);
                        deletedRide = ((SharedRide) ride).isEmpty(); // no riders
                    }
                    
                    if (deletedRide)
                    {
                        // delete ride for driver scedule 
                        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

                        rides_bypickuplocation.findKey(ride.getPickupLocation());
                        rides_bypickuplocation.retrieve().removeKey(ride.getRideId());
                        
                        if (rides_bypickuplocation.retrieve().empty())
                            rides_bypickuplocation.removeKey(ride.getPickupLocation());
                        
                        rides_bypickuptime.findKey(ride.getTimeSlot().getStart());
                        rides_bypickuptime.retrieve().removeKey(ride.getRideId());

                        if (rides_bypickuptime.retrieve().empty())
                            rides_bypickuptime.removeKey(ride.getTimeSlot().getStart());
                        
                        // delete ride from rides
                        rides.removeKey(ride.getRideId());
                    }
                    
                    rider_rides.findNext();
                }
                //delete ride from driver schedule
                 IRide ride = rider_rides.retrieve();
                 boolean deletedRide = true;

                 // delete ride if it was shared
                 if (rider_rides.retrieve() instanceof SharedRide)
                 {
                     ((SharedRide) rider_rides.retrieve()).removeParticipantById(riderId);
                     deletedRide = ((SharedRide) ride).isEmpty();
                 }

                 if (deletedRide)
                 {
                     // delete ride for driver scedule 
                     ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

                     rides_bypickuplocation.findKey(ride.getPickupLocation());
                     rides_bypickuplocation.retrieve().removeKey(ride.getRideId());

                     if (rides_bypickuplocation.retrieve().empty())
                         rides_bypickuplocation.removeKey(ride.getPickupLocation());

                     rides_bypickuptime.findKey(ride.getTimeSlot().getStart());
                     rides_bypickuptime.retrieve().removeKey(ride.getRideId());

                     if (rides_bypickuptime.retrieve().empty())
                         rides_bypickuptime.removeKey(ride.getTimeSlot().getStart());

                     // delete ride from rides
                     rides.removeKey(ride.getRideId());
                 }

            }

            // remove rider from all indexes and scheuldes
            riders_byhomecity.findKey(rider.getHomeCity());
            riders_byhomecity.retrieve().removeKey(riderId);
            if (riders_byhomecity.retrieve().empty())
                riders_byhomecity.removeKey(rider.getHomeCity());
            
            riders_byname.findKey(rider.getName());
            riders_byname.retrieve().removeKey(riderId);
            if (riders_byname.retrieve().empty())
                riders_byname.removeKey(rider.getName());
            
            riders.removeKey(riderId);
            
            return true;
        }
        

        // Returns false if a driver with the same ID or vehicle plate already exists.
        @Override
        public boolean addDriver(IDriver driver)
        {
            boolean ToAdded = true;
            
            if ( drivers.findKey(driver.getId()) || drivers_byplatenumber.findKey(driver.getVehiclePlate()) )
                ToAdded = false; 
            
            if ( ToAdded)
            {
                    drivers.insert(driver.getId(), driver);
                    drivers_byplatenumber.insert(driver.getVehiclePlate(), driver);

                    if (drivers_byvehicleType.findKey(driver.getVehicleType()))
                        drivers_byvehicleType.retrieve().insert(driver.getId(), driver);
                    else
                    {
                        IBST<Integer, IDriver> mini_drivers = new BST<Integer, IDriver>();
                        mini_drivers.insert(driver.getId(), driver);
                        drivers_byvehicleType.insert(driver.getVehicleType(), mini_drivers);
                    }

            }
            return ToAdded ;
        }

        // Returns null if not found.
        @Override
        public IDriver searchDriverById(int driverId)
        {
            if ( drivers.findKey(driverId))
                return drivers.retrieve();
            
            return null;
        }

        // Drivers of the vehicle type, sorted by ID.
        @Override
        public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType)
        {
            LinkedList<IDriver> result = new LinkedList<IDriver>();
            
            if (drivers_byvehicleType.findKey(vehicleType))
                result = drivers_byvehicleType.retrieve().inOrder();
            
            return result;
        }

        // All drivers, sorted by ID.
        @Override
        public LinkedList<IDriver> getAllDrivers()
        {
            return drivers.inOrder();
        }

        // Removes the driver and deletes all their rides from every index and schedule.
        @Override
        public boolean removeDriver(int driverId)
        {
            if (! drivers.findKey(driverId))
                return false;
            
            IDriver driver = drivers.retrieve();
            LinkedList<IRide> driver_rides = drivers.retrieve().getSchedule().inOrder();
            
            if (! driver_rides.empty())
            {
                driver_rides.findFirst();
                while (! driver_rides.last())
                {
                    IRide ride = driver_rides.retrieve();
                    
                    // delete ride if it was shared
                    if (ride instanceof SharedRide)
                    {
                        // delete ride for all participants
                        LinkedList <IRider> participants = ((SharedRide) ride).getParticipants();
                            
                        if (!participants.empty())
                        {
                            
                            participants.findFirst();
                            while ( ! participants.last())
                            {
                                participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                                participants.findNext();
                            }
                            participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                        }  
                    }
                    else
                        ((PrivateRide) ride).getRider().getSchedule().removeKey(ride.getTimeSlot());
                    
                    // delete the shared ride and private ride
                    rides_bypickuplocation.findKey(driver_rides.retrieve().getPickupLocation());
                    rides_bypickuplocation.retrieve().removeKey(ride.getRideId());
                    if (rides_bypickuplocation.retrieve().empty())
                        rides_bypickuplocation.removeKey(ride.getPickupLocation());
                    

                    rides_bypickuptime.findKey(driver_rides.retrieve().getTimeSlot().getStart());
                    rides_bypickuptime.retrieve().removeKey(ride.getRideId());
                    if ( rides_bypickuptime.retrieve().empty() )
                        rides_bypickuptime.removeKey(ride.getTimeSlot().getStart());
                    
                    rides.removeKey(driver_rides.retrieve().getRideId());

                    driver_rides.findNext();
                }
                IRide ride = driver_rides.retrieve();
                    
                // delete ride if it was shared
                if (ride instanceof SharedRide)
                {
                    // delete ride for all participants
                    LinkedList <IRider> participants = ((SharedRide) ride).getParticipants();

                    if (participants.empty())
                    {

                        participants.findFirst();
                        while ( ! participants.last())
                        {
                            participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                            participants.findNext();
                        }
                        participants.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                    }  
                }
                else
                    ((PrivateRide) ride).getRider().getSchedule().removeKey(ride.getTimeSlot());
            
                // delete the shared ride and private ride
                rides_bypickuplocation.findKey(driver_rides.retrieve().getPickupLocation());
                rides_bypickuplocation.retrieve().removeKey(ride.getRideId());
                if (rides_bypickuplocation.retrieve().empty())
                    rides_bypickuplocation.removeKey(ride.getPickupLocation());


                rides_bypickuptime.findKey(driver_rides.retrieve().getTimeSlot().getStart());
                rides_bypickuptime.retrieve().removeKey(ride.getRideId());
                if ( rides_bypickuptime.retrieve().empty() )
                    rides_bypickuptime.removeKey(ride.getTimeSlot().getStart());
                rides.removeKey(driver_rides.retrieve().getRideId());
            }
            
            // remove driver from all indexes and scheuldes
            drivers_byplatenumber.removeKey(driver.getVehiclePlate());
                   
            drivers_byvehicleType.findKey(driver.getVehicleType());
            drivers_byvehicleType.retrieve().removeKey(driverId);
            if (drivers_byvehicleType.retrieve().empty())
                drivers_byvehicleType.removeKey(driver.getVehicleType());
                    
            drivers.removeKey(driverId);
            
            return true;
        }

        // The rider and driver must exist and the time slot must not conflict with
        // either schedule (checked with getSchedule().findKey). Returns the new ride ID, or -1.
        @Override
        public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId)
        {
                IRider rider;
                if (riders.findKey(riderId))
                {
                    rider = riders.retrieve();
                    if (conflict (rider, timeSlot ))
                        return -1;
                }
                else
                    return -1;

                IDriver driver;
                if ( drivers.findKey(driverId))
                {
                    driver = drivers.retrieve();
                    if (conflict (driver, timeSlot ))
                        return -1;
                }
                else
                    return -1;

                IPrivateRide newRide = new PrivateRide(RideCounter, pickupLocation, dropoffLocation, timeSlot, rider, driver);
                
                rider.getSchedule().insert(timeSlot, newRide);
                driver.getSchedule().insert(timeSlot, newRide);
                
                rides.insert(newRide.getRideId(), newRide);
                
                if (this.rides_bypickuplocation.findKey(pickupLocation))
                    this.rides_bypickuplocation.retrieve().insert(newRide.getRideId(), newRide);
                else
                {
                    IBST <Integer, IRide> newRides = new BST <Integer, IRide>();
                    newRides.insert(newRide.getRideId(), newRide);
                    this.rides_bypickuplocation.insert(pickupLocation, newRides);
                }
                
                if (this.rides_bypickuptime.findKey(timeSlot.getStart()))
                    this.rides_bypickuptime.retrieve().insert(newRide.getRideId(), newRide);
                else
                {
                    IBST <Integer, IRide> newRides = new BST <Integer, IRide>();
                    newRides.insert(newRide.getRideId(), newRide);
                    this.rides_bypickuptime.insert(timeSlot.getStart(), newRides);
                }
                RideCounter++;
                return newRide.getRideId();
        }


        // Same rules for every rider; riderIds must hold at least two IDs and no
        // duplicates. If any check fails nothing changes. Returns the new ride ID, or -1.
        @Override
        public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId)
        {
            if ( riderIds == null || riderIds.length <2)
                return -1;
            
            IBST <Integer, IRider> testRiders = new BST <Integer, IRider>();
            
            for ( int i =  0 ; i < riderIds.length ; i ++ )
                {
                    if (riders.findKey(riderIds[i]))
                    {
                        IRider rider = riders.retrieve();
                        
                        if (! testRiders.insert(rider.getId(), rider)  )
                            return -1;

                        if (conflict (rider, timeSlot ))
                            return -1;
                    }
                    else
                        return -1;
                }

                IDriver driver;
                if ( drivers.findKey(driverId))
                {
                    driver = drivers.retrieve();
                    if (conflict (driver, timeSlot ))
                        return -1;
                }
                else
                    return -1;

                ISharedRide newRide = new SharedRide(RideCounter, pickupLocation, dropoffLocation, timeSlot, driver);
                
                for ( int i = 0 ; i < riderIds.length ; i++)
                {
                    riders.findKey(riderIds[i]);
                    newRide.addParticipant(riders.retrieve());
                    
                    riders.retrieve().getSchedule().insert(timeSlot, newRide);
                }

                driver.getSchedule().insert(timeSlot, newRide);
                
                rides.insert(newRide.getRideId(), newRide);
                
                if (this.rides_bypickuplocation.findKey(pickupLocation))
                    this.rides_bypickuplocation.retrieve().insert(newRide.getRideId(), newRide);
                else
                {
                    IBST <Integer, IRide> newRides = new BST <Integer, IRide>();
                    newRides.insert(newRide.getRideId(), newRide);
                    this.rides_bypickuplocation.insert(pickupLocation, newRides);
                }
                
                if (this.rides_bypickuptime.findKey(timeSlot.getStart()))
                    this.rides_bypickuptime.retrieve().insert(newRide.getRideId(), newRide);
                else
                {
                    IBST <Integer, IRide> newRides = new BST <Integer, IRide>();
                    newRides.insert(newRide.getRideId(), newRide);
                    this.rides_bypickuptime.insert(timeSlot.getStart(), newRides);
                }
                
                RideCounter++;
                return newRide.getRideId();
        }

        private boolean conflict (IPerson person , ITimeSlot timeslot)
        {
            return person.getSchedule().findKey(timeslot);
        }
        
        
        // Deletes the ride from every index and from the schedules of its driver and riders.
        // Returns false if there is no ride with this ID.
        @Override
        public boolean cancelRide(int rideId)
        {
            if ( rides.findKey(rideId))
            {
                IRide ride = rides.retrieve();

                rides.removeKey(rideId);
                
                if (this.rides_bypickuplocation.findKey(ride.getPickupLocation()))
                {
                    rides_bypickuplocation.retrieve().removeKey(rideId);
                    if ( rides_bypickuplocation.retrieve().empty())
                        rides_bypickuplocation.removeKey(ride.getPickupLocation());
                }
                
                
                if (this.rides_bypickuptime.findKey(ride.getTimeSlot().getStart()))
                {
                    this.rides_bypickuptime.retrieve().removeKey(rideId);
                    if (rides_bypickuptime.retrieve().empty())
                        rides_bypickuptime.removeKey(ride.getTimeSlot().getStart());
                }
                
                if ( ride instanceof SharedRide)
                {
                    LinkedList <IRider> allrider = ((SharedRide) ride).getParticipants();
                    if (allrider != null && ! allrider.empty())
                    {
                        allrider.findFirst();
                        while ( ! allrider.last())
                        {
                            allrider.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                            allrider.findNext();
                        }
                        allrider.retrieve().getSchedule().removeKey(ride.getTimeSlot());
                    }
                }
                else
                    if ( riders.findKey(((PrivateRide) ride).getRider().getId()))
                            riders.retrieve().getSchedule().removeKey(ride.getTimeSlot());

                if ( drivers.findKey(ride.getDriver().getId()))
                        drivers.retrieve().getSchedule().removeKey(ride.getTimeSlot());

                return true;
            }
            return false;
        }

        // Rides from the pickup location, sorted by ride ID.
        @Override
        public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation)
        {
            LinkedList<IRide> result = new LinkedList<IRide>();

            if (this.rides_bypickuplocation.findKey(pickupLocation))
                result = rides_bypickuplocation.retrieve().inOrder();

            return result;
        }

        // Rides of any rider with this full name (found through the riders' schedules),
        // each ride once, sorted by ride ID.
        @Override
        public LinkedList<IRide> searchRidesByRiderName(String riderName)
        {
            IBST<Integer, IRide> allrides  = new  BST<Integer, IRide>();
            LinkedList<IRide> result = new LinkedList<IRide>();
            
            if (riders_byname.findKey(riderName))
            {
                LinkedList<IRider> rider_rides = riders_byname.retrieve().inOrder();
                if ( ! rider_rides.empty())
                {
                    rider_rides.findFirst();
                    while (! rider_rides.last())
                    {
                        addToTree(allrides, rider_rides.retrieve().getSchedule().inOrder());
                        rider_rides.findNext();
                    }
                    addToTree(allrides, rider_rides.retrieve().getSchedule().inOrder());    
                }
            }          
            result = allrides.inOrder();
            return result;
        }
        
        // add linked list rides by id to BST without any duplicates 
        private void addToTree(IBST<Integer, IRide> allrides, LinkedList<IRide> mini)
        {
            if ( !mini.empty())
            {
                mini.findFirst();
                while (! mini.last())
                {
                    allrides.insert(mini.retrieve().getRideId(), mini.retrieve());
                    mini.findNext();
                }
                allrides.insert(mini.retrieve().getRideId(), mini.retrieve());
            }
        }
                
        // Participants of the shared ride with this ID, sorted by rider ID.
        @Override
        public LinkedList<IRider> getSharedRideParticipants(int rideId)
        {
            LinkedList<IRider> result = new LinkedList<IRider>();
         
            if (rides.findKey(rideId) && rides.retrieve() instanceof SharedRide)
                result =  ((SharedRide) rides.retrieve()).getParticipants();
            
            return result;
                
        }

        // All rides, alphabetically by pickup location (ties by ride ID).
        @Override
        public LinkedList<IRide> getAllRidesAlphabetically()
        {
            LinkedList<IRide> allRides = new LinkedList<IRide>();

            if ( ! rides_bypickuplocation.empty())
            {
                LinkedList <IBST<Integer, IRide>> rides_byname = rides_bypickuplocation.inOrder();
                if (! rides_byname.empty())
                {
                    rides_byname.findFirst();
                    while (! rides_byname.last())
                    {
                        allRides.addList( rides_byname.retrieve().inOrder() );
                        rides_byname.findNext();
                    }
                    allRides.addList( rides_byname.retrieve().inOrder() );
                }
            }

            return allRides;
        }
        
        
        // Rides with from <= pickup date/time <= to, sorted by pickup date/time, then ride ID.
        @Override
        public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to)
        {
            LinkedList<IRide> result = new LinkedList<IRide> ();
            
            if ( from == null || to == null)
                return result;
            
            LinkedList < IBST<Integer, IRide >> rides_groups = rides_bypickuptime.rangeSearch(from, to);
            if (rides_groups.empty())
                return result;

            rides_groups.findFirst();
            while ( ! rides_groups.last())
            {
                // all rides with same pickup time ordered by id 
                LinkedList < IRide> sameFrom = rides_groups.retrieve().inOrder();
                
                // add all rides
                if (! sameFrom.empty())
                {
                    sameFrom.findFirst();
                    while (! sameFrom.last())
                    {
                        result.insert(sameFrom.retrieve());
                        sameFrom.findNext();
                    }
                    result.insert(sameFrom.retrieve());
                }
                rides_groups.findNext();
            }
            // all rides with same pickup time ordered by id 
            LinkedList < IRide> sameFrom = rides_groups.retrieve().inOrder();

            // add all rides
            if (! sameFrom.empty())
            {
                sameFrom.findFirst();
                while (! sameFrom.last())
                {
                    result.insert(sameFrom.retrieve());
                    sameFrom.findNext();
                }
                result.insert(sameFrom.retrieve());
            }
            return result;
        }
        

        // Drivers of the vehicle type with no ride overlapping the time slot, sorted by ID.
        @Override
        public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType)
        {
            LinkedList<IDriver> allDrivers = new LinkedList<IDriver> ();
                    
            if (drivers_byvehicleType != null && drivers_byvehicleType.findKey(vehicleType))
            {
                allDrivers = drivers_byvehicleType.retrieve().inOrder();
                
                if (! allDrivers.empty())
                {
                    allDrivers.findFirst();
                    while (! allDrivers.last())
                    {
                        if ( conflict(allDrivers.retrieve(), timeSlot))
                            allDrivers.remove();
                        else
                            allDrivers.findNext();
                    }
                    if ( conflict(allDrivers.retrieve(), timeSlot))
                        allDrivers.remove();
                }
            }
            return allDrivers;
        }


        // Number of nodes visited when the rider-ID index is searched for this ID (IBST.nbKeyComp).
        @Override
        public int nbKeyCompRiderById(int riderId)
        {
            return riders.nbKeyComp(riderId);
        }

        // size() of the given index; for a BST inside a BST, the number of keys of the outer BST.
        @Override
        public int indexSize(IndexName index)
        {
            int size = 0;
           switch (index)
           {
               case RIDERS_BY_ID:
                   size = riders.size();
                   break;
                   
               case RIDERS_BY_NAME:
                   size = riders_byname.size();
                   break;
                   
               case RIDERS_BY_HOME_CITY:
                   size = riders_byhomecity.size();
                   break;
                   
               case DRIVERS_BY_ID:
                   size = drivers.size();
                   break;
                   
               case DRIVERS_BY_PLATE:
                   size = drivers_byplatenumber.size();
                   break;
                   
               case DRIVERS_BY_VEHICLE_TYPE:
                   size = drivers_byvehicleType.size();
                   break;
                   
               case RIDES_BY_ID:
                   size = rides.size();
                   break;
                   
               case RIDES_BY_PICKUP_LOCATION:
                   size = this.rides_bypickuplocation.size();
                   break;
                   
               case RIDES_BY_PICKUP_TIME:
                   size = this.rides_bypickuptime.size();
                   break;
                   
            }
           return size;
        }
	
        // height() of the given index; for a BST inside a BST, the height of the outer BST.
        @Override
        public int indexHeight(IndexName index)
        {
            int height = 0;
           switch (index)
           {
               case RIDERS_BY_ID:
                   height = riders.height();
                   break;
                   
               case RIDERS_BY_NAME:
                   height = riders_byname.height();
                   break;
                   
               case RIDERS_BY_HOME_CITY:
                   height = riders_byhomecity.height();
                   break;
                   
               case DRIVERS_BY_ID:
                   height = drivers.height();
                   break;
                   
               case DRIVERS_BY_PLATE:
                   height = drivers_byplatenumber.height();
                   break;
                   
               case DRIVERS_BY_VEHICLE_TYPE:
                   height = drivers_byvehicleType.height();
                   break;
                   
               case RIDES_BY_ID:
                   height = rides.height();
                   break;
                   
               case RIDES_BY_PICKUP_LOCATION:
                   height = this.rides_bypickuplocation.height();
                   break;
                   
               case RIDES_BY_PICKUP_TIME:
                   height = this.rides_bypickuptime.height();
                   break;
            }
           return height;
        }
}