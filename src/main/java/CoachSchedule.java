import java.util.ArrayList;

public class CoachSchedule {
    private int coachScheduleId;
    private Coach coach;
    private ArrayList<Schedule> sessions = new ArrayList<>();

    public CoachSchedule(int id, Coach coach) {
        this.coachScheduleId = id;
        this.coach = coach;
    }

    public int getCoachScheduleId() { return coachScheduleId; }

    public Coach getCoach() { return coach; }

    public ArrayList<Schedule> getSessions() { return sessions; }

    public boolean isFree(TimeSlot slot) {
        for (Schedule s : sessions) {
            if (s.getTimeSlot().overlaps(slot)) return false;
        }
        return true;
    }

    public void addSession(Schedule s) throws ScheduleConflictException {
        if (!isFree(s.getTimeSlot())) {
            throw new ScheduleConflictException(coach, s.getTimeSlot());
        }
        sessions.add(s);
    }

    public void displayWeeklyPlan() {
        System.out.println("Plan of " + coach.getName() + ":");
        if (sessions.isEmpty()) System.out.println("  (no sessions)");
        for (Schedule s : sessions) System.out.println("  " + s);
    }

    // month format: "yyyy-MM", for example "2026-12"
    public double getMonthlyHours(String month) {
        double hours = 0;
        for (Schedule s : sessions) {
            if (s.getTimeSlot().getDate().toString().startsWith(month)) {
                hours += s.getTimeSlot().getDurationHours();
            }
        }
        return hours;
    }
}

