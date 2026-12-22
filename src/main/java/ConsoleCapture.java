import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Captures what the existing methods print to the console, so it can be shown in a dialog. */
public final class ConsoleCapture {

    public interface Action {
        void run() throws ClubException;
    }

    private ConsoleCapture() {
    }

    public static String text(Runnable action) {
        try {
            return textOrThrow(action::run);
        } catch (ClubException e) {
            return e.getUserMessage();
        }
    }

    public static String textOrThrow(Action action) throws ClubException {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream temp = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        try {
            System.setOut(temp);
            action.run();
        } finally {
            temp.flush();
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}