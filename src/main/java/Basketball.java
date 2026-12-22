import java.time.LocalDate;

public class Basketball extends TeamSport {
    private double courtBookingFee;

    public Basketball(int id, String title, double fee, int maxMembers, Coach coach,
                      LocalDate nextRegistrationDate, int teamSize, int fieldNumber,
                      int matchesPerMonth, double courtBookingFee) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate,
                teamSize, fieldNumber, matchesPerMonth);
        this.courtBookingFee = courtBookingFee;
    }

    @Override
    public double calculateMonthlyRevenue() {
        return super.calculateMonthlyRevenue() + (courtBookingFee * enrolledCount);
    }
}