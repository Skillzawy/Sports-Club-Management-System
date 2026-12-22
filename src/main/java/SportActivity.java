import java.time.LocalDate;

public abstract class SportActivity implements Comparable<SportActivity> {
    private int activityId;
    private String title;
    private double fee;
    protected int enrolledCount;
    private int maxMembers;
    private LocalDate nextRegistrationDate;
    private Coach coach;
    private boolean requiresCoach;

    public SportActivity(int activityId, String title, double fee, int maxMembers,
                         Coach coach, LocalDate nextRegistrationDate) {
        this.activityId = activityId;
        this.title = title;
        this.fee = fee;
        this.maxMembers = maxMembers;
        this.coach = coach;
        this.requiresCoach = (coach != null);
        this.nextRegistrationDate = nextRegistrationDate;
    }

    public int getActivityId() { return activityId; }

    public String getTitle() { return title; }

    public double getFee() { return fee; }

    public int getEnrolledCount() { return enrolledCount; }

    public int getMaxMembers() { return maxMembers; }

    public boolean requiresCoach() { return requiresCoach; }

    public Coach getCoach() { return coach; }
    
    public String getCoachName() { return coach == null ? "No coach" : coach.getName(); }   

    public LocalDate getNextRegistrationDate() { return nextRegistrationDate; }

    public boolean hasAvailableSpot() {
        return enrolledCount < maxMembers;
    }

    public void enrollMember(Member m) throws ActivityFullException {
        if (!hasAvailableSpot()) {
            throw new ActivityFullException(title, nextRegistrationDate);
        }
        enrolledCount++;
    }

    // natural order: by fee, then by title
    @Override
    public int compareTo(SportActivity other) {
        int result = Double.compare(this.fee, other.fee);
        return (result != 0) ? result : this.title.compareTo(other.title);
    }

    public abstract double calculateMonthlyRevenue();

    public void displayInfo() {
        System.out.printf("Activity #%d | %s | fee %.2f | %d/%d members | coach %s | revenue %.2f%n",
                activityId, title, fee, enrolledCount, maxMembers,
                getCoachName(), calculateMonthlyRevenue());
    }
    public void setTitle(String title) { this.title = title; }

    public void setFee(double fee) { this.fee = fee; }

    public void setMaxMembers(int maxMembers) { this.maxMembers = maxMembers; }

    public void setCoach(Coach coach) { this.coach = coach; }
    
    public void setCoachRequirement(boolean requiresCoach, Coach coach) throws ClubException {
        if (requiresCoach && coach == null) {
            throw new ClubException("An activity with a coach requires a coach to be selected.");
        }
        this.requiresCoach = requiresCoach;
        this.coach = requiresCoach ? coach : null;
    }
    public void setNextRegistrationDate(LocalDate date) { this.nextRegistrationDate = date; }

    public void releaseSpot() {
        if (enrolledCount > 0) {
            enrolledCount--;
        }
    }
}
