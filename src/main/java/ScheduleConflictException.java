public class ScheduleConflictException extends ClubException {
    private Coach coach;
    private TimeSlot requestedSlot;

    
    public ScheduleConflictException(Coach coach, TimeSlot slot) {
        super("This coach (" + coach.getName() + ") is already booked at this time ("
                + slot + "). Please choose another time slot");
        this.coach = coach;
        this.requestedSlot = slot;
    }
}