import java.util.ArrayList;
import java.util.List;

/** Shared state of the GUI: the ClubManager, the admin and every page that must be refreshed. */
public class AppContext {

    public final ClubManager cm;
    public final ClubAdmin admin;
    private final List<Page> pages = new ArrayList<>();

    public AppContext(ClubManager cm, ClubAdmin admin) {
        this.cm = cm;
        this.admin = admin;
    }

    public void register(Page page) {
        pages.add(page);
    }

    /** Call after every successful change: reloads all tables, the statistics and the report. */
    public void changed() {
        for (Page p : pages) {
            p.refresh();
        }
    }
}