import java.util.ArrayList;

public class GroundNotAvailableException extends ClubException {
    private String groundName;
    private ArrayList<Schedule> freeSchedules;

    public GroundNotAvailableException(String name, ArrayList<Schedule> freeSchedules) {
        super("The ground \"" + name + "\" is not available.");
        this.groundName = name;
        this.freeSchedules = freeSchedules;
    }

    public ArrayList<Schedule> getFreeSchedules() {
        return freeSchedules;
    }

    public void showFreeSchedules() {
        System.out.println(getUserMessage());
    }

    @Override
    public String getUserMessage() {
        StringBuilder sb = new StringBuilder("The ground \"" + groundName + "\" is not available.");
        if (freeSchedules.isEmpty()) {
            sb.append("\n  There is no free schedule on this ground right now.");
        } else {
            sb.append("\n  Free schedules on this ground:");
            for (Schedule s : freeSchedules) {
                sb.append("\n   - ").append(s);
            }
        }
        return sb.toString();
    }
}