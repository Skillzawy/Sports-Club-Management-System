import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Shows the output of the existing report methods. They print to the console,
 * so their output is captured and shown in the text area.
 */
public class ReportsPage implements Page {

    private final ClubManager clubManager;
    private final ClubAdmin admin;
    private final TextArea output = new TextArea();
    private final VBox root = new VBox(14);

    public ReportsPage(ClubManager clubManager, ClubAdmin admin) {
        this.clubManager = clubManager;
        this.admin = admin;

        FlowPane toolbar = new FlowPane(10, 10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getChildren().addAll(
                button("Club Report", "primary-button", this::showReport),
                button("Category Revenue", "primary-button", this::showCategoryRevenue),
                button("Members", "secondary-button", () -> show(admin::viewAllMembers)),
                button("Coaches", "secondary-button", () -> show(admin::viewAllCoaches)),
                button("Schedules", "secondary-button", () -> show(admin::viewAllSchedules)),
                button("Reservations", "secondary-button", () -> show(admin::viewAllReservations)),
                button("Payments", "secondary-button", () -> show(admin::viewAllPayments)));

        Label hint = new Label("Output of the existing report methods of the project.");
        hint.getStyleClass().add("count-label");

        output.setEditable(false);
        output.getStyleClass().add("report-area");
        VBox.setVgrow(output, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, hint, output);
    }

    private Button button(String text, String style, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e -> action.run());
        return b;
    }

    @Override
    public String getTitle() {
        return "Reports";
    }

    @Override
    public Node getView() {
        return root;
    }

    @Override
    public void refresh() {
        showReport();
    }

    private void show(Runnable action) {
        output.setText(capture(action));
    }

    private void showReport() {
        show(admin::generateReport);
    }

    private void showCategoryRevenue() {
        show(clubManager::compareCategoryRevenue);
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream temp = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        try {
            System.setOut(temp);
            action.run();
        } finally {
            temp.flush();
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}