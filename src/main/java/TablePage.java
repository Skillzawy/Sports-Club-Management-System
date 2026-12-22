import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** A generic page: a toolbar with action buttons and a table that shows a list from the ClubManager. */
public class TablePage<T> implements Page {

    private final String title;
    private final Supplier<List<T>> source;
    private final TableView<T> table = new TableView<>();
    private final Label countLabel = new Label();
    private final FlowPane actions = new FlowPane(8, 8);
    private final HBox toolbar = new HBox(12);
    private final VBox root = new VBox(14);
    private Runnable afterAction = this::refresh;

    public TablePage(String title, Supplier<List<T>> source) {
        this.title = title;
        this.source = source;

        countLabel.getStyleClass().add("count-label");

        HBox.setHgrow(actions, Priority.ALWAYS);
        toolbar.setAlignment(Pos.TOP_LEFT);
        countLabel.setMinWidth(90);
        toolbar.getChildren().addAll(actions, countLabel);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Nothing to show yet."));
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(toolbar, table);
    }

    public TablePage<T> column(String name, Function<T, String> value) {
        TableColumn<T, String> col = new TableColumn<>(name);
        col.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        table.getColumns().add(col);
        return this;
    }

    /** What runs after every toolbar action. The application sets it to "refresh every page". */
    public void setAfterAction(Runnable afterAction) {
        this.afterAction = afterAction;
    }

    public T getSelected() {
        return table.getSelectionModel().getSelectedItem();
    }

    /** Adds a primary toolbar button. The action runs, then the pages reload. */
    public TablePage<T> addAction(String text, Runnable action) {
        return addAction(text, "primary-button", action);
    }

    public TablePage<T> addAction(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(e -> {
            action.run();
            afterAction.run();
        });
        actions.getChildren().add(button);
        return this;
    }

    /** A button that works on the selected row. Without a selection it shows a warning. */
    public TablePage<T> addSelectedAction(String text, String styleClass, Consumer<T> action) {
        return addAction(text, styleClass, () -> {
            T item = getSelected();
            if (item == null) {
                Ui.warn("Please select a row in the table first.");
                return;
            }
            action.accept(item);
        });
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public Node getView() {
        return root;
    }

    @Override
    public void refresh() {
        List<T> items = source.get();
        T selected = table.getSelectionModel().getSelectedItem();
        
        table.setItems(FXCollections.observableArrayList(items));
        table.refresh();
        
        if (selected != null && items.contains(selected)) {
            table.getSelectionModel().select(selected);
        }
        countLabel.setText(items.size() + " record(s)");
    }
}