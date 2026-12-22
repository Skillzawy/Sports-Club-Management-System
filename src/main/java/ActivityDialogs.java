import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ActivityDialogs {

    private static final List<String> TYPES = List.of("Football", "Basketball", "Tennis", "Swimming");

    private ActivityDialogs() {
    }

    public static void add(AppContext ctx) {
        ClubManager cm = ctx.cm;
        
        ComboBox<String> type = Ui.combo(TYPES, s -> s);
        type.getSelectionModel().selectFirst();
        TextField id = Ui.field("Activity ID");
        id.setText(String.valueOf(Ui.nextId(cm.getActivities(), SportActivity::getActivityId)));
        TextField title = Ui.field("Title");
        TextField fee = Ui.field("Fee per member");
        Spinner<Integer> max = Ui.intSpinner(1, 1000, 20);
        
        ComboBox<String> coachMode = Ui.combo(List.of("With Coach", "Without Coach"), s -> s);
        coachMode.getSelectionModel().selectFirst();
        ComboBox<Coach> coach = Ui.combo(cm.getCoaches(), c -> c.getName());
        coach.getSelectionModel().selectFirst();
        coach.disableProperty().bind(coachMode.valueProperty().isEqualTo("Without Coach"));
        DatePicker reg = Ui.datePicker(LocalDate.now().plusDays(30));

        Spinner<Integer> teamSize = Ui.intSpinner(1, 50, 11);
        Spinner<Integer> fieldNo = Ui.intSpinner(1, 99, 1);
        Spinner<Integer> matches = Ui.intSpinner(1, 60, 8);
        Spinner<Integer> courtNo = Ui.intSpinner(1, 99, 1);
        CheckBox equipment = new CheckBox("Equipment provided");
        TextField extra = Ui.field("0");
        extra.setText("0");

        FormDialog form = new FormDialog("Add Activity", "Add");
        form.row("Sport", type);
        form.row("Activity ID", id);
        form.row("Title", title);
        form.row("Fee", fee);
        form.row("Max members", max);
        form.row("Coach requirement", coachMode);
        form.row("Coach", coach);
        form.row("Next registration", reg);
        Label l1 = form.row("Team size", teamSize);
        Label l2 = form.row("Field number", fieldNo);
        Label l3 = form.row("Matches per month", matches);
        Label l4 = form.row("Court / lane number", courtNo);
        Label l5 = form.row("Equipment", equipment);
        Label extraLabel = form.row("Extra fee", extra);

        Runnable toggle = () -> {
            String t = type.getValue();
            boolean team = "Football".equals(t) || "Basketball".equals(t);
            Ui.show(team, l1, teamSize, l2, fieldNo, l3, matches);
            Ui.show(!team, l4, courtNo, l5, equipment);
            extraLabel.setText(switch (t) {
                case "Football" -> "Pitch entry fee";
                case "Basketball" -> "Court entry fee";
                case "Tennis" -> "Court rent fee";
                default -> "Lane rent fee";
            });
            form.fit();
        };
        type.valueProperty().addListener((o, a, b) -> toggle.run());
        toggle.run();

        boolean ok = form.show(() -> {
            int idValue = Ui.intOf(id, "Activity ID");
            if (idValue <= 0) {
                throw new ClubException("Activity ID must be a positive number.");
            }
            if (Ui.idExists(cm.getActivities(), SportActivity::getActivityId, idValue)) {
                throw new ClubException("An activity with ID " + idValue + " already exists.");
            }
            String titleValue = Ui.required(title, "Title");
            double feeValue = Ui.moneyOf(fee, "Fee");
            if (feeValue <= 0) {
                throw new ClubException("Fee must be greater than zero.");
            }
            int maxValue = Ui.intOf(max, "Max members", 1, 1000);
            
            boolean needsCoach = "With Coach".equals(coachMode.getValue());
            Coach c = needsCoach ? Ui.selected(coach, "coach") : null;
            String t = type.getValue(); // The sport they are trying to assign this coach to

            if (c != null) {
                for (SportActivity existing : cm.getActivities()) {
                    // If coach is already assigned to a DIFFERENT sport activity (activities without a coach are skipped)
                    if (existing.getCoach() != null && existing.getCoach().equals(c)
                            && !existing.getClass().getSimpleName().equals(t)) {
                        throw new ClubException("Coach " + c.getName() + " is already assigned to "
                            + existing.getClass().getSimpleName() + " and cannot train " + t + ".");
                    }
                }
            }
            LocalDate d = Ui.dateOf(reg, "the next registration date");
            double extraValue = Ui.moneyOf(extra, extraLabel.getText());

            SportActivity a;
            if ("Football".equals(t) || "Basketball".equals(t)) {
                int ts = Ui.intOf(teamSize, "Team size", 1, 50);
                int fn = Ui.intOf(fieldNo, "Field number", 1, 99);
                int mp = Ui.intOf(matches, "Matches per month", 1, 60);
                a = "Football".equals(t)
                        ? new Football(idValue, titleValue, feeValue, maxValue, c, d, ts, fn, mp, extraValue)
                        : new Basketball(idValue, titleValue, feeValue, maxValue, c, d, ts, fn, mp, extraValue);
            } else {
                int cn = Ui.intOf(courtNo, "Court / lane number", 1, 99);
                a = "Tennis".equals(t)
                        ? new Tennis(idValue, titleValue, feeValue, maxValue, c, d, cn, equipment.isSelected(), extraValue)
                        : new Swimming(idValue, titleValue, feeValue, maxValue, c, d, cn, equipment.isSelected(), extraValue);
            }
            cm.addActivity(a);
        });
        if (ok) {
            ctx.changed();
            Ui.info("Activity \"" + title.getText().trim() + "\" was added.");
        }
    }

    public static void edit(AppContext ctx, SportActivity a) {
        ClubManager cm = ctx.cm;
        TextField id = Ui.field("");
        id.setText(String.valueOf(a.getActivityId()));
        id.setDisable(true);
        TextField title = Ui.field("Title");
        title.setText(a.getTitle());
        TextField fee = Ui.field("Fee");
        fee.setText(Ui.money(a.getFee()));
        Spinner<Integer> max = Ui.intSpinner(1, 1000, a.getMaxMembers());
                
        ComboBox<String> coachMode = Ui.combo(List.of("With Coach", "Without Coach"), s -> s);
        coachMode.setValue(a.requiresCoach() ? "With Coach" : "Without Coach");
        ComboBox<Coach> coach = Ui.combo(cm.getCoaches(), c -> c.getName());
        coach.setValue(a.getCoach());
        coach.disableProperty().bind(coachMode.valueProperty().isEqualTo("Without Coach"));
        DatePicker reg = Ui.datePicker(a.getNextRegistrationDate());

        FormDialog form = new FormDialog("Edit Activity", "Save");
        form.row("Activity ID", id);
        form.row("Sport", Ui.text(a.getClass().getSimpleName()));
        form.row("Title", title);
        form.row("Fee", fee);
        form.row("Max members", max);
        form.row("Coach requirement", coachMode);
        form.row("Coach", coach);
        form.row("Next registration", reg);

        boolean ok = form.show(() -> {
            String titleValue = Ui.required(title, "Title");
            double feeValue = Ui.moneyOf(fee, "Fee");
            if (feeValue <= 0) {
                throw new ClubException("Fee must be greater than zero.");
            }
            int maxValue = Ui.intOf(max, "Max members", 1, 1000);
            if (maxValue < a.getEnrolledCount()) {
                throw new ClubException("Max members cannot be lower than the current enrolment ("
                        + a.getEnrolledCount() + ").");
            }
            for (Schedule s : cm.schedulesOf(a)) {
                if (s.getReservedCount() > maxValue) {
                    throw new ClubException("Schedule #" + s.getScheduleId() + " already has "
                            + s.getReservedCount() + " reservations, which is more than " + maxValue + ".");
                }
            }
            boolean needsCoach = "With Coach".equals(coachMode.getValue());
            Coach c = needsCoach ? Ui.selected(coach, "coach") : null;
            LocalDate d = Ui.dateOf(reg, "the next registration date");
            // validated first: if upcoming schedules conflict with the new setting, nothing below is changed
            cm.changeCoachRequirement(a, needsCoach, c);
            a.setTitle(titleValue);
            a.setFee(feeValue);
            a.setMaxMembers(maxValue);
            a.setNextRegistrationDate(d);
        });
        if (ok) {
            ctx.changed();
            Ui.info("Activity \"" + a.getTitle() + "\" was updated.");
        }
    }

    public static void delete(AppContext ctx, SportActivity a) {
        ClubManager cm = ctx.cm;
        String message = "Delete activity \"" + a.getTitle() + "\"?\n\n"
                + "- " + cm.schedulesOf(a).size() + " schedule(s) will be removed.\n"
                + "- " + cm.reservationsOf(a).size() + " reservation(s) will be cancelled and removed.\n"
                + "- " + a.getEnrolledCount() + " member enrolment(s) will be removed.\n"
                + "- Payment records are kept for accounting.";
        if (Ui.confirm("Delete Activity", message)) {
            cm.removeActivity(a);
            ctx.changed();
            Ui.info("Activity \"" + a.getTitle() + "\" was deleted.");
        }
    }

        public static void register(AppContext ctx, SportActivity preselected) {
        ClubManager cm = ctx.cm;
        if (cm.getActivities().isEmpty() || cm.getMembers().isEmpty()) {
            Ui.warn("You need at least one activity and one member to register.");
            return;
        }
        ComboBox<SportActivity> activity = Ui.combo(cm.getActivities(),
                a -> a.getTitle() + "  (" + a.getEnrolledCount() + "/" + a.getMaxMembers() + ")");
        ComboBox<Member> member = Ui.<Member>combo(new ArrayList<>(),
                m -> m.getName() + " (#" + m.getPersonId() + ")");
        ComboBox<Schedule> session = Ui.<Schedule>combo(new ArrayList<>(),
                s -> s.getTimeSlot() + " | " + s.getCoachName() + " | " + s.getGround().getName()
                        + " (" + s.getReservedCount() + "/" + s.getCapacity() + ")");
        Label info = Ui.text("Choose an activity to see who can be registered.");

        activity.valueProperty().addListener((o, x, a) -> {
            member.getItems().clear();
            session.getItems().clear();
            if (a == null) {
                return;
            }
            for (Member m : cm.getMembers()) {
                if (m.canJoin(a) && !m.getEnrolledActivities().contains(a)) {
                    member.getItems().add(m);
                }
            }
            for (Schedule s : cm.getSchedules()) {
                if (s.getActivity() == a && !s.isFull()
                        && !s.getTimeSlot().getDate().isBefore(java.time.LocalDate.now())) {
                    session.getItems().add(s);
                }
            }
            info.setText(!a.hasAvailableSpot()
                    ? "FULL. New registration opens on " + a.getNextRegistrationDate() + "."
                    : session.getItems().isEmpty()
                        ? "No open session for this activity. Create a schedule first."
                        : (a.getMaxMembers() - a.getEnrolledCount()) + " spot(s) available. "
                            + member.getItems().size() + " eligible member(s), "
                            + session.getItems().size() + " open session(s).");
        });
        if (preselected != null) {
            activity.setValue(preselected);
        }

        FormDialog form = new FormDialog("Register Member", "Register");
        form.row("Activity", activity);
        form.row("Member", member);
        form.row("Session", session);
        form.row("Availability", info);

        boolean ok = form.show(() -> {
            SportActivity a = Ui.selected(activity, "activity");
            Member m = Ui.selected(member, "member");
            Schedule s = Ui.selected(session, "session");
            m.checkCanJoin(a);
            if (m.getEnrolledActivities().contains(a)) {
                throw new ClubException(m.getName() + " is already registered in " + a.getTitle() + ".");
            }
            // one step: PAID payment of the activity fee + CONFIRMED reservation
            // + session count +1 + activity count +1. Nothing is saved if any check fails.
            cm.bookSession(m, s, a.getFee());
        });
        if (ok) {
            ctx.changed();
            Ui.info("Registration completed.");
        }
    }

    public static void unregister(AppContext ctx, SportActivity preselected) {
        ClubManager cm = ctx.cm;
        List<SportActivity> withMembers = new ArrayList<>();
        for (SportActivity a : cm.getActivities()) {
            for (Member m : cm.getMembers()) {
                if (m.getEnrolledActivities().contains(a)) {
                    withMembers.add(a);
                    break;
                }
            }
        }
        if (withMembers.isEmpty()) {
            Ui.warn("No member is registered in any activity.");
            return;
        }
        ComboBox<SportActivity> activity = Ui.combo(withMembers,
                a -> a.getTitle() + "  (" + a.getEnrolledCount() + "/" + a.getMaxMembers() + ")");
        ComboBox<Member> member = Ui.<Member>combo(new ArrayList<>(),
                m -> m.getName() + " (#" + m.getPersonId() + ")");
        activity.valueProperty().addListener((o, x, a) -> {
            member.getItems().clear();
            if (a != null) {
                for (Member m : cm.getMembers()) {
                    if (m.getEnrolledActivities().contains(a)) {
                        member.getItems().add(m);
                    }
                }
            }
        });
        if (preselected != null && withMembers.contains(preselected)) {
            activity.setValue(preselected);
        }

        FormDialog form = new FormDialog("Unregister Member", "Unregister");
        form.row("Activity", activity);
        form.row("Member", member);
        boolean ok = form.show(() -> {
            SportActivity a = Ui.selected(activity, "activity");
            Member m = Ui.selected(member, "member");
            m.unenrollActivity(a);
        });
        if (ok) {
            ctx.changed();
            Ui.info("The member was unregistered.");
        }
    }
}