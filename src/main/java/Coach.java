import java.util.ArrayList;

public class Coach extends Person {
    private String specialty;
    private double hourlyRate;
    private CoachSchedule workSchedule;
    private double totalPaid;
    private ArrayList<String> paidMonths = new ArrayList<>();   // months (yyyy-MM) already paid

    public Coach(int id, String name, String email, String specialty, double hourlyRate) {
        super(id, name, email);
        this.specialty = specialty;
        this.hourlyRate = hourlyRate;
        this.workSchedule = new CoachSchedule(id, this);
        this.totalPaid = 0;
    }

    public CoachSchedule getWorkSchedule() { return workSchedule; }

    public double getTotalPaid() { return totalPaid; }

    public boolean isAvailable(TimeSlot slot) {
        return workSchedule.isFree(slot);
    }
    
    // A coach may only lead activities of his own sport (Football, Basketball, Tennis, Swimming).
    public boolean canCoach(SportActivity a) {
        return a != null && specialty != null
                && specialty.trim().equalsIgnoreCase(a.getClass().getSimpleName());
    }

    public void assignSchedule(Schedule s) throws ScheduleConflictException {
        workSchedule.addSession(s);        // may throw ScheduleConflictException
    }

    // month format: "yyyy-MM", for example "2026-12"
    public double calculateSalary(String month) {
        return workSchedule.getMonthlyHours(month) * hourlyRate;
    }

    public void receiveSalary(String month, ClubAdmin admin) throws ClubException {
        if (paidMonths.contains(month)) {
            throw new ClubException("This coach's salary has already been paid for this month.");
        }
        double amount = calculateSalary(month);
        if (amount <= 0) {
            throw new InvalidPaymentException(0);     // nothing to pay for this month
        }
        totalPaid += amount;
        paidMonths.add(month);
        issuePayslip(month);
    }

    public void issuePayslip(String month) {
        double hours = workSchedule.getMonthlyHours(month);
        System.out.println("---------- PAYSLIP ----------");
        System.out.println("Coach: " + name + " | Month: " + month);
        System.out.println("Hours worked: " + hours + " x rate " + hourlyRate);
        System.out.println("Amount: " + (hours * hourlyRate));
        System.out.println("-----------------------------");
    }

    @Override
    public void displayInfo() {
        System.out.println("Coach #" + personId + " | " + name + " | " + specialty
                + " | rate " + hourlyRate + "/hour | sessions: "
                + workSchedule.getSessions().size() + " | total paid: " + totalPaid);
    }
    public String getSpecialty() { return specialty; }

    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public double getHourlyRate() { return hourlyRate; }

    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
}

