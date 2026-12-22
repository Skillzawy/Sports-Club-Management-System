/**
 * Entry point. It is a separate class that does not extend Application,
 * which avoids the "JavaFX runtime components are missing" error when running from NetBeans.
 */
public class DashboardLauncher {

    public static void main(String[] args) {
        ClubDashboardApp.main(args);
    }
}