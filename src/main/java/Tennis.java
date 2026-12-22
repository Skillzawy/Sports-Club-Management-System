import java.time.LocalDate;

public class Tennis extends IndividualSport {
    private double courtRentFee;

    public Tennis(int id, String title, double fee, int maxMembers, Coach coach,
                  LocalDate nextRegistrationDate, int courtNumber, boolean equipmentProvided,
                   double courtRentFee) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate,
                courtNumber, equipmentProvided);
        this.courtRentFee = courtRentFee;
    }

    @Override
    public double calculateMonthlyRevenue() {
        return super.calculateMonthlyRevenue() + (courtRentFee * enrolledCount);
    }
}