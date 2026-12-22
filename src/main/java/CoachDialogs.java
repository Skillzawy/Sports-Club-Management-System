import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class CoachDialogs {

    private CoachDialogs() {
    }

    public static void add(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TextField id = Ui.field("Coach ID");
        id.setText(String.valueOf(Ui.nextId(cm.getCoaches(), Coach::getPersonId)));
        TextField name = Ui.field("Full name");
        TextField email = Ui.field("name@example.com");
        TextField specialty = Ui.field("e.g. Football");
        TextField rate = Ui.field("Hourly rate");

        FormDialog form = new FormDialog("Add Coach", "Add");
        form.row("Coach ID", id);
        form.row("Full name", name);
        form.row("Email", email);
        form.row("Specialty", specialty);
        form.row("Hourly rate", rate);
        boolean ok = form.show(() -> {
            int idValue = Ui.intOf(id, "Coach ID");
            if (idValue <= 0) {
                throw new ClubException("Coach ID must be a positive number.");
            }
            if (Ui.idExists(cm.getCoaches(), Coach::getPersonId, idValue)) {
                throw new ClubException("A coach with ID " + idValue + " already exists.");
            }
            String n = Ui.required(name, "Full name");
            String e = Ui.email(email);
            String s = Ui.required(specialty, "Specialty");
            double r = Ui.moneyOf(rate, "Hourly rate");
            cm.addCoach(new Coach(idValue, n, e, s, r));
        });
        if (ok) {
            Ui.info("Coach \"" + name.getText().trim() + "\" was added.");
        }
    }

    public static void edit(AppContext ctx, Coach c) {
        TextField id = Ui.field("");
        id.setText(String.valueOf(c.getPersonId()));
        id.setDisable(true);
        TextField name = Ui.field("Full name");
        name.setText(c.getName());
        TextField email = Ui.field("name@example.com");
        email.setText(c.getEmail());
        TextField specialty = Ui.field("Specialty");
        specialty.setText(c.getSpecialty());
        TextField rate = Ui.field("Hourly rate");
        rate.setText(Ui.money(c.getHourlyRate()));

        FormDialog form = new FormDialog("Edit Coach", "Save");
        form.row("Coach ID", id);
        form.row("Full name", name);
        form.row("Email", email);
        form.row("Specialty", specialty);
        form.row("Hourly rate", rate);
        boolean ok = form.show(() -> {
            String n = Ui.required(name, "Full name");
            String e = Ui.email(email);
            String s = Ui.required(specialty, "Specialty");
            double r = Ui.moneyOf(rate, "Hourly rate");
            c.setName(n);
            c.setEmail(e);
            c.setSpecialty(s);
            c.setHourlyRate(r);
        });
        if (ok) {
            Ui.info("Coach \"" + c.getName() + "\" was updated.");
        }
    }

    public static void delete(AppContext ctx, Coach c) {
        if (!Ui.confirm("Delete Coach", "Delete coach \"" + c.getName() + "\"?")) {
            return;
        }
        try {
            ctx.cm.removeCoach(c);
            Ui.info("Coach \"" + c.getName() + "\" was deleted.");
        } catch (ClubException e) {
            Ui.error(e.getUserMessage());
        }
    }

    public static void sessions(AppContext ctx, Coach c) {
        StringBuilder sb = new StringBuilder("Sessions of " + c.getName() + ":\n\n");
        List<Schedule> list = new ArrayList<>(c.getWorkSchedule().getSessions());
        list.sort(Ui.BY_TIME);
        if (list.isEmpty()) {
            sb.append("(no sessions)");
        }
        for (Schedule s : list) {
            sb.append(s).append("\n");
        }
        Ui.showText("Coach Sessions", sb.toString());
    }

    public static void paySalary(AppContext ctx, Coach preselected) {
        ClubManager cm = ctx.cm;
        if (cm.getCoaches().isEmpty()) {
            Ui.warn("There are no coaches to pay.");
            return;
        }
        ComboBox<Coach> coach = Ui.combo(cm.getCoaches(), c -> c.getName());
        List<YearMonth> months = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = -6; i <= 6; i++) {
            months.add(now.plusMonths(i));
        }
        ComboBox<YearMonth> month = Ui.combo(months, ym -> ym.toString());
        month.setValue(now);
        Label due = Ui.text("");

        Runnable update = () -> {
            Coach c = coach.getValue();
            YearMonth ym = month.getValue();
            if (c == null || ym == null) {
                due.setText("");
                return;
            }
            double hours = c.getWorkSchedule().getMonthlyHours(ym.toString());
            due.setText(Ui.money(ctx.admin.calculateCoachSalary(c, ym.toString())) + "   (" + hours + " hours)");
        };
        coach.valueProperty().addListener((o, a, b) -> update.run());
        month.valueProperty().addListener((o, a, b) -> update.run());
        if (preselected != null) {
            coach.setValue(preselected);
        } else {
            coach.getSelectionModel().selectFirst();
        }
        update.run();

        FormDialog form = new FormDialog("Pay Coach Salary", "Pay");
        form.row("Coach", coach);
        form.row("Month", month);
        form.row("Amount due", due);

        String[] payslip = new String[1];
        boolean ok = form.show(() -> {
            Coach c = Ui.selected(coach, "coach");
            String m = Ui.selected(month, "month").toString();
            if (ctx.admin.calculateCoachSalary(c, m) <= 0) {
                throw new ClubException(c.getName() + " has no worked hours in " + m + ", so there is nothing to pay.");
            }
            payslip[0] = ConsoleCapture.textOrThrow(() -> ctx.admin.payCoach(c, m));
        });
        if (ok) {
            Ui.showText("Salary paid", payslip[0]);
        }
    }
}