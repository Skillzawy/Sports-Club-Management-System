import java.time.LocalDate;
import java.util.ArrayList;

public class Member extends Person {
    private String membershipType;
    private ArrayList<Reservation> reservations = new ArrayList<>();
    private ArrayList<SportActivity> enrolledActivities = new ArrayList<>();
    public static final String SPORTS_PLAN = "Sports Member";
    
    public Member(int id, String name, String email) {
        this(id, name, email, "Regular Member"); 
    }
    //defines the type of member
    public Member(int id, String name, String email, String membershipType) {
        super(id, name, email);
        this.membershipType = membershipType;
    }

    public String getMembershipType() { return membershipType; }

    public void setMembershipType(String membershipType) { this.membershipType = membershipType; }

    public ArrayList<Reservation> getReservations() { return reservations; }

    public ArrayList<SportActivity> getEnrolledActivities() { return enrolledActivities; }


    
    
    
        public boolean isSportsMember() { return SPORTS_PLAN.equals(membershipType); }

    public boolean canJoin(SportActivity a) { return !a.requiresCoach() || isSportsMember(); }

    public void checkCanJoin(SportActivity a) throws ClubException {
        if (!canJoin(a)) {
            throw new ClubException(name + " (" + membershipType + ") cannot join \"" + a.getTitle()
                    + "\" because it is led by a coach. Only Sports Members can; "
                    + "please choose an activity without a coach.");
        }
    }

    public boolean canBook(Schedule s) { return canJoin(s.getActivity()); }

    public void checkCanBook(Schedule s) throws ClubException { checkCanJoin(s.getActivity()); }


        public void makeReservation(Reservation r) {
        reservations.add(r);
    }

    public void removeReservation(Reservation r) {
        reservations.remove(r);
    }
    
        public void enrollActivity(SportActivity a) throws ClubException {
        if (enrolledActivities.contains(a)) {
            System.out.println(name + " is already enrolled in " + a.getTitle());
            return;
        }
        checkCanJoin(a);
        a.enrollMember(this);          // checks capacity, then increases the activity's count by 1
        enrolledActivities.add(a);
        System.out.println(name + " enrolled in " + a.getTitle());
    }
        // called by Reservation after a payment is confirmed: the member becomes registered in the activity
    public void registerPaidActivity(SportActivity a) throws ClubException {
        if (enrolledActivities.contains(a)) return;   // a second session of the same activity is not counted again
        checkCanJoin(a);                              // a Regular Member is never auto-registered in a coach-led activity
        a.enrollMember(this);                         // increases the activity's count by 1 (throws if the activity is full)
        enrolledActivities.add(a);
    }
    
    public void unenrollActivity(SportActivity a) {
        if (enrolledActivities.remove(a)) {
            a.releaseSpot();
        }
    }

    @Override
    public void displayInfo() {
        System.out.println("Member #" + personId + " | " + name + " | " + email
                + " | " + membershipType
                + " | activities: " + enrolledActivities.size()
                + " | reservations: " + reservations.size());
    }
}