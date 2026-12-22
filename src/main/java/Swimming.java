import java.time.LocalDate;

public class Swimming extends IndividualSport {
    private double laneRentFee;

    public Swimming(int id, String title, double fee, int maxMembers, Coach coach,
                    LocalDate nextRegistrationDate, int courtNumber, boolean equipmentProvided,
                    double laneRentFee) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate,
                courtNumber, equipmentProvided);
        this.laneRentFee = laneRentFee;
    }

    @Override
    public double calculateMonthlyRevenue() {
        return super.calculateMonthlyRevenue() + (laneRentFee * enrolledCount);
    }
}