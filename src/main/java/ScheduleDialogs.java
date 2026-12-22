import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.CheckBox;
import java.time.LocalDate;
import java.time.LocalTime;

public final class ScheduleDialogs {

    private ScheduleDialogs() {
    }

    public static void add(AppContext ctx) {
        open(ctx, null);
    }

    public static void edit(AppContext ctx, Schedule s) {
        open(ctx, s);
    }

    private static void open(AppContext ctx, Schedule existing) {
        ClubManager cm = ctx.cm;
        
        if (cm.getActivities().isEmpty() || cm.getGrounds().isEmpty()) {
            Ui.warn("A schedule needs at least one activity and one ground.");
            return;
        }
        
        boolean edit = existing != null;

        TextField id = Ui.field("Schedule ID");
        id.setText(String.valueOf(edit ? existing.getScheduleId()
                : Ui.nextId(cm.getSchedules(), Schedule::getScheduleId)));
        id.setDisable(edit);
        ComboBox<SportActivity> activity = Ui.combo(cm.getActivities(),
                a -> a.getTitle() + " (#" + a.getActivityId() + ")");
        ComboBox<Coach> coach = Ui.combo(cm.getCoaches(), c -> c.getName());
        
        ComboBox<PlayGround> ground = Ui.combo(cm.getGrounds(), g -> g.getName() + " (#" + g.getGroundId() + ")");
        DatePicker date = Ui.datePicker(edit ? existing.getTimeSlot().getDate() : LocalDate.now().plusDays(1));
        Ui.TimeBox start = new Ui.TimeBox(edit ? existing.getTimeSlot().getStartTime() : LocalTime.of(17, 0));
        Ui.TimeBox end = new Ui.TimeBox(edit ? existing.getTimeSlot().getEndTime() : LocalTime.of(18, 0));

        
                // the coach list always follows the selected activity: only coaches of that sport are offered
        Runnable updateCoaches = () -> {
            SportActivity selected = activity.getValue();
            if (selected == null || !selected.requiresCoach()) {
                // activity without a coach: no coach is needed, none may stay selected
                coach.getItems().clear();
                coach.setValue(null);
                coach.setDisable(true);
                coach.setPromptText("No coach needed for this activity.");
                return;
            }
            coach.setDisable(false);
            Coach previous = coach.getValue();
            coach.getItems().setAll(cm.getCoaches().stream()
                    .filter(c -> c.canCoach(selected)).toList());
            if (previous != null && coach.getItems().contains(previous)) {
                coach.setValue(previous);                  // still qualified: keep the current coach
            } else if (!edit && selected != null && coach.getItems().contains(selected.getCoach())) {
                coach.setValue(selected.getCoach());       // new schedule: start with the activity's coach
            } else {
                coach.setValue(null);                      // no incompatible coach may stay selected
            }
            coach.setPromptText(coach.getItems().isEmpty() ? "No coaches available for this sport." : "");
        };
        
        // the ground list always follows the selected activity: only grounds of that sport are offered
        Runnable updateGrounds = () -> {
            SportActivity selected = activity.getValue();
            PlayGround previous = ground.getValue();
            ground.getItems().setAll(cm.getGrounds().stream()
                    .filter(g -> g.canHost(selected)).toList());
            if (previous != null && ground.getItems().contains(previous)) {
                ground.setValue(previous);                 // still compatible: keep the current ground
            } else {
                ground.setValue(null);                     // no incompatible ground may stay selected
            }
            ground.setPromptText(ground.getItems().isEmpty() ? "No grounds available for this sport." : "");
        };

        if (edit) {
            activity.setValue(existing.getActivity());
            coach.setValue(existing.getCoach());
            ground.setValue(existing.getGround());
        }
        activity.valueProperty().addListener((o, oldA, newA) -> {
            updateCoaches.run();
            updateGrounds.run();
        });
        updateCoaches.run();
        updateGrounds.run();
        if (!edit) {
            activity.getSelectionModel().selectFirst();
            ground.getSelectionModel().selectFirst();
        }
        

        FormDialog form = new FormDialog(edit ? "Edit Schedule" : "Add Schedule", edit ? "Save" : "Add");
        form.row("Schedule ID", id);
        form.row("Activity", activity);
        form.row("Coach", coach);
        form.row("Ground", ground);
        form.row("Date", date);
        form.row("Start time", start);
        form.row("End time", end);

        boolean ok = form.show(() -> {
            int idValue = Ui.intOf(id, "Schedule ID");
            if (!edit) {
                if (idValue <= 0) {
                    throw new ClubException("Schedule ID must be a positive number.");
                }
                if (Ui.idExists(cm.getSchedules(), Schedule::getScheduleId, idValue)) {
                    throw new ClubException("A schedule with ID " + idValue + " already exists.");
                }
            }
            SportActivity a = Ui.selected(activity, "activity");
            Coach c = a.requiresCoach() ? Ui.selected(coach, "coach") : null;
            PlayGround g = Ui.selected(ground, "ground");
            LocalDate d = Ui.dateOf(date, "the date");
            if (d.isBefore(LocalDate.now()) && (!edit || !d.equals(existing.getTimeSlot().getDate()))) {
                throw new ClubException("The date cannot be in the past.");
            }
            // TimeSlot throws IllegalArgumentException when the end is not after the start
            TimeSlot slot = new TimeSlot(d, start.get("Start time"), end.get("End time"));
            if (edit) {
                cm.updateSchedule(existing, a, c, g, slot);
            } else {
                cm.createSchedule(new Schedule(idValue, slot, a, c, g));
            }
        });
        if (ok) {
            Ui.info(edit ? "The schedule was updated." : "The schedule was added.");
        }
    }

    
    
