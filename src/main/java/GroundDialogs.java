import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class GroundDialogs {

    private GroundDialogs() {
    }

    private static String slotLabel(Schedule s) {
        return s.getTimeSlot().getStartTime() + " - " + s.getTimeSlot().getEndTime() + "   "
                + s.getActivity().getTitle() + "   (" + s.getReservedCount() + "/" + s.getCapacity() + " booked)";
    }

    public static void add(AppContext ctx) {
        ClubManager cm = ctx.cm;
        TextField id = Ui.field("Ground ID");
        id.setText(String.valueOf(Ui.nextId(cm.getGrounds(), PlayGround::getGroundId)));
        TextField name = Ui.field("Ground name");
        TextField type = Ui.field("e.g. Football, Tennis, Pool , Basketball");
        TextField location = Ui.field("e.g. North Wing");
        RadioButton indoor = new RadioButton("Indoor");
        RadioButton outdoor = new RadioButton("Outdoor");
        ToggleGroup setting = new ToggleGroup();
        indoor.setToggleGroup(setting);
        outdoor.setToggleGroup(setting);
        outdoor.setSelected(true);
        Spinner<Integer> capacity = Ui.intSpinner(1, 100000, 50);

        FormDialog form = new FormDialog("Add Ground", "Add");
        form.row("Ground ID", id);
        form.row("Name", name);
        form.row("Type", type);
        form.row("Location", location);
        form.row("Setting", new HBox(14, indoor, outdoor));
        form.row("Max capacity", capacity);
        boolean ok = form.show(() -> {
            int idValue = Ui.intOf(id, "Ground ID");
            if (idValue <= 0) {
                throw new ClubException("Ground ID must be a positive number.");
            }
            if (Ui.idExists(cm.getGrounds(), PlayGround::getGroundId, idValue)) {
                throw new ClubException("A ground with ID " + idValue + " already exists.");
            }
            cm.addPlayGround(new PlayGround(idValue, Ui.required(name, "Name"), Ui.required(type, "Type"),
                    Ui.required(location, "Location"), indoor.isSelected(),
                    Ui.intOf(capacity, "Max capacity", 1, 100000)));
        });
        if (ok) {
            Ui.info("Ground \"" + name.getText().trim() + "\" was added.");
        }
    }

    public static void edit(AppContext ctx, PlayGround g) {
        TextField id = Ui.field("");
        id.setText(String.valueOf(g.getGroundId()));
        id.setDisable(true);
        TextField name = Ui.field("Ground name");
        name.setText(g.getName());
        TextField type = Ui.field("Type");
        type.setText(g.getType());
        TextField location = Ui.field("Location");
        location.setText(g.getLocation());
        RadioButton indoor = new RadioButton("Indoor");
        RadioButton outdoor = new RadioButton("Outdoor");
        ToggleGroup setting = new ToggleGroup();
        indoor.setToggleGroup(setting);
        outdoor.setToggleGroup(setting);
        (g.isIndoor() ? indoor : outdoor).setSelected(true);
        Spinner<Integer> capacity = Ui.intSpinner(1, 100000, g.getMaxCapacity());

        FormDialog form = new FormDialog("Edit Ground", "Save");
        form.row("Ground ID", id);
        form.row("Name", name);
        form.row("Type", type);
        form.row("Location", location);
        form.row("Setting", new HBox(14, indoor, outdoor));
        form.row("Max capacity", capacity);
        boolean ok = form.show(() -> {
            String n = Ui.required(name, "Name");
            String t = Ui.required(type, "Type");
            String l = Ui.required(location, "Location");
            int cap = Ui.intOf(capacity, "Max capacity", 1, 100000);
            for (Schedule s : g.getSchedules()) {
                if (s.getReservedCount() > cap) {
                    throw new ClubException("Schedule #" + s.getScheduleId() + " already has "
                            + s.getReservedCount() + " reservations, which is more than " + cap + ".");
                }
            }
            g.setName(n);
            g.setType(t);
            g.setLocation(l);
            g.setIndoor(indoor.isSelected());
            g.setMaxCapacity(cap);
        });
        if (ok) {
            Ui.info("Ground \"" + g.getName() + "\" was updated.");
        }
    }

    public static void delete(AppContext ctx, PlayGround g) {
        ClubManager cm = ctx.cm;
        String message = "Delete ground \"" + g.getName() + "\"?\n\n"
                + "- " + cm.schedulesOf(g).size() + " schedule(s) will be removed.\n"
                + "- " + cm.reservationsOf(g).size() + " reservation(s) will be cancelled and removed.\n"
                + "- Payment records are kept for accounting.";
        if (Ui.confirm("Delete Ground", message)) {
            cm.removeGround(g);
            Ui.info("Ground \"" + g.getName() + "\" was deleted.");
        }
    }

    public static void book(AppContext ctx, PlayGround preselected) {
        ClubManager cm = ctx.cm;
        if (cm.getGrounds().isEmpty() || cm.getMembers().isEmpty()) {
            Ui.warn("You need at least one ground and one member to make a booking.");
            return;
        }
        ComboBox<PlayGround> ground = Ui.combo(cm.getGrounds(), g -> g.getName() + " (#" + g.getGroundId() + ")");
        DatePicker date = Ui.datePicker(null);
        ComboBox<Schedule> slot = Ui.<Schedule>combo(new ArrayList<>(), GroundDialogs::slotLabel);
        ComboBox<Member> member = Ui.combo(cm.getMembers(), m -> m.getName() + " (#" + m.getPersonId() + ")");
        TextField amount = Ui.field("Amount to pay");
        Label info = Ui.text("Choose a ground, then a date with free sessions.");

        // only dates that have a free session on the selected ground can be picked
        date.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }
                PlayGround g = ground.getValue();
                boolean ok = g != null && !item.isBefore(LocalDate.now())
                        && g.getSchedules().stream().anyMatch(
                                s -> s.getTimeSlot().getDate().equals(item) && !s.isFull());
                setDisable(!ok);
                setStyle(ok ? "" : "-fx-opacity: 0.35;");
            }
        });

        Runnable reloadSlots = () -> {
            slot.getItems().clear();
            PlayGround g = ground.getValue();
            LocalDate d = date.getValue();
            if (g == null || d == null) {
                return;
            }
            List<Schedule> free = new ArrayList<>();
            for (Schedule s : g.getSchedules()) {
                if (s.getTimeSlot().getDate().equals(d) && !s.isFull()) {
                    free.add(s);
                }
            }
            free.sort(Ui.BY_TIME);
            slot.getItems().addAll(free);
            info.setText(free.isEmpty() ? "No free session on this date." : free.size() + " free session(s) on this date.");
        };
        ground.valueProperty().addListener((o, a, b) -> {
            date.setValue(null);
            reloadSlots.run();
        });
        date.valueProperty().addListener((o, a, b) -> reloadSlots.run());
        slot.valueProperty().addListener((o, a, s) -> {
            if (s != null) {
                amount.setText(Ui.money(s.getActivity().getFee()));
                info.setText("Activity fee: " + Ui.money(s.getActivity().getFee())
                        + "  |  Coach: " + s.getCoachName());
            }
        });
        if (preselected != null) {
            ground.setValue(preselected);
        }

        FormDialog form = new FormDialog("Book A Training", "Book");
        form.row("Ground", ground);
        form.row("Date", date);
        form.row("Time slot", slot);
        form.row("Member", member);
        form.row("Amount to pay", amount);
        form.row("Info", info);

        Reservation[] booked = new Reservation[1];
        boolean ok = form.show(() -> {
            Ui.selected(ground, "ground");
            Ui.dateOf(date, "the date");
            Schedule s = Ui.selected(slot, "time slot");
            Member m = Ui.selected(member, "member");
            m.checkCanBook(s);     // current membership type + coach-led activity rule
            
            double value = Ui.moneyOf(amount, "Amount");
            Ui.checkFee(value, s.getActivity());
            booked[0] = cm.bookSession(m, s, value);
        });
        if (ok) {
            ctx.changed();
            Ui.info("Booking confirmed and paid:\n" + ReservationDialogs.label(booked[0]));
        }
    }

    public static void cancelBooking(AppContext ctx, PlayGround preselected) {
        ClubManager cm = ctx.cm;
        boolean any = false;
        for (Reservation r : cm.getReservations()) {
            any |= !r.isCancelled();
        }
        if (!any) {
            Ui.warn("There are no active bookings to cancel.");
            return;
        }
        ComboBox<PlayGround> ground = Ui.combo(cm.getGrounds(), g -> g.getName() + " (#" + g.getGroundId() + ")");
        ComboBox<Reservation> booking = Ui.<Reservation>combo(new ArrayList<>(), ReservationDialogs::label);
        ground.valueProperty().addListener((o, a, g) -> {
            booking.getItems().clear();
            if (g != null) {
                for (Reservation r : cm.reservationsOf(g)) {
                    if (!r.isCancelled()) {
                        booking.getItems().add(r);
                    }
                }
            }
        });
        if (preselected != null) {
            ground.setValue(preselected);
        }

        FormDialog form = new FormDialog("Cancel Booking", "Cancel Booking");
        form.row("Ground", ground);
        form.row("Booking", booking);
        boolean ok = form.show(() -> {
            Ui.selected(ground, "ground");
            Reservation r = Ui.selected(booking, "booking");
            r.cancelReservation();
        });
        if (ok) {
            Ui.info("The booking was cancelled and the session is free again.");
        }
    }

    public static void availability(AppContext ctx, PlayGround g) {
        StringBuilder sb = new StringBuilder();
        sb.append(g).append("\nStatus: ").append(g.checkAvailability() ? "Available" : "Occupied")
                .append("\n\nSessions:\n");
        List<Schedule> list = new ArrayList<>(g.getSchedules());
        list.sort(Ui.BY_TIME);
        if (list.isEmpty()) {
            sb.append("(no sessions scheduled)");
        }
        for (Schedule s : list) {
            sb.append(" - ").append(s).append("\n");
        }
        Ui.showText("Availability - " + g.getName(), sb.toString());
    }
}