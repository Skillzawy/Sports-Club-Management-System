public class ClubException extends Exception {

    public ClubException(String message) {
        super(message);
    }

    public String getUserMessage() {
        return getMessage();
    }
}