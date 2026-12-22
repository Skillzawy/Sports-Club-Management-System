import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class DashboardPage implements Page {

    private final ClubManager clubManager;
    private final VBox root = new VBox(24);

    private final StatCard membersCard = new StatCard("Total Members", Icons.MEMBERS);
    private final StatCard coachesCard = new StatCard("Total Coaches", Icons.COACHES);
    private final StatCard activitiesCard = new StatCard("Total Activities", Icons.ACTIVITIES);
    private final StatCard groundsCard = new StatCard("Total Grounds", Icons.GROUNDS);

    private final SplitBar spotsBar = new SplitBar("Activity spots", "Filled", "Free");
    private final SplitBar activityTypeBar = new SplitBar("Activity types", "Team", "Individual");
    private final SplitBar groundTypeBar = new SplitBar("Ground types", "Indoor", "Outdoor");

    public DashboardPage(ClubManager clubManager) {
        this.clubManager = clubManager;

        // Style classes that give each statistic card its own design
        membersCard.getStyleClass().add("stat-members");
        coachesCard.getStyleClass().add("stat-coaches");
        activitiesCard.getStyleClass().add("stat-activities");
        groundsCard.getStyleClass().add("stat-grounds");

        GridPane cards = new GridPane();
        cards.setHgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            cards.getColumnConstraints().add(cc);
        }
        StatCard[] all = {membersCard, coachesCard, activitiesCard, groundsCard};
        for (int i = 0; i < all.length; i++) {
            all[i].setMaxWidth(Double.MAX_VALUE);
            cards.add(all[i], i, 0);
        }

        VBox overview = new VBox(18);
        overview.getStyleClass().add("card");
        Label overviewTitle = new Label("Club Overview");
        overviewTitle.getStyleClass().add("section-title");
        overview.getChildren().addAll(overviewTitle, spotsBar, activityTypeBar, groundTypeBar);

        root.getChildren().addAll(cards, overview);
    }

    @Override
    public String getTitle() {
        return "Dashboard";
    }

    @Override
    public Node getView() {
        return root;
    }

    @Override
    public void refresh() {
        membersCard.setValue(clubManager.getMembers().size());
        coachesCard.setValue(clubManager.getCoaches().size());
        activitiesCard.setValue(clubManager.getActivities().size());
        groundsCard.setValue(clubManager.getGrounds().size());

        int enrolled = 0;
        int max = 0;
        int team = 0;
        int individual = 0;
        for (SportActivity a : clubManager.getActivities()) {
            enrolled += a.getEnrolledCount();
            max += a.getMaxMembers();
            if (a instanceof TeamSport) {
                team++;
            } else if (a instanceof IndividualSport) {
                individual++;
            }
        }
        spotsBar.setValues(enrolled, Math.max(0, max - enrolled));
        activityTypeBar.setValues(team, individual);

        int indoor = 0;
        int outdoor = 0;
        for (PlayGround g : clubManager.getGrounds()) {
            if (g.isIndoor()) {
                indoor++;
            } else {
                outdoor++;
            }
        }
        groundTypeBar.setValues(indoor, outdoor);
    }

    /** Statistic card: icon, number and title. */
    private static class StatCard extends HBox {
        private final Label valueLabel = new Label("0");

        StatCard(String title, String iconPath) {
            super(16);
            getStyleClass().add("card");
            setAlignment(Pos.CENTER_LEFT);

            StackPane iconBox = new StackPane(Icons.create(iconPath, 22));
            iconBox.getStyleClass().add("stat-icon-box");

            valueLabel.getStyleClass().add("stat-value");
            Label titleLabel = new Label(title);
            titleLabel.getStyleClass().add("stat-title");

            VBox text = new VBox(2, valueLabel, titleLabel);
            getChildren().addAll(iconBox, text);
        }

        void setValue(int value) {
            valueLabel.setText(String.valueOf(value));
        }
    }

    /** A title, a small legend and a two-part horizontal bar. */
    private static class SplitBar extends VBox {
        private final String firstLabel;
        private final String secondLabel;
        private final Label legend = new Label();
        private final HBox track = new HBox();
        private final Region first = new Region();
        private final Region second = new Region();

        SplitBar(String title, String firstLabel, String secondLabel) {
            super(8);
            this.firstLabel = firstLabel;
            this.secondLabel = secondLabel;

            Label titleLabel = new Label(title);
            titleLabel.getStyleClass().add("bar-title");
            legend.getStyleClass().add("bar-legend");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox header = new HBox(titleLabel, spacer, legend);
            header.setAlignment(Pos.CENTER_LEFT);

            first.getStyleClass().add("bar-first");
            second.getStyleClass().add("bar-second");
            track.getStyleClass().add("bar-track");
            track.setMinHeight(12);
            track.setPrefHeight(12);
            track.setMaxHeight(12);
            track.getChildren().addAll(first, second);

            Rectangle clip = new Rectangle();
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            clip.widthProperty().bind(track.widthProperty());
            clip.heightProperty().bind(track.heightProperty());
            track.setClip(clip);

            getChildren().addAll(header, track);
        }

        void setValues(int a, int b) {
            legend.setText(firstLabel + ": " + a + "     " + secondLabel + ": " + b);
            int total = a + b;
            double fraction = total == 0 ? 0 : (double) a / total;
            first.prefWidthProperty().bind(track.widthProperty().multiply(fraction));
            second.prefWidthProperty().bind(track.widthProperty().multiply(total == 0 ? 0 : 1 - fraction));
        }
    }
}