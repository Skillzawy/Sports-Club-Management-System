import javafx.scene.Node;

/** A page that can be shown in the main content area. */
public interface Page {

    String getTitle();

    Node getView();

    /** Reloads the data from the ClubManager. */
    void refresh();
}