import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.util.List;

public final class ReservationDialogs {

    private ReservationDialogs() {
    }

    public static String label(Reservation r) {
        return "#" + r.getReservationId() + " | " + r.getMember().getName() + " | "
                + r.getActivity().getTitle() + " | " + r.getSchedule().getTimeSlot() + " | " + r.getStatus();
    }

    public static void create(AppContext ctx) {
        ClubManager cm = ctx.cm;
        if (cm.getMembers().isEmpty() || cm.getSchedules().isEmpty()) {
            Ui.warn("You need at least one member and one schedule to create a reservation.");
            return;
        }
        ComboBox<Member> member = Ui.combo(cm.getMembers(), m -> m.getName() + " (#" + m.getPersonId() + ")");
        ComboBox<SportActivity> activity = Ui.<SportActivity>combo(new ArrayList<>(),
                a -> a.getTitle() + " (#" + a.getActivityId() + ")");
        ComboBox<Schedule> schedule = Ui.<Schedule>combo(new ArrayList<>(),
                s -> s.getTimeSlot() + "   (" + s.getReservedCount() + "/" + s.getCapacity() + " booked)   ["
                        + (s.hasCoach() ? "coach: " + s.getCoachName() : "no coach") + "]");
        Label ground = Ui.text("-");
        Label details = Ui.text("Choose a member to see the sessions available to them.");
        
        
        member.valueProperty().addListener((o, x, m) -> {
            activity.setValue(null);
            activity.getItems().clear();
            if (m == null) {
                details.setText("Choose a member to see the sessions available to them.");
                return;
            }
            List<SportActivity> open = new ArrayList<>();
            for (SportActivity a : cm.getActivities()) {
                if (!cm.bookableSchedules(m, a).isEmpty()) {
                    open.add(a);
                }
            }
            activity.getItems().addAll(open);
            details.setText(open.isEmpty()
                    ? "No session is available for " + m.getName() + " (" + m.getMembershipType() + ")."
                    : open.size() + " activity(ies) available for " + m.getName() + " (" + m.getMembershipType() + ").");
        });
        
        
        activity.valueProperty().addListener((o, x, a) -> {
            schedule.setValue(null);
            schedule.getItems().clear();
            Member m = member.getValue();
            if (a == null || m == null) { return; }
            
            List<Schedule> open = cm.bookableSchedules(m, a);
            open.sort(Ui.BY_TIME);
            schedule.getItems().addAll(open);
            details.setText(open.isEmpty() ? "No upcoming free session for this activity." : open.size() + " free session(s).");
        });
        schedule.valueProperty().addListener((o, x, s) -> {
            if (s == null) {
                ground.setText("-");
                return;
            }
            ground.setText(s.getGround().getName() + (s.getGround().isIndoor() ? " (indoor)" : " (outdoor)"));
            details.setText("Fee: " + Ui.money(s.getActivity().getFee()) + "  |  Coach: " + s.getCoachName()
                    + "  |  Free spots: " + (s.getCapacity() - s.getReservedCount()));
        });

        FormDialog form = new FormDialog("New Reservation", "Create");
        form.row("Member", member);
        form.row("Activity", activity);
        form.row("Schedule", schedule);
        form.row("Ground", ground);
        form.row("Booking details", details);

        Reservation[] created = new Reservation[1];
        boolean ok = form.show(() -> {
            Member m = Ui.selected(member, "member");
            Ui.selected(activity, "activity");
            Schedule s = Ui.selected(schedule, "schedule");
            created[0] = cm.createReservation(m, s);
        });
        if (ok) {
            Ui.info("Reservation #" + created[0].getReservationId() + " was created (PENDING).\n"
                    + "Use Confirm Reservation to pay and secure the session.");
        }
    }

    public static void confirm(AppContext ctx, Reservation r) {
        if (r.isCancelled()) {
            Ui.warn("A cancelled reservation cannot be confirmed. Create a new reservation instead.");
            return;
        }
        if (r.isConfirmed()) {
            Ui.info("This reservation is already confirmed.");
            return;
        }
        TextField amount = Ui.field("Amount");
        amount.setText(Ui.money(r.getActivity().getFee()));

        FormDialog form = new FormDialog("Confirm Reservation", "Pay and Confirm");
        form.row("Reservation", Ui.text(label(r)));
        form.row("Activity fee", Ui.text(Ui.money(r.getActivity().getFee())));
        form.row("Amount to pay", amount);

        Payment[] paid = new Payment[1];
        boolean ok = form.show(() -> {
            double value = Ui.moneyOf(amount, "Amount");
            Ui.checkFee(value, r.getActivity());
            paid[0] = ctx.cm.confirmReservation(r, value);
        });
        if (ok) {
            Ui.showText("Reservation confirmed", ConsoleCapture.text(paid[0]::displayReceipt));
        }
    }

    public static void cancel(AppContext ctx, Reservation r) {
        if (r.isCancelled()) {
            Ui.info("This reservation is already cancelled.");
            return;
        }
        String note = r.isConfirmed() ? "\n\nThe session spot will be released. The payment record is kept." : "";
        if (Ui.confirm("Cancel Reservation", "Cancel this reservation?\n" + label(r) + note)) {
            r.cancelReservation();
            Ui.info("The reservation was cancelled.");
        }
    }

    public static void delete(AppContext ctx, Reservation r) {
        String note = r.isCancelled() ? "" : "\n\nIt is not cancelled yet, so it will be cancelled first (the session spot is released).";
        if (Ui.confirm("Delete Reservation", "Delete this reservation permanently?\n" + label(r) + note)) {
            ctx.cm.removeReservation(r);
            Ui.info("The reservation was deleted.");
        }
    }

    public static void details(AppContext ctx, Reservation r) {
        FormDialog.details("Reservation Details", new String[][]{
            {"Reservation ID", String.valueOf(r.getReservationId())},
            {"Member", r.getMember().getName() + " (#" + r.getMember().getPersonId() + ")"},
            {"Activity", r.getActivity().getTitle()},
            {"Session", r.getSchedule().getTimeSlot().toString()},
            {"Ground", r.getGround().getName()},
            {"Reservation date", String.valueOf(r.getReservationDate())},
            {"Status", r.getStatus()},
            {"Payment", r.getPayment() == null ? "(none yet)" : r.getPayment().toString()}
        });
    }
}