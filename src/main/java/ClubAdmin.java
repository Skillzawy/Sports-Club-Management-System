public class ClubAdmin extends Person {
    private String adminRole;
    private ClubManager clubManager;

    public ClubAdmin(int id, String name, String email, String adminRole, ClubManager clubManager) {
        super(id, name, email);
        this.adminRole = adminRole;
        this.clubManager = clubManager;
    }

    public void viewAllMembers() {
        System.out.println("--- ALL MEMBERS ---");
        for (Member m : clubManager.getMembers()) m.displayInfo();
    }

    public void viewAllCoaches() {
        System.out.println("--- ALL COACHES ---");
        for (Coach c : clubManager.getCoaches()) c.displayInfo();
    }

    public void viewAllSchedules() {
        System.out.println("--- ALL SCHEDULES ---");
        for (Schedule s : clubManager.getSchedules()) s.displaySchedule();
    }

    public void viewAllReservations() {
        System.out.println("--- ALL RESERVATIONS ---");
        if (clubManager.getReservations().isEmpty()) System.out.println("(none yet)");
        for (Reservation r : clubManager.getReservations()) System.out.println(r);
    }

    public void viewAllPayments() {
        System.out.println("--- ALL PAYMENTS ---");
        if (clubManager.getPayments().isEmpty()) System.out.println("(none yet)");
        for (Payment p : clubManager.getPayments()) System.out.println(p);
    }

    public double calculateCoachSalary(Coach c, String month) {
        return c.calculateSalary(month);
    }

    public void payCoach(Coach c, String month) throws ClubException {
        c.receiveSalary(month, this);
    }

    public void generateReport() {
        double expectedRevenue = 0, received = 0, salaries = 0;
        for (SportActivity a : clubManager.getActivities()) expectedRevenue += a.calculateMonthlyRevenue();
        for (Payment p : clubManager.getPayments()) if (p.isPaid()) received += p.getAmount();
        for (Coach c : clubManager.getCoaches()) salaries += c.getTotalPaid();
        System.out.println("========== CLUB REPORT (" + name + ", " + adminRole + ") ==========");
        System.out.println("Members: " + clubManager.getMembers().size()
                + " | Coaches: " + clubManager.getCoaches().size()
                + " | Activities: " + clubManager.getActivities().size()
                + " | Grounds: " + clubManager.getGrounds().size());
        System.out.printf("Expected monthly revenue (all activities): %.2f%n", expectedRevenue);
        System.out.printf("Member payments received: %.2f%n", received);
        System.out.printf("Coach salaries paid: %.2f%n", salaries);
        System.out.println("===========================================================");
    }

    @Override
    public void displayInfo() {
        System.out.println("Admin #" + personId + " | " + name + " | " + adminRole);
    }
}   