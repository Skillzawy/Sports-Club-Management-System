import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlot {
    private LocalDate date;
    private String day;
    private LocalTime startTime;
    private LocalTime endTime;

    public TimeSlot(LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        this.date = date;
        this.day = date.getDayOfWeek().toString();
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDate getDate() { return date; }

    public String getDay() { return day; }

    public LocalTime getStartTime() { return startTime; }

    public LocalTime getEndTime() { return endTime; }

    public boolean overlaps(TimeSlot other) {
        return date.equals(other.date)
                && startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    public double getDurationHours() {
        return Duration.between(startTime, endTime).toMinutes() / 60.0;
    }

    public void displayTimeSlot() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return day + " " + date + " " + startTime + "-" + endTime;
    }
}