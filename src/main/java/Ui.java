import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;

/** Small helpers for dialogs, controls and input parsing. */
public final class Ui {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    public static final Comparator<Schedule> BY_TIME =
            Comparator.comparing((Schedule s) -> s.getTimeSlot().getDate())
                    .thenComparing(s -> s.getTimeSlot().getStartTime());

    private Ui() {
    }

    // ---------- dialogs ----------
    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Success", message);
    }

    public static void warn(String message) {
        show(Alert.AlertType.WARNING, "Warning", message);
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Error", message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);
        style(alert.getDialogPane());
        alert.showAndWait();
    }

    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(title);
        alert.setHeaderText(title);
        style(alert.getDialogPane());
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /** Read-only text in a monospaced box (receipts, payslips, availability...). */
    public static void showText(String title, String text) {
        TextArea area = new TextArea(text);
        area.setEditable(false);
        area.getStyleClass().add("report-area");
        area.setPrefSize(580, 300);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.getDialogPane().setContent(area);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        style(dialog.getDialogPane());
        dialog.showAndWait();
    }

    static void style(DialogPane pane) {
        URL css = Ui.class.getResource("/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }

    // ---------- controls ----------
    public static TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setPrefWidth(320);
        return f;
    }

    public static Label text(String value) {
        Label l = new Label(value);
        l.setWrapText(true);
        l.setMaxWidth(380);
        return l;
    }

    public static <T> ComboBox<T> combo(Collection<? extends T> items, Function<T, String> label) {
        ComboBox<T> box = new ComboBox<>(FXCollections.<T>observableArrayList(items));
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : label.apply(t);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        });
        box.setPrefWidth(320);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    public static Spinner<Integer> intSpinner(int min, int max, int initial, int step) {
        Spinner<Integer> s = new Spinner<>(min, max, initial, step);
        s.setEditable(true);
        s.setPrefWidth(120);
        return s;
    }

    public static Spinner<Integer> intSpinner(int min, int max, int initial) {
        return intSpinner(min, max, initial, 1);
    }

    public static DatePicker datePicker(LocalDate initial) {
        DatePicker d = new DatePicker(initial);
        d.setEditable(false);
        d.setPrefWidth(200);
        return d;
    }

    public static void show(boolean visible, Node... nodes) {
        for (Node n : nodes) {
            n.setVisible(visible);
            n.setManaged(visible);
        }
    }

    /** Hour and minute spinners. */
    public static class TimeBox extends HBox {
        private final Spinner<Integer> hour = intSpinner(0, 23, 9);
        private final Spinner<Integer> minute = intSpinner(0, 59, 0, 5);

        public TimeBox(LocalTime initial) {
            super(6);
            hour.setPrefWidth(80);
            minute.setPrefWidth(80);
            if (initial != null) {
                hour.getValueFactory().setValue(initial.getHour());
                minute.getValueFactory().setValue(initial.getMinute());
            }
            setAlignment(Pos.CENTER_LEFT);
            getChildren().addAll(hour, new Label(":"), minute);
        }

        public LocalTime get(String name) throws ClubException {
            return LocalTime.of(intOf(hour, name + " (hour)", 0, 23), intOf(minute, name + " (minute)", 0, 59));
        }
    }

    // ---------- ids ----------
    public static <T> int nextId(Collection<T> items, ToIntFunction<T> id) {
        int max = 0;
        for (T t : items) {
            max = Math.max(max, id.applyAsInt(t));
        }
        return max + 1;
    }

    public static <T> boolean idExists(Collection<T> items, ToIntFunction<T> id, int value) {
        for (T t : items) {
            if (id.applyAsInt(t) == value) {
                return true;
            }
        }
        return false;
    }

    // ---------- reading and validating input ----------
    public static String required(TextField f, String name) throws ClubException {
        String v = f.getText() == null ? "" : f.getText().trim();
        if (v.isEmpty()) {
            throw new ClubException(name + " is required.");
        }
        return v;
    }

    public static String email(TextField f) throws ClubException {
        String v = required(f, "Email");
        if (!EMAIL.matcher(v).matches()) {
            throw new ClubException("Please enter a valid email address (for example name@example.com).");
        }
        return v;
    }

    public static int intOf(TextField f, String name) throws ClubException {
        String v = required(f, name);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ClubException(name + " must be a whole number.");
        }
    }

    public static int intOf(Spinner<Integer> s, String name, int min, int max) throws ClubException {
        String v = s.getEditor().getText() == null ? "" : s.getEditor().getText().trim();
        int value;
        try {
            value = Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ClubException(name + " must be a whole number.");
        }
        if (value < min || value > max) {
            throw new ClubException(name + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    public static double moneyOf(TextField f, String name) throws ClubException {
        String v = required(f, name).replace(',', '.');
        double value;
        try {
            value = Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new ClubException(name + " must be a number.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new ClubException(name + " must be a valid, non-negative number.");
        }
        return value;
    }

    public static <T> T selected(ComboBox<T> box, String what) throws ClubException {
        T v = box.getValue();
        if (v == null) {
            throw new ClubException("Please select the " + what + ".");
        }
        return v;
    }

    public static LocalDate dateOf(DatePicker d, String what) throws ClubException {
        if (d.getValue() == null) {
            throw new ClubException("Please choose " + what + ".");
        }
        return d.getValue();
    }

    public static String money(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** A payment must equal the fee of the activity (the same rule as Payment.validate). */
    public static void checkFee(double amount, SportActivity a) throws ClubException {
        if (Math.abs(amount - a.getFee()) > 0.001) {
            throw new ClubException("The amount must equal the fee of \"" + a.getTitle()
                    + "\" (" + money(a.getFee()) + ").");
        }
    }
}