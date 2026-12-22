import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/** Simple vector icons (24x24 SVG paths), so no image files are needed. */
public final class Icons {

    public static final String DASHBOARD = "M3 3h8v8H3z M13 3h8v8h-8z M3 13h8v8H3z M13 13h8v8h-8z";
    public static final String MEMBERS = "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8z M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7z";
    public static final String ACTIVITIES = "M13 2L4 14h7l-1 8 9-12h-7z";
    public static final String COACHES = "M12 2l3 6.9 7.5.6-5.7 4.9 1.8 7.3L12 17.8 5.4 21.7l1.8-7.3L1.5 9.5 9 8.9z";
    public static final String GROUNDS = "M2 5h20v14H2z M4 7v10h7V7z M13 7v10h7V7z";
    public static final String SCHEDULES = "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z M5 10v10h14V10z";
    public static final String RESERVATIONS = "M6 2h12v20l-6-5-6 5z";
    public static final String PAYMENTS = "M2 5h20v14H2z M2 9h20v3H2z";
    public static final String REPORTS = "M4 12h4v9H4z M10 3h4v18h-4z M16 8h4v13h-4z";

    private Icons() {
    }

    public static Node create(String svgContent, double size) {
        SVGPath path = new SVGPath();
        path.setContent(svgContent);
        path.setFillRule(FillRule.EVEN_ODD);
        path.getStyleClass().add("icon");
        double scale = size / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);

        StackPane box = new StackPane(new Group(path));
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        return box;
    }
}