import java.time.LocalDate;

public class Reservation {
    private int reservationId;
    private Member member;
    private SportActivity activity;
    private Schedule schedule;
    private PlayGround ground;
    private Payment payment;
    private LocalDate reservationDate;
    private String status;     // PENDING / CONFIRMED / CANCELLED

    public Reservation(int id, Member member, SportActivity activity,
                       Schedule schedule, PlayGround ground) {
        this.reservationId = id;
        this.member = member;
        this.activity = activity;
        this.schedule = schedule;
        this.ground = ground;
        this.reservationDate = LocalDate.now();
        this.status = "PENDING";
    }

    public Member getMember() { return member; }

    public boolean isConfirmed() { return status.equals("CONFIRMED"); }

    
    // 1) the ground must be free 
    // 2) the payment must be correct
    // 3) then the session is booked
    public boolean confirmReservation(Payment p) throws ClubException {
        if (isConfirmed()) return false;
        
                // 0) a regular member cannot book a session with a coach
        member.checkCanBook(schedule);     // may throw ClubException (regular member + coached session)
           
        if (checkGroundOverlap()) {
            throw new GroundNotAvailableException(ground.getName(), ground.getFreeSchedules());
        }
                // checked first, so nothing is paid or booked when the activity is full
        if (!member.getEnrolledActivities().contains(activity) && !activity.hasAvailableSpot()) {
            throw new ActivityFullException(activity.getTitle(), activity.getNextRegistrationDate());
        }
        p.validate();                      // may throw InvalidPaymentException
        ground.bookGround(schedule);       // may throw GroundNotAvailableException
        p.markPaid();
        payment = p;
        status = "CONFIRMED";
        member.registerPaidActivity(activity);   // only after a successful payment
        return true;
    }

    public boolean cancelReservation() {
        if (status.equals("CANCELLED")) return false;
        if (isConfirmed()) {
            schedule.releaseSlot();
            releaseGround();
        }
        status = "CANCELLED";
        return true;
    }

    // true when the ground cannot take this booking
    public boolean checkGroundOverlap() {
        return ground.hasConflict(schedule.getTimeSlot());
    }

    public boolean allocateGround() { return ground.allocate(); }

    public void releaseGround() { ground.release(); }

    @Override
    public String toString() {
        return "Reservation #" + reservationId + " | " + member.getName() + " | "
                + activity.getTitle() + " | " + schedule.getTimeSlot() + " | " + ground.getName()
                + " | " + reservationDate + " | " + status;
    }
    public int getReservationId() { return reservationId; }

    public SportActivity getActivity() { return activity; }

    public Schedule getSchedule() { return schedule; }

    public PlayGround getGround() { return ground; }

    public Payment getPayment() { return payment; }

    public LocalDate getReservationDate() { return reservationDate; }

    public String getStatus() { return status; }

    public boolean isCancelled() { return status.equals("CANCELLED"); }
}
