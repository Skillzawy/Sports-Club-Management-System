public class Schedule implements Bookable {
    private int scheduleId;
    private TimeSlot timeSlot;
    private int reservedCount;
    private SportActivity activity;
    private Coach coach;
    private PlayGround ground;

    public Schedule(int scheduleId, TimeSlot timeSlot, SportActivity activity,
                    Coach coach, PlayGround ground) {
        this.scheduleId = scheduleId;
        this.timeSlot = timeSlot;
        this.activity = activity;
        this.coach = coach;
        this.ground = ground;
        this.reservedCount = 0;
    }

    public int getScheduleId() { return scheduleId; }

    public TimeSlot getTimeSlot() { return timeSlot; }

    public SportActivity getActivity() { return activity; }

    public Coach getCoach() { return coach; }

    public PlayGround getGround() { return ground; }

    public int getReservedCount() { return reservedCount; }

    // a session can host as many reservations as the smaller of:
    //the activity size, the ground capacity
    public int getCapacity() {
        return Math.min(activity.getMaxMembers(), ground.getMaxCapacity());
    }

    public boolean isFull() { return reservedCount >= getCapacity(); }

    public boolean isBooked() { return reservedCount > 0; }

    
    
    // a session may have no coach: then it is an open session that every member can book
    public boolean hasCoach() { return coach != null; }
 
    public String getCoachName() { return coach == null ? "No coach" : coach.getName(); }
    
    
    
    
    @Override
    public boolean reserveSlot(TimeSlot slot) {
        if (!timeSlot.overlaps(slot) || isFull()) return false;
        reservedCount++;
        return true;
    }

    @Override
    public boolean isSlotAvailable(TimeSlot slot) {
        return timeSlot.overlaps(slot) && !isFull();
    }

    public boolean releaseSlot() {
        if (reservedCount == 0) return false;
        reservedCount--;
        return true;
    }

    public void displaySchedule() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return "Schedule #" + scheduleId + " | " + activity.getTitle() + " | " + timeSlot
               + " | " + (coach == null ? "no coach" : "coach " + coach.getName())
+ " | ground " + ground.getName()
                + " | booked " + reservedCount + "/" + getCapacity()
                + (isFull() ? " [FULL]" : " [FREE]" );
    }
    /** Used by ClubManager.updateSchedule, which keeps the coach and ground lists in sync. */
    public void update(TimeSlot timeSlot, SportActivity activity, Coach coach, PlayGround ground) {
        this.timeSlot = timeSlot;
        this.activity = activity;
        this.coach = coach;
        this.ground = ground;
    }
}
