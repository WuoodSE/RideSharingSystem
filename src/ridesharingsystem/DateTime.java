package ridesharingsystem;
/*
    DateTime: This class implements the IDateTime interface and represents a single point
    in time (year, month, day, hour, minute). It is used by Ride to represent the pickup
    time and the drop-off time. Once a DateTime is created via its constructor, its fields
    must not be modified. DateTime must implement Comparable<IDateTime>, ordering
    chronologically (year, then month, then day, then hour, then minute), since this ordering
    is what schedulePrivateRide and scheduleSharedRide rely on to detect overlapping rides.
*/

/**
 * Minimal date/time abstraction used by private rides and shared rides.
 * Implementations must define chronological ordering via compareTo.
 */


public class DateTime implements IDateTime {

    int day;
    int month;
    int year;
    int hour;
    int minute;

   
    //month/day/year hour:minute
    public DateTime (String dt)
    {
        dt = dt.trim();
        int first_S  = dt.indexOf('/');
        int second_S  = dt.lastIndexOf('/');
        int space = dt.lastIndexOf(' ');
        int first_dots = dt.indexOf(':');

                
        this.month = Integer.parseInt(dt.substring(0,first_S));
        if (this.month >12  || this.month < 1)
            this.month = 1;
            
        this.day = Integer.parseInt(dt.substring(first_S+1, second_S));
        if (this.day >31  || this.day < 1)
            this.day = 1;

        this.year = Integer.parseInt(dt.substring( second_S+1, space));

        this.hour = Integer.parseInt(dt.substring( space+1 , first_dots));
        if (this.hour >23  || this.hour < 0)
            this.hour = 0;

        this.minute = Integer.parseInt(dt.substring( first_dots+1));
        if (this.minute > 59  || this.minute < 0)
            this.minute = 0;
    }
    
    public DateTime ( int year1, int month1, int day1 , int hour1, int mintue1)
    {
        this.year = year1;
        this.month = month1;
        this.day = day1;
        this.hour = hour1;
        this.minute = mintue1;
    }
    
    //return year. 
    @Override
    public int getYear()
    {
        return year;
    }

    //return month in [1..12]. 
    @Override
    public int getMonth()
    {
        return month;
    }

    //return day in [1..31]. 
    @Override
    public int getDay()
    {
        return day;
    }

    //return hour in [0..23]. 
    @Override
    public int getHour()
    {
        return hour;
    }

    //return minute in [0..59]. 
    @Override
    public int getMinute()
    {
        return minute;
    }

    //Formats this date/time for display (e.g., "MM/DD/YYYY HH:MM").
    @Override
    public String format()
    {
        String str = "";
        str += String.format("%02d" , month) + "/";
        str += String.format("%02d" , day) + "/";
        str += String.format("%04d" , year) + " ";
        str += String.format("%02d" , hour) + ":";
        str += String.format("%02d" , minute) ;
        return str;
    }
    
    /**
     * Compares this date/time with another chronologically: by year, then
     * month, then day, then hour, then minute. Returns a negative integer,
     * zero, or a positive integer as this date/time is earlier than, equal
     * to, or later than the other date/time. This ordering is what
     * schedulePrivateRide and scheduleSharedRide must use to detect whether
     * two time ranges overlap.
     */
    @Override
    public int compareTo(IDateTime other)
    {
        if (this.year != other.getYear())
            return (this.year - other.getYear());
        else if (this.month != other.getMonth())
            return (this.month - other.getMonth());
        else if (this.day != other.getDay())
            return (this.day - other.getDay());
        else if (this.hour != other.getHour())
            return (this.hour - other.getHour());
        return (this.minute - other.getMinute());
    }

}