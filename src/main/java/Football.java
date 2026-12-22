import java.time.LocalDate;

public class Football extends TeamSport {
    private double PitchEntryFee;

    public Football(int id, String title, double fee, int maxMembers, Coach coach,
                    LocalDate nextRegistrationDate, int teamSize, int fieldNumber,
                    int matchesPerMonth, double PitchEntryFee) {
        super(id, title, fee, maxMembers, coach, nextRegistrationDate,
                teamSize, fieldNumber, matchesPerMonth);
        this.PitchEntryFee = PitchEntryFee;
    }

    @Override
    public double calculateMonthlyRevenue() {
        return super.calculateMonthlyRevenue() +  (PitchEntryFee * enrolledCount);
    }
}