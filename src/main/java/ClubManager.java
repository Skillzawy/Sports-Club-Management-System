import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDate;

public class ClubManager {
    private ArrayList<Member> members = new ArrayList<>();
    private ArrayList<Coach> coaches = new ArrayList<>();
    private ArrayList<SportActivity> activities = new ArrayList<>();
    private ArrayList<Schedule> schedules = new ArrayList<>();
    private ArrayList<PlayGround> grounds = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();
    private ArrayList<Payment> payments = new ArrayList<>();

    // ---------- getters (used by ClubAdmin and Main) ----------
    public ArrayList<Member> getMembers() { return members; }
    public ArrayList<Coach> getCoaches() { return coaches; }
    public ArrayList<SportActivity> getActivities() { return activities; }
    public ArrayList<Schedule> getSchedules() { return schedules; }
    public ArrayList<PlayGround> getGrounds() { return grounds; }
    public ArrayList<Reservation> getReservations() { return reservations; }
    public ArrayList<Payment> getPayments() { return payments; }

    // ---------- adding ----------
    public void addMember(Member m) { members.add(m); }

    public void addCoach(Coach c) { coaches.add(c); }

    public void addActivity(SportActivity a) { activities.add(a); }

    public void addPlayGround(PlayGround g) { grounds.add(g); }

    public void addSchedule(Schedule s) throws ScheduleConflictException {
        
        if (s.getCoach() != null) {
            s.getCoach().assignSchedule(s);    // may throw ScheduleConflictException
        }
        s.getGround().addSchedule(s);
        schedules.add(s);
    }

    public void makeReservation(Reservation r) {
        reservations.add(r);
        r.getMember().makeReservation(r);
    }

    public void processPayment(Payment p) throws InvalidPaymentException {
        if (!p.isPaid()) {
            p.validate();                  // may throw InvalidPaymentException
            p.markPaid();
        }
        payments.add(p);
    }

    // ---------- grounds ----------
    public boolean checkGroundAvailability(int groundId) {
        for (PlayGround g : grounds) {
            if (g.getGroundId() == groundId) return g.checkAvailability();
        }
        return false;
    }

    public void showFreeSchedules(PlayGround g) {
        System.out.println("Free schedules of " + g.getName() + ":");
        ArrayList<Schedule> free = g.getFreeSchedules();
        if (free.isEmpty()) System.out.println("  (none)");
        for (Schedule s : free) System.out.println("  - " + s);
    }
    
    public ArrayList<Schedule> bookableSchedules(Member m, SportActivity a) {
    ArrayList<Schedule> list = new ArrayList<>();
    for (Schedule s : schedulesOf(a)) {
        if (!s.isFull() && !s.getTimeSlot().getDate().isBefore(LocalDate.now()) && m.canBook(s)) {
            list.add(s);
        }
    }
        return list;
    }

    // ---------- one place that prints every club error ----------
    public void handleError(ClubException e) {
        System.out.println("\n[!] " + e.getUserMessage() + "\n");
    }

