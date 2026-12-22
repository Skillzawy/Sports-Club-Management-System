import java.util.ArrayList;

public class PlayGround implements Bookable {
    private int groundId;
    private String name;
    private String type;
    private String location;
    private boolean isIndoor;
    private int maxCapacity;
    private boolean isOccupied;
    private ArrayList<Schedule> schedules = new ArrayList<>();

    public PlayGround(int groundId, String name, String type, String location,
                      boolean isIndoor, int maxCapacity) {
        this.groundId = groundId;
        this.name = name;
        this.type = type;
        this.location = location;
        this.isIndoor = isIndoor;
        this.maxCapacity = maxCapacity;
        this.isOccupied = false;
    }

    public int getGroundId() { return groundId; }

    public String getName() { return name; }

    public boolean isIndoor() { return isIndoor; }

    public int getMaxCapacity() { return maxCapacity; }

    public void addSchedule(Schedule s) { schedules.add(s); }

    public boolean checkAvailability() { return !isOccupied; }

    public ArrayList<Schedule> getFreeSchedules() {
        ArrayList<Schedule> free = new ArrayList<>();
        for (Schedule s : schedules) {
            if (!s.isFull()) free.add(s);
        }
        return free;
    }

    public void bookGround(Schedule s) throws GroundNotAvailableException {
        if (isOccupied || s.isFull()) {
            throw new GroundNotAvailableException(name, getFreeSchedules());
        }
        s.reserveSlot(s.getTimeSlot());
        if (getFreeSchedules().isEmpty()) {
            allocate();                    // every session is full -> ground is occupied
        }
    }

    public boolean allocate() {
        if (isOccupied) return false;
        isOccupied = true;
        return true;
    }

    public void release() {
        isOccupied = false;
    }

    public Schedule getSessionAt(TimeSlot slot) {
        for (Schedule s : schedules) {
            if (s.getTimeSlot().overlaps(slot)) return s;
        }
        return null;
    }

    public boolean hasConflict(TimeSlot slot) {
        return !isSlotAvailable(slot);
    }

    @Override
    public boolean reserveSlot(TimeSlot slot) {
        Schedule s = getSessionAt(slot);
        return !isOccupied && s != null && s.reserveSlot(slot);
    }

    @Override
    public boolean isSlotAvailable(TimeSlot slot) {
        Schedule s = getSessionAt(slot);
        return !isOccupied && s != null && s.isSlotAvailable(slot);
    }

    @Override
    public String toString() {
        return "Ground #" + groundId + " | " + name + " | " + type + " | " + location
                + (isIndoor ? " | indoor" : " | outdoor") + " | capacity " + maxCapacity
                + (isOccupied ? " | OCCUPIED" : " | has free sessions");
    }
    public String getType() { return type; }
    
        // A ground can only host activities of its own sport. The sport of an activity is its class
    // name (Football, Basketball, Tennis, Swimming), and it must match this ground's Type field.
    public boolean canHost(SportActivity a) {
        if (a == null || type == null) return false;
        String t = type.trim();
        if (t.equalsIgnoreCase(a.getClass().getSimpleName())) return true;
        // the Add Ground form suggests "Pool" as a type, so pools count as Swimming grounds
        return a instanceof Swimming
                && (t.equalsIgnoreCase("Pool") || t.equalsIgnoreCase("Swimming Pool"));
    }
    
    public String getLocation() { return location; }

    public ArrayList<Schedule> getSchedules() { return schedules; }

    public void setName(String name) { this.name = name; }

    public void setType(String type) { this.type = type; }

    public void setLocation(String location) { this.location = location; }

    public void setIndoor(boolean indoor) { this.isIndoor = indoor; }

    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
}
