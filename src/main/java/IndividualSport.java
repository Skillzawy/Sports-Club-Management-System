import java.time.LocalDate;

public class IndividualSport extends SportActivity {
    private int courtNumber;
    private boolean equipmentProvided;
    public IndividualSport(int id, String title, double fee, int maxMembers, Coach coach,
                           LocalDate nextRegistrationDate,
                           int courtNumber, boolean equipmentProvided) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate);
        this.courtNumber = courtNumber;
        this.equipmentProvided = equipmentProvided;
    }

    @Override
    public double calculateMonthlyRevenue() {
        return enrolledCount * getFee();
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("   Court " + courtNumber + " | equipment provided: " + equipmentProvided);
    }
}