    public static void assignCoach(AppContext ctx, Schedule s) {
        if (!s.getActivity().requiresCoach()) {
            Ui.warn("\"" + s.getActivity().getTitle() + "\" is an activity without a coach, "
                    + "so no coach can be assigned to its sessions.");
            return;
        }
        ComboBox<Coach> coach = Ui.combo(ctx.cm.getCoaches(), c -> c.getName());
        coach.setValue(s.getCoach());
        FormDialog form = new FormDialog("Assign Coach", "Assign");
        form.row("Schedule", Ui.text(s.toString()));
        form.row("Coach", coach);
        boolean ok = form.show(() -> {
            Coach c = Ui.selected(coach, "coach");
            ctx.cm.updateSchedule(s, s.getActivity(), c, s.getGround(), s.getTimeSlot());
        });
        if (ok) {
            Ui.info("Coach assigned.");
        }
    }

    public static void assignGround(AppContext ctx, Schedule s) {
                ComboBox<PlayGround> ground = Ui.combo(
                ctx.cm.getGrounds().stream().filter(g -> g.canHost(s.getActivity())).toList(),
                g -> g.getName() + " (#" + g.getGroundId() + ")");
        if (ground.getItems().contains(s.getGround())) {
            ground.setValue(s.getGround());
        }
        ground.setPromptText(ground.getItems().isEmpty() ? "No grounds available for this sport." : "");
        FormDialog form = new FormDialog("Assign Ground", "Assign");
        form.row("Schedule", Ui.text(s.toString()));
        form.row("Ground", ground);
        boolean ok = form.show(() -> {
            PlayGround g = Ui.selected(ground, "ground");
            ctx.cm.updateSchedule(s, s.getActivity(), s.getCoach(), g, s.getTimeSlot());
        });
        if (ok) {
            Ui.info("Ground assigned.");
        }
    }

    public static void delete(AppContext ctx, Schedule s) {
        String message = "Delete schedule #" + s.getScheduleId() + " (" + s.getActivity().getTitle() + ", "
                + s.getTimeSlot() + ")?\n\n"
                + "- " + ctx.cm.reservationsOf(s).size() + " reservation(s) will be cancelled and removed.\n"
                + "- Payment records are kept for accounting.";
        if (Ui.confirm("Delete Schedule", message)) {
            ctx.cm.removeSchedule(s);
            Ui.info("The schedule was deleted.");
        }
    }

}

