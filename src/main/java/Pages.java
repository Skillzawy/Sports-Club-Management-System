/** Builds the table pages and connects their buttons to the dialogs. */
public final class Pages {

    private Pages() {
    }

    private static String money(double value) {
        return String.format("%.2f", value);
    }

    public static TablePage<Member> members(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<Member> page = new TablePage<>("Members", cm::getMembers);
        page.column("ID", m -> String.valueOf(m.getPersonId()))
                .column("Name", m -> m.getName())
                .column("Email", m -> m.getEmail())
                .column("Plan", m -> m.getMembershipType())
                .column("Activities", m -> String.valueOf(m.getEnrolledActivities().size()))
                .column("Pending reservations", m -> String.valueOf(
        cm.reservationsOf(m).stream().filter(r -> !r.isConfirmed() && !r.isCancelled()).count()));        page.setAfterAction(ctx::changed);
        page.addAction("Add Member", "primary-button", () -> MemberDialogs.add(ctx));
        page.addSelectedAction("Edit Member", "primary-button", m -> MemberDialogs.edit(ctx, m));
        page.addSelectedAction("Delete Member", "danger-button", m -> MemberDialogs.delete(ctx, m));
        page.addSelectedAction("View Details", "secondary-button", m -> MemberDialogs.details(ctx, m));
        return page;
    }

    public static TablePage<SportActivity> activities(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<SportActivity> page = new TablePage<>("Activities", cm::getActivities);
        page.column("ID", a -> String.valueOf(a.getActivityId()))
                .column("Title", a -> a.getTitle())
                .column("Sport", a -> a.getClass().getSimpleName())
                .column("Coach requirement", a -> a.requiresCoach() ? "With Coach" : "Without Coach")
                .column("Coach", a -> a.getCoachName())
                .column("Monthly Payment", a -> money(a.getFee()))
                .column("Members", a -> a.getEnrolledCount() + " / " + a.getMaxMembers())
                .column("Next registration", a -> String.valueOf(a.getNextRegistrationDate()))
                .column("Expected Revenue / Month", a -> money(a.calculateMonthlyRevenue()));
        page.setAfterAction(ctx::changed);
        page.addAction("Add Activity", "primary-button", () -> ActivityDialogs.add(ctx));
        page.addSelectedAction("Edit Activity", "primary-button", a -> ActivityDialogs.edit(ctx, a));
        page.addSelectedAction("Delete Activity", "danger-button", a -> ActivityDialogs.delete(ctx, a));
        page.addAction("Register Member", "primary-button", () -> {
            ActivityDialogs.register(ctx, page.getSelected());
            ctx.changed(); 
        });
        page.addAction("Unregister Member", "secondary-button", () -> {
            ActivityDialogs.unregister(ctx, page.getSelected());
            ctx.changed();
        });
        page.addAction("Sort by Fee", "secondary-button", cm::sortActivities);
        page.addAction("Sort by Revenue", "secondary-button", cm::sortActivitiesByRevenue);
        return page;
    }

    public static TablePage<Coach> coaches(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<Coach> page = new TablePage<>("Coaches", cm::getCoaches);
        page.column("ID", c -> String.valueOf(c.getPersonId()))
                .column("Name", c -> c.getName())
                .column("Email", c -> c.getEmail())
                .column("Specialty", c -> c.getSpecialty())
                .column("Hourly rate", c -> money(c.getHourlyRate()))
                .column("Sessions", c -> String.valueOf(c.getWorkSchedule().getSessions().size()))
                .column("Total paid", c -> money(c.getTotalPaid()));
        page.setAfterAction(ctx::changed);
        page.addAction("Add Coach", "primary-button", () -> CoachDialogs.add(ctx));
        page.addSelectedAction("Edit Coach", "primary-button", c -> CoachDialogs.edit(ctx, c));
        page.addSelectedAction("Delete Coach", "danger-button", c -> CoachDialogs.delete(ctx, c));
        page.addSelectedAction("View Sessions", "secondary-button", c -> CoachDialogs.sessions(ctx, c));
        page.addAction("Pay Salary", "primary-button", () -> CoachDialogs.paySalary(ctx, page.getSelected()));
        return page;
    }

