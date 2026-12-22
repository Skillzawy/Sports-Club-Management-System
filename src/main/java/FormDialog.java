import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** A form dialog: label/control rows, an error line, and a submit action that can reject the input. */
public class FormDialog {

    /** Runs when the OK button is pressed. Throw ClubException to show a message and keep the dialog open. */
    public interface Submit {
        void run() throws ClubException;
    }

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final GridPane grid = new GridPane();
    private final Label errorLabel = new Label();
    private final ButtonType okType;
    private int row = 0;

    /** okText == null creates a read-only dialog with a Close button. */
    public FormDialog(String title, String okText) {
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        DialogPane pane = dialog.getDialogPane();
        if (okText != null) {
            okType = new ButtonType(okText, ButtonBar.ButtonData.OK_DONE);
            pane.getButtonTypes().addAll(okType, ButtonType.CANCEL);
        } else {
            okType = null;
            pane.getButtonTypes().add(ButtonType.CLOSE);
        }

        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 10, 4, 10));
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(130);
        ColumnConstraints controls = new ColumnConstraints();
        controls.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labels, controls);

        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(470);
        Ui.show(false, errorLabel);

        pane.setContent(new VBox(8, grid, errorLabel));
        Ui.style(pane);
        if (okType != null) {
            pane.lookupButton(okType).getStyleClass().add("primary-button");
        }
    }

    /** Adds a labelled row and returns the label (so the row can be hidden together with its control). */
    public Label row(String label, Node control) {
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        grid.add(l, 0, row);
        grid.add(control, 1, row);
        GridPane.setHgrow(control, Priority.ALWAYS);
        row++;
        return l;
    }

    /** Resizes the window after rows were shown or hidden. */
    public void fit() {
        if (dialog.getDialogPane().getScene() != null) {
            Window w = dialog.getDialogPane().getScene().getWindow();
            if (w != null) {
                Platform.runLater(w::sizeToScene);
            }
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        Ui.show(true, errorLabel);
        fit();
    }

    /** Shows the dialog. Returns true when the submit action ran successfully. */
    public boolean show(Submit submit) {
        Button ok = (Button) dialog.getDialogPane().lookupButton(okType);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                submit.run();
            } catch (ClubException e) {
                showError(e.getUserMessage());
                event.consume();
            } catch (RuntimeException e) {
                showError(e.getMessage() == null ? "Unexpected error." : e.getMessage());
                event.consume();
            }
        });
        return dialog.showAndWait().filter(b -> b == okType).isPresent();
    }

    /** A read-only dialog with label/value rows. */
    public static void details(String title, String[][] rows) {
        FormDialog f = new FormDialog(title, null);
        for (String[] r : rows) {
            f.row(r[0], Ui.text(r[1]));
        }
        f.dialog.showAndWait();
    }
}