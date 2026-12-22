import java.util.Comparator;

public class MonthlyRevenueComparator implements Comparator<SportActivity> {

    @Override
    public int compare(SportActivity a1, SportActivity a2) {
        return Double.compare(a1.calculateMonthlyRevenue(), a2.calculateMonthlyRevenue());
    }
}