    public static TablePage<PlayGround> grounds(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<PlayGround> page = new TablePage<>("Grounds", cm::getGrounds);
        page.column("ID", g -> String.valueOf(g.getGroundId()))
                .column("Name", g -> g.getName())
                .column("Setting", g -> g.isIndoor() ? "Indoor" : "Outdoor")
                .column("Capacity", g -> String.valueOf(g.getMaxCapacity()))
                .column("Free sessions", g -> String.valueOf(g.getFreeSchedules().size()))
                .column("Status", g -> g.checkAvailability() ? "Available" : "Occupied")
                .column("Details", g -> g.toString());
        page.setAfterAction(ctx::changed);
        page.addAction("Add Ground", "primary-button", () -> GroundDialogs.add(ctx));
        page.addSelectedAction("Edit Ground", "primary-button", g -> GroundDialogs.edit(ctx, g));
        page.addSelectedAction("Delete Ground", "danger-button", g -> GroundDialogs.delete(ctx, g));
        page.addAction("Book Ground", "primary-button", () -> GroundDialogs.book(ctx, page.getSelected()));
        page.addAction("Cancel Booking", "secondary-button", () -> GroundDialogs.cancelBooking(ctx, page.getSelected()));
        page.addSelectedAction("View Availability", "secondary-button", g -> GroundDialogs.availability(ctx, g));
        return page;
    }

    public static TablePage<Schedule> schedules(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<Schedule> page = new TablePage<>("Schedules", cm::getSchedules);
        page.column("ID", s -> String.valueOf(s.getScheduleId()))
                .column("Activity", s -> s.getActivity().getTitle())
                .column("Date", s -> String.valueOf(s.getTimeSlot().getDate()))
                .column("Time", s -> s.getTimeSlot().getStartTime() + " - " + s.getTimeSlot().getEndTime())
                .column("Coach", s -> s.getCoachName())
                .column("Ground", s -> s.getGround().getName())
                .column("Booked", s -> s.getReservedCount() + " / " + s.getCapacity())
                .column("Status", s -> s.isFull() ? "Full" : "Free");
        page.setAfterAction(ctx::changed);
        page.addAction("Add Schedule", "primary-button", () -> ScheduleDialogs.add(ctx));
        page.addSelectedAction("Edit Schedule", "primary-button", s -> ScheduleDialogs.edit(ctx, s));
        page.addSelectedAction("Delete Schedule", "danger-button", s -> ScheduleDialogs.delete(ctx, s));
        page.addSelectedAction("Assign Ground", "secondary-button", s -> ScheduleDialogs.assignGround(ctx, s));
        return page;
    }

    public static TablePage<Reservation> reservations(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<Reservation> page = new TablePage<>("Reservations", cm::getReservations);
        page.column("ID", r -> String.valueOf(r.getReservationId()))
                .column("Member", r -> r.getMember().getName())
                .column("Activity", r -> r.getActivity().getTitle())
                .column("Session", r -> r.getSchedule().getTimeSlot().toString())
                .column("Ground", r -> r.getGround().getName())
                .column("Date", r -> String.valueOf(r.getReservationDate()))
                .column("Status", r -> r.getStatus());
        page.setAfterAction(ctx::changed);
        page.addAction("New Reservation", "primary-button", () -> ReservationDialogs.create(ctx));
        page.addSelectedAction("Confirm", "primary-button", r -> ReservationDialogs.confirm(ctx, r));
        page.addSelectedAction("Cancel", "secondary-button", r -> ReservationDialogs.cancel(ctx, r));
        page.addSelectedAction("Delete", "danger-button", r -> ReservationDialogs.delete(ctx, r));
        page.addSelectedAction("View Details", "secondary-button", r -> ReservationDialogs.details(ctx, r));
        return page;
    }

    public static TablePage<Payment> payments(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TablePage<Payment> page = new TablePage<>("Payments", cm::getPayments);
        page.column("ID", p -> String.valueOf(p.getId()))
                .column("Member", p -> p.getMember().getName())
                .column("Activity", p -> p.getActivity().getTitle())
                .column("Amount", p -> money(p.getAmount()))
                .column("Date", p -> String.valueOf(p.getPaymentDate()))
                .column("Status", p -> p.getStatus());
        page.setAfterAction(ctx::changed);
        page.addSelectedAction("View Receipt", "secondary-button", p -> PaymentDialogs.viewReceipt(p));
        page.addAction("Pay Coach Salary", "primary-button", () -> CoachDialogs.paySalary(ctx, null));
        return page;
    }
}