    // ---------- generic sorting ----------
    public static <T extends Comparable<T>> void sort(ArrayList<T> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            int min = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).compareTo(list.get(min)) < 0) min = j;
            }
            T temp = list.get(i);
            list.set(i, list.get(min));
            list.set(min, temp);
        }
    }

    public static <T> void sort(ArrayList<T> list, Comparator<T> comparator) {
        for (int i = 0; i < list.size() - 1; i++) {
            int min = i;
            for (int j = i + 1; j < list.size(); j++) {
                if (comparator.compare(list.get(j), list.get(min)) < 0) min = j;
            }
            T temp = list.get(i);
            list.set(i, list.get(min));
            list.set(min, temp);
        }
    }

    public void sortActivities() {
        sort(activities);
    }

    public void sortActivitiesByRevenue() {
        sort(activities, new MonthlyRevenueComparator());
    }

    public void compareCategoryRevenue() {
        double team = 0, individual = 0;
        for (SportActivity a : activities) {
            if (a instanceof TeamSport) team += a.calculateMonthlyRevenue();
            else if (a instanceof IndividualSport) individual += a.calculateMonthlyRevenue();
        }
        System.out.printf("Team sports: %.2f | Individual sports: %.2f%n", team, individual);
        System.out.println("Highest revenue category: "
                + (team >= individual ? "Team sports" : "Individual sports"));
    }

    public void displayAllActivities() {
        for (SportActivity a : activities) a.displayInfo();
    }
    // =================== additions for the JavaFX GUI ===================

    // ---------- queries ----------
    public ArrayList<Reservation> reservationsOf(Member m) {
        ArrayList<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) if (r.getMember() == m) list.add(r);
        return list;
    }

    public ArrayList<Reservation> reservationsOf(Schedule s) {
        ArrayList<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) if (r.getSchedule() == s) list.add(r);
        return list;
    }

    public ArrayList<Reservation> reservationsOf(SportActivity a) {
        ArrayList<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) if (r.getActivity() == a) list.add(r);
        return list;
    }

    public ArrayList<Reservation> reservationsOf(PlayGround g) {
        ArrayList<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) if (r.getGround() == g) list.add(r);
        return list;
    }

    public ArrayList<Reservation> activeReservationsOf(Schedule s) {
        ArrayList<Reservation> list = new ArrayList<>();
        for (Reservation r : reservationsOf(s)) if (!r.isCancelled()) list.add(r);
        return list;
    }

    public ArrayList<Schedule> schedulesOf(SportActivity a) {
        ArrayList<Schedule> list = new ArrayList<>();
        for (Schedule s : schedules) if (s.getActivity() == a) list.add(s);
        return list;
    }

    public ArrayList<Schedule> schedulesOf(PlayGround g) {
        ArrayList<Schedule> list = new ArrayList<>();
        for (Schedule s : schedules) if (s.getGround() == g) list.add(s);
        return list;
    }

    public ArrayList<Schedule> schedulesOf(Coach c) {
        ArrayList<Schedule> list = new ArrayList<>();
        for (Schedule s : schedules) if (s.getCoach() == c) list.add(s);
        return list;
    }

    public int nextReservationId() {
        int max = 0;
        for (Reservation r : reservations) max = Math.max(max, r.getReservationId());
        return max + 1;
    }

    public int nextPaymentId() {
        int max = 0;
        for (Payment p : payments) max = Math.max(max, p.getId());
        return max + 1;
    }

    // ---------- reservations and payments ----------
    private void checkMemberCanBook(Member m, Schedule s) throws ClubException {
        m.checkCanBook(s);
        if (s.getTimeSlot().getDate().isBefore(LocalDate.now())) {
            throw new ClubException("This session is in the past and cannot be booked.");
        }
        for (Reservation r : reservationsOf(m)) {
            if (r.isCancelled()) continue;
            if (r.getSchedule() == s) {
                throw new ClubException(m.getName() + " already has a reservation for this session.");
            }
            if (r.getSchedule().getTimeSlot().overlaps(s.getTimeSlot())) {
                throw new ClubException(m.getName() + " already has a reservation that overlaps this time ("
                        + r.getSchedule().getTimeSlot() + ").");
            }
        }
    }

    /** Creates a PENDING reservation. It is confirmed later with confirmReservation. */
    public Reservation createReservation(Member m, Schedule s) throws ClubException {
        checkMemberCanBook(m, s);
        if (s.isFull()) {
            throw new GroundNotAvailableException(s.getGround().getName(), s.getGround().getFreeSchedules());
        }
        Reservation r = new Reservation(nextReservationId(), m, s.getActivity(), s, s.getGround());
        makeReservation(r);
        return r;
    }

    /** Pays and confirms a reservation (same order as the console version: ground, payment, booking). */
    public Payment confirmReservation(Reservation r, double amount) throws ClubException {
        if (r.isCancelled()) {
            throw new ClubException("A cancelled reservation cannot be confirmed. Create a new reservation instead.");
        }
        if (r.isConfirmed()) {
            throw new ClubException("This reservation is already confirmed.");
        }
        Payment p = new Payment(nextPaymentId(), r.getMember(), r.getActivity(), amount);
        r.confirmReservation(p);
        processPayment(p);
        return p;
    }

    /** Reservation + payment + confirmation in one step (used by Book Ground). */
    public Reservation bookSession(Member m, Schedule s, double amount) throws ClubException {
        checkMemberCanBook(m, s);
        
        Reservation r = new Reservation(nextReservationId(), m, s.getActivity(), s, s.getGround());
        Payment p = new Payment(nextPaymentId(), m, s.getActivity(), amount);
        
        r.confirmReservation(p);
        
        m.enrollActivity(s.getActivity());
        
        makeReservation(r);
        processPayment(p);
        return r;
    }

    // ---------- schedules ----------

    public void checkScheduleConflicts(Schedule ignore, Coach c, PlayGround g, TimeSlot slot) throws ClubException {
        if (c != null) {                   // no coach, nothing to check for a coach
            for (Schedule other : c.getWorkSchedule().getSessions()) {
                if (other != ignore && other.getTimeSlot().overlaps(slot)) {
                    throw new ScheduleConflictException(c, slot);
                }
            }
        }
        for (Schedule other : g.getSchedules()) {
            if (other != ignore && other.getTimeSlot().overlaps(slot)) {
                throw new ClubException("The ground \"" + g.getName() + "\" is already scheduled at this time ("
                        + other.getTimeSlot() + ").");
            }
        }
    }
    
        /** A coach may only be assigned to a schedule of his own sport. Used by create and update. */
    private void checkCoachSport(Coach c, SportActivity a) throws ClubException {
        if (c != null && !c.canCoach(a)) {
            throw new ClubException("Coach " + c.getName() + " specializes in " + c.getSpecialty()
                    + " and cannot be assigned to a " + a.getClass().getSimpleName() + " schedule.");
        }
    }

    /** The activity decides whether its schedules have a coach. Used by create and update. */
    private void checkCoachRequirement(Coach c, SportActivity a) throws ClubException {
        if (a.requiresCoach() && c == null) {
            throw new ClubException("\"" + a.getTitle() + "\" is a coach-led activity, so its schedule needs a coach.");
        }
        if (!a.requiresCoach() && c != null) {
            throw new ClubException("\"" + a.getTitle() + "\" is an activity without a coach, "
                    + "so no coach can be assigned to its schedule.");
        }
    }
    
    
     /** A ground may only be used for activities of its own sport. Used by create and update. */
    private void checkGroundSport(PlayGround g, SportActivity a) throws ClubException {
        if (g != null && !g.canHost(a)) {
            throw new ClubException("Ground \"" + g.getName() + "\" is a " + g.getType()
                    + " ground and cannot be used for a " + a.getClass().getSimpleName() + " schedule.");
        }
    }
    
    public void createSchedule(Schedule s) throws ClubException {
        checkCoachRequirement(s.getCoach(), s.getActivity());
        checkCoachSport(s.getCoach(), s.getActivity());
        checkGroundSport(s.getGround(), s.getActivity());
        checkScheduleConflicts(null, s.getCoach(), s.getGround(), s.getTimeSlot());
        addSchedule(s);
        s.getGround().release();      // a new free session means the ground is no longer fully booked
    }
    
    
    public void updateSchedule(Schedule s, SportActivity a, Coach c, PlayGround g, TimeSlot slot) throws ClubException {
        if (!activeReservationsOf(s).isEmpty()) {
            throw new ClubException("This schedule has active reservations. Cancel or delete them before changing it.");
        }
        // only checked when the coach or the activity changes, so untouched schedules (and "assign ground") keep working
        if (c != s.getCoach() || a != s.getActivity()) {
            checkCoachRequirement(c, a);
            checkCoachSport(c, a);
        }
        // only checked when the ground or the activity changes, so existing schedules that are
        // merely re-saved (or get a new coach) keep their current ground untouched
        if (g != s.getGround() || a != s.getActivity()) {
            checkGroundSport(g, a);
        }
        checkScheduleConflicts(s, c, g, slot);
        if (s.getCoach() != null) {
            s.getCoach().getWorkSchedule().getSessions().remove(s);
        }
        s.getGround().getSchedules().remove(s);
        s.update(slot, a, c, g);
        if (c != null) {
            c.assignSchedule(s);
        }
        g.addSchedule(s);
        g.release();
    }

    /** Changes an activity's coach requirement without touching existing data: upcoming sessions that would
     *  contradict the new setting block the change (past sessions are history and are left alone). */
    public void changeCoachRequirement(SportActivity a, boolean requiresCoach, Coach coach) throws ClubException {
        if (a.requiresCoach() != requiresCoach) {
            for (Schedule s : schedulesOf(a)) {
                if (s.getTimeSlot().getDate().isBefore(LocalDate.now())) continue;
                if (requiresCoach && s.getCoach() == null) {
                    throw new ClubException("Schedule #" + s.getScheduleId() + " of \"" + a.getTitle()
                            + "\" has no coach. Edit or delete it before making the activity coach-led.");
                }
                if (!requiresCoach && s.getCoach() != null) {
                    throw new ClubException("Schedule #" + s.getScheduleId() + " of \"" + a.getTitle()
                            + "\" still has coach " + s.getCoach().getName()
                            + ". Edit or delete it before removing the coach from the activity.");
                }
            }
        }
        a.setCoachRequirement(requiresCoach, coach);
    }
    
    // ---------- removing (no dangling references are left) ----------
    public void removeReservation(Reservation r) {
        r.cancelReservation();            // frees the session and the ground when it was confirmed
        reservations.remove(r);
        r.getMember().removeReservation(r);
    }

    public void removeMember(Member m) {
        for (Reservation r : reservationsOf(m)) removeReservation(r);       // reservationsOf returns a copy
        for (SportActivity a : new ArrayList<>(m.getEnrolledActivities())) m.unenrollActivity(a);
        members.remove(m);
    }

    public void removeSchedule(Schedule s) {
        for (Reservation r : reservationsOf(s)) removeReservation(r);
        if (s.getCoach() != null) {
            s.getCoach().getWorkSchedule().getSessions().remove(s);
        }
        s.getGround().getSchedules().remove(s);
        schedules.remove(s);
    }
    
    
    public void removeActivity(SportActivity a) {
        for (Schedule s : schedulesOf(a)) removeSchedule(s);
        for (Reservation r : reservationsOf(a)) removeReservation(r);
        for (Member m : members) m.getEnrolledActivities().remove(a);
        activities.remove(a);
    }

    public void removeGround(PlayGround g) {
        for (Schedule s : schedulesOf(g)) removeSchedule(s);
        grounds.remove(g);
    }

    public void removeCoach(Coach c) throws ClubException {
        for (SportActivity a : activities) {
            if (a.getCoach() == c) {
                throw new ClubException("Coach " + c.getName() + " still leads the activity \"" + a.getTitle()
                        + "\". Change that activity's coach first.");
            }
        }
        int sessions = schedulesOf(c).size();
        if (sessions > 0) {
            throw new ClubException("Coach " + c.getName() + " still has " + sessions
                    + " session(s). Assign them to another coach or delete them first.");
        }
        coaches.remove(c);
    }
   
}
