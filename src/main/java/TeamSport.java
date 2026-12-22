import java.time.LocalDate;

public class TeamSport extends SportActivity {
    private int teamSize;
    private int fieldNumber;
    private int matchesPerMonth;

    public TeamSport(int id, String title, double fee, int maxMembers, Coach coach,
                     LocalDate nextRegistrationDate,
                     int teamSize, int fieldNumber, int matchesPerMonth) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate);
        this.teamSize = teamSize;
        this.fieldNumber = fieldNumber;
        this.matchesPerMonth = matchesPerMonth;
    }

    public int getMatchesPerMonth() { return matchesPerMonth; }

    @Override
    public double calculateMonthlyRevenue() {
        return enrolledCount * getFee();
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("   Team size " + teamSize + " | field " + fieldNumber
                + " | matches/month " + matchesPerMonth);
    }
}
//getmatchespermatch is not in class diagram