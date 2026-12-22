public interface Bookable {
    boolean reserveSlot(TimeSlot slot);
    boolean isSlotAvailable(TimeSlot slot);
}