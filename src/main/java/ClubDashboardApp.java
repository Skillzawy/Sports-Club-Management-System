import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

public class ClubDashboardApp extends Application {

    private static ClubManager providedManager;

    private ClubManager clubManager;
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final StackPane contentHost = new StackPane();
    private final Label pageTitle = new Label();

    /** Integration point: start the dashboard for an existing ClubManager. */
    public static void launchWith(ClubManager manager, String... args) {
        providedManager = manager;
        launch(ClubDashboardApp.class, args);
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        clubManager = providedManager != null ? providedManager : createDefaultManager();
        ClubAdmin admin = new ClubAdmin(900, "Club Owner", "admin@club.com", "General Manager", clubManager);
        AppContext ctx = new AppContext(clubManager, admin);

        pages.put("Dashboard", new DashboardPage(clubManager));
        pages.put("Members", Pages.members(ctx));
        pages.put("Activities", Pages.activities(ctx));
        pages.put("Coaches", Pages.coaches(ctx));
        pages.put("Grounds", Pages.grounds(ctx));
        pages.put("Schedules", Pages.schedules(ctx));
        pages.put("Reservations", Pages.reservations(ctx));
        pages.put("Payments", Pages.payments(ctx));
        pages.put("Reports", new ReportsPage(clubManager, admin));
        for (Page page : pages.values()) {
            ctx.register(page);
        }

        BorderPane rootPane = new BorderPane();
        rootPane.setLeft(buildSidebar());
        rootPane.setCenter(buildContent());

        Scene scene = new Scene(rootPane, 1120, 720);
        URL css = ClubDashboardApp.class.getResource("/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("styles.css was not found on the classpath.");
        }

        stage.setTitle("Sports Club Management System");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();

        navigate("Dashboard");
    }

    private static ClubManager createDefaultManager() {
        ClubManager manager = new ClubManager();
        try {
            Main.seed(manager);
        } catch (ClubException e) {
            manager.handleError(e);
        }
        return manager;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(230);

        Label brand = new Label("Sports Club");
        brand.getStyleClass().add("brand");
        sidebar.getChildren().add(brand);

        String[][] items = {
            {"Dashboard", Icons.DASHBOARD},
            {"Members", Icons.MEMBERS},
            {"Activities", Icons.ACTIVITIES},
            {"Coaches", Icons.COACHES},
            {"Grounds", Icons.GROUNDS},
            {"Schedules", Icons.SCHEDULES},
            {"Reservations", Icons.RESERVATIONS},
            {"Payments", Icons.PAYMENTS},
            {"Reports", Icons.REPORTS}
        };
        for (String[] item : items) {
            String name = item[0];
            Button button = new Button(name, Icons.create(item[1], 18));
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(e -> navigate(name));
            navButtons.put(name, button);
            sidebar.getChildren().add(button);
        }
        return sidebar;
    }

    private VBox buildContent() {
        Label system = new Label("Sports Club Management System");
        system.getStyleClass().add("header-system");
        pageTitle.getStyleClass().add("header-title");
        VBox titles = new VBox(2, system, pageTitle);

        Label welcome = new Label("Welcome back!");
        welcome.getStyleClass().add("header-welcome");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(titles, spacer, welcome);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(contentHost, Priority.ALWAYS);
        contentHost.setAlignment(Pos.TOP_LEFT);

        VBox content = new VBox(24, header, contentHost);
        content.getStyleClass().add("content");
        content.setPadding(new Insets(28, 32, 28, 32));
        return content;
    }

    private void navigate(String name) {
        Page page = pages.get(name);
        if (page == null) {
            return;
        }
        page.refresh();
        pageTitle.setText(page.getTitle());
        contentHost.getChildren().setAll(page.getView());

        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("selected");
            if (entry.getKey().equals(name)) {
                entry.getValue().getStyleClass().add("selected");
            }
        }
    }
}