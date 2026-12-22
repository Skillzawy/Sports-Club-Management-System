import java.time.LocalDate;

public class ActivityFullException extends ClubException {
    private String activityTitle;
    private LocalDate nextRegistrationDate;

    public ActivityFullException(String title, LocalDate nextDate) {
        super("The team is full (" + title + "). New registration opens on " + nextDate);
        this.activityTitle = title;
        this.nextRegistrationDate = nextDate;
    }

    public LocalDate getNextRegistrationDate() {
        return nextRegistrationDate;
    }

    @Override
    public String getUserMessage() {
        return "The team \"" + activityTitle + "\" is full. New registration opens on "
                + nextRegistrationDate;
    }
}

