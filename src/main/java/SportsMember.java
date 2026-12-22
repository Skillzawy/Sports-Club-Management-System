import java.util.ArrayList;

public class SportsMember extends Member {
    private ArrayList<SportActivity> activeSports = new ArrayList<>();

    public SportsMember(int id, String name, String email) {
        super(id, name, email, "Sports Member");
    }

    public void participateInSport(SportActivity a) {
        if (!activeSports.contains(a)) {
            activeSports.add(a);
            System.out.println(name + " is now active in " + a.getTitle());
        }
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println(
            " active sports: " + activeSports.size());
    }

}
