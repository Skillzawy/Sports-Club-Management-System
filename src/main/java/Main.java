import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    static int reservationCounter = 1;
    static int paymentCounter = 1;

    public static void main(String[] args) {
        ClubManager cm = new ClubManager();
        ClubAdmin admin = new ClubAdmin(900, "Club Owner", "admin@club.com", "General Manager", cm);
        try {
            seed(cm);
        } catch (ClubException e) {
            cm.handleError(e);
        }

        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt(sc, "Choose an option: ");
            try {
                switch (choice) {
                    case 1:
                        cm.displayAllActivities();
                        break;
                    case 2:
                        cm.sortActivities();
                        System.out.println("Sorted by fee (then title):");
                        cm.displayAllActivities();
                        break;
                    case 3:
                        cm.sortActivitiesByRevenue();
                        System.out.println("Sorted by monthly revenue:");
                        cm.displayAllActivities();
                        break;
                    case 4:
                        cm.compareCategoryRevenue();
                        break;
                    case 5: {
                        for (Member m : cm.getMembers()) m.displayInfo();
                        Member m = findMember(cm, readInt(sc, "Member id: "));
                        cm.displayAllActivities();
                        SportActivity a = findActivity(cm, readInt(sc, "Activity id: "));
                        if (m == null || a == null) {
                            System.out.println("Member or activity not found.");
                            break;
                        }
                        m.enrollActivity(a);
                        break;
                    }
                    case 6: {
                        for (Member m : cm.getMembers()) m.displayInfo();
                        Member m = findMember(cm, readInt(sc, "Member id: "));
                        for (Schedule s : cm.getSchedules()) s.displaySchedule();
                        Schedule s = findSchedule(cm, readInt(sc, "Schedule id: "));
                        if (m == null || s == null) {
                            System.out.println("Member or schedule not found.");
                            break;
                        }
                        System.out.println("Activity fee is " + s.getActivity().getFee());
                        double amount = readDouble(sc, "Amount to pay: ");
                        Reservation r = new Reservation(reservationCounter++, m,
                                s.getActivity(), s, s.getGround());
                        Payment p = new Payment(paymentCounter++, m, s.getActivity(), amount);
                        r.confirmReservation(p);      // ground check, payment check, then booking
                        cm.makeReservation(r);
                        cm.processPayment(p);
                        p.displayReceipt();
                        System.out.println("Reservation confirmed: " + r);
                        break;
                    }
                    case 7: {
                        for (PlayGround g : cm.getGrounds()) System.out.println(g);
                        PlayGround g = findGround(cm, readInt(sc, "Ground id: "));
                        if (g == null) {
                            System.out.println("Ground not found.");
                            break;
                        }
                        cm.showFreeSchedules(g);
                        break;
                    }
                    case 8:
                        admin.viewAllMembers();
                        admin.viewAllCoaches();
                        admin.viewAllSchedules();
                        admin.viewAllReservations();
                        admin.viewAllPayments();
                        break;
                    case 9: {
                        for (Coach c : cm.getCoaches()) c.displayInfo();
                        Coach c = findCoach(cm, readInt(sc, "Coach id: "));
                        if (c == null) {
                            System.out.println("Coach not found.");
                            break;
                        }
                        String defaultMonth = LocalDate.now().plusDays(1).toString().substring(0, 7);
                        System.out.print("Month (yyyy-MM, for example " + defaultMonth + "): ");
                        String month = sc.nextLine().trim();
                        System.out.println("Salary due: " + admin.calculateCoachSalary(c, month));
                        admin.payCoach(c, month);
                        break;
                    }
                    case 10:
                        admin.generateReport();
                        break;
                    case 11:
                        runExceptionDemo(cm);
                        break;
                    case 12: {
                        if (cm.getReservations().isEmpty()) {
                            System.out.println("There are no reservations yet.");
                            break;
                        }
                        for (int i = 0; i < cm.getReservations().size(); i++) {
                            System.out.println((i + 1) + ") " + cm.getReservations().get(i));
                        }
                        int pick = readInt(sc, "Number of the reservation to cancel: ");
                        if (pick < 1 || pick > cm.getReservations().size()) {
                            System.out.println("Invalid number.");
                            break;
                        }
                        boolean done = cm.getReservations().get(pick - 1).cancelReservation();
                        System.out.println(done ? "Reservation cancelled." : "It was already cancelled.");
                        break;
                    }
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option, try again.");
                }
            } catch (ClubException e) {
                cm.handleError(e);
            }
        }
    }

    static void printMenu() {
        System.out.println("\n====== SPORTS CLUB MANAGEMENT SYSTEM ======");
        System.out.println(" 1  Show all activities");
        System.out.println(" 2  Sort activities by fee (Comparable)");
        System.out.println(" 3  Sort activities by monthly revenue (Comparator)");
        System.out.println(" 4  Compare category revenue");
        System.out.println(" 5  Enroll a member in an activity");
        System.out.println(" 6  Reserve a schedule and pay");
        System.out.println(" 7  Show free schedules of a ground");
        System.out.println(" 8  Admin: view everything");
        System.out.println(" 9  Admin: pay a coach");
        System.out.println("10  Admin: club report");
        System.out.println("11  Run the automatic exceptions demo");
        System.out.println("12  Cancel a reservation");
        System.out.println(" 0  Exit");
    }

    // ---------- input helpers ----------
    static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // ---------- finders ----------
    static Member findMember(ClubManager cm, int id) {
        for (Member m : cm.getMembers()) if (m.getPersonId() == id) return m;
        return null;
    }

    static Coach findCoach(ClubManager cm, int id) {
        for (Coach c : cm.getCoaches()) if (c.getPersonId() == id) return c;
        return null;
    }

    static SportActivity findActivity(ClubManager cm, int id) {
        for (SportActivity a : cm.getActivities()) if (a.getActivityId() == id) return a;
        return null;
    }

    static Schedule findSchedule(ClubManager cm, int id) {
        for (Schedule s : cm.getSchedules()) if (s.getScheduleId() == id) return s;
        return null;
    }

    static PlayGround findGround(ClubManager cm, int id) {
        for (PlayGround g : cm.getGrounds()) if (g.getGroundId() == id) return g;
        return null;
    }

    // ---------- sample data ----------
    static void seed(ClubManager cm) throws ClubException {
        Coach ahmed = new Coach(1, "Ahmed Hassan", "ahmed@club.com", "Football", 200);
        Coach zico = new Coach(1, "Zico Ibrahim", "zico@club.com", "Basketball", 120);
        Coach sara = new Coach(2, "Sara Ali", "sara@club.com", "Swimming", 180);
        Coach omar = new Coach(3, "Omar Khaled", "omar@club.com", "Tennis", 150);
        cm.addCoach(ahmed);
        cm.addCoach(zico);
        cm.addCoach(sara);
        cm.addCoach(omar);

        LocalDate reg = LocalDate.now().plusDays(30);
        // Basketball has maxMembers = 1 on purpose, so the "team is full" message is easy to see
        cm.addActivity(new Football(101, "Football Team", 300, 22, ahmed, reg, 11, 1, 8 ,50));
        cm.addActivity(new Tennis(103, "Tennis", 400, 10, omar, reg, 1, true, 100));

        cm.addMember(new SportsMember(203, "Laila Nabil", "laila@mail.com"));
        cm.addMember(new Member(203, "Mariam Labib", "mariam@mail.com"));
        cm.addMember(new SportsMember(204, "Karim Zaki", "karim@mail.com"));

        PlayGround stadium = new PlayGround(301, "Main Stadium", "Football", "North Wing", false, 500);
        PlayGround tennisCourt = new PlayGround(302, "Tennis Court", "Tennis", "East Wing", false, 4);
        cm.addPlayGround(stadium);
        cm.addPlayGround(tennisCourt);

        LocalDate d1 = LocalDate.now().plusDays(3);
        LocalDate d2 = LocalDate.now().plusDays(4);
        cm.addSchedule(new Schedule(401, new TimeSlot(d1, LocalTime.of(17, 0), LocalTime.of(19, 0)),
                findActivity(cm, 101), ahmed, stadium));
        cm.addSchedule(new Schedule(404, new TimeSlot(d1, LocalTime.of(10, 0), LocalTime.of(12, 0)),
                findActivity(cm, 103), omar, tennisCourt));
    }

    // ---------- shows the four custom exceptions ----------
    static void runExceptionDemo(ClubManager cm) {
        Member mona = findMember(cm, 201);
        Member youssef = findMember(cm, 202);
        SportActivity basketball = findActivity(cm, 102);
        Schedule basketSlot = findSchedule(cm, 403);

        System.out.println("\n--- 1) Activity is full ---");
        try {
            mona.enrollActivity(basketball);
            youssef.enrollActivity(basketball);          // maxMembers is 1 -> exception
        } catch (ClubException e) {
            cm.handleError(e);
        }

        System.out.println("--- 2) Wrong payment ---");
        try {
            Schedule s = findSchedule(cm, 401);
            Reservation r = new Reservation(reservationCounter++, mona, s.getActivity(), s, s.getGround());
            r.confirmReservation(new Payment(paymentCounter++, mona, s.getActivity(), 1));
        } catch (ClubException e) {
            cm.handleError(e);
        }

        System.out.println("--- 3) Ground not available (basketball session holds 1 reservation) ---");
        try {
            Reservation r1 = new Reservation(reservationCounter++, mona, basketball, basketSlot, basketSlot.getGround());
            Payment p1 = new Payment(paymentCounter++, mona, basketball, basketball.getFee());
            r1.confirmReservation(p1);
            cm.makeReservation(r1);
            cm.processPayment(p1);
            System.out.println("First booking OK: " + r1);

            Reservation r2 = new Reservation(reservationCounter++, youssef, basketball, basketSlot, basketSlot.getGround());
            Payment p2 = new Payment(paymentCounter++, youssef, basketball, basketball.getFee());
            r2.confirmReservation(p2);                   // session is full -> exception
        } catch (ClubException e) {
            cm.handleError(e);
        }

        System.out.println("--- 4) Coach schedule conflict ---");
        try {
            Coach ahmed = findCoach(cm, 1);
            LocalDate d1 = LocalDate.now().plusDays(1);
            cm.addSchedule(new Schedule(499, new TimeSlot(d1, LocalTime.of(18, 0), LocalTime.of(20, 0)),
                    findActivity(cm, 102), ahmed, findGround(cm, 304)));   // overlaps schedule 401
        } catch (ClubException e) {
            cm.handleError(e);
        }
    }
}