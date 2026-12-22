import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

public final class MemberDialogs {

    private static final List<String> PLANS = List.of("Regular Member", "Sports Member");

    private MemberDialogs() {
    }

    public static void add(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TextField id = Ui.field("Member ID");
        id.setText(String.valueOf(Ui.nextId(cm.getMembers(), Member::getPersonId)));
        TextField name = Ui.field("Full name");
        TextField email = Ui.field("name@example.com");
        
        ComboBox<String> plan = Ui.combo(PLANS, s -> s);
        plan.getSelectionModel().selectFirst();

        FormDialog form = new FormDialog("Add Member", "Add");
        form.row("Member ID", id);
        form.row("Full name", name);
        form.row("Email", email);
        form.row("Membership plan", plan);

        boolean ok = form.show(() -> {
            int idValue = Ui.intOf(id, "Member ID");
            if (idValue <= 0) {
                throw new ClubException("Member ID must be a positive number.");
            }
            if (Ui.idExists(cm.getMembers(), Member::getPersonId, idValue)) {
                throw new ClubException("A member with ID " + idValue + " already exists.");
            }
            String nameValue = Ui.required(name, "Full name");
            String emailValue = Ui.email(email);
            Member m;
                m = new Member(idValue, nameValue, emailValue, plan.getValue());
            cm.addMember(m);
        });
        if (ok) {
            Ui.info("Member \"" + name.getText().trim() + "\" was added.");
        }
    }

    public static void edit(AppContext ctx, Member m) {
        boolean sports = m instanceof SportsMember;
        TextField id = Ui.field("");
        id.setText(String.valueOf(m.getPersonId()));
        id.setDisable(true);
        TextField name = Ui.field("Full name");
        name.setText(m.getName());
        TextField email = Ui.field("name@example.com");
        email.setText(m.getEmail());
        List<String> plans = new ArrayList<>(PLANS);
        if (!plans.contains(m.getMembershipType())) {
            plans.add(m.getMembershipType());
        }
        ComboBox<String> plan = Ui.combo(plans, s -> s);
        plan.setValue(m.getMembershipType());
        

        FormDialog form = new FormDialog("Edit Member", "Save");
        form.row("Member ID", id);
        form.row("Full name", name);
        form.row("Email", email);
        form.row("Membership plan", plan);

                boolean ok = form.show(() -> {
            String nameValue = Ui.required(name, "Full name");
            String emailValue = Ui.email(email);
            m.setName(nameValue);
            m.setEmail(emailValue);
            m.setMembershipType(plan.getValue());

        });
        if (ok) {
            Ui.info("Member \"" + m.getName() + "\" was updated.");
        }
    }

    public static void delete(AppContext ctx, Member m) {
        int reservations = ctx.cm.reservationsOf(m).size();
        int enrolments = m.getEnrolledActivities().size();
        String message = "Delete member \"" + m.getName() + "\"?\n\n"
                + "- " + reservations + " reservation(s) will be cancelled and removed.\n"
                + "- " + enrolments + " activity enrolment(s) will be released.\n"
                + "- Payment records are kept for accounting.";
        if (Ui.confirm("Delete Member", message)) {
            ctx.cm.removeMember(m);
            Ui.info("Member \"" + m.getName() + "\" was deleted.");
        }
    }

    public static void details(AppContext ctx, Member m) {
        StringBuilder acts = new StringBuilder();
        for (SportActivity a : m.getEnrolledActivities()) {
            acts.append(acts.length() == 0 ? "" : ", ").append(a.getTitle());
        }
        boolean sports = m instanceof SportsMember;
        FormDialog.details("Member Details", new String[][]{
            {"Member ID", String.valueOf(m.getPersonId())},
            {"Full name", m.getName()},
            {"Email", m.getEmail()},
            {"Membership plan", m.getMembershipType()},
            {"Activities", acts.length() == 0 ? "(none)" : acts.toString()},
            {"Reservations", String.valueOf(ctx.cm.reservationsOf(m).size())}
        });
    }
}