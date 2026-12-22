public class InvalidPaymentException extends ClubException {
    private int paymentId;

    public InvalidPaymentException(int paymentId) {
        super("Error occurs while paying, please restart the process");
        this.paymentId = paymentId;
    }

    @Override
    public String getUserMessage() {
        return "Error occurs while paying, please restart the process";
    }
}