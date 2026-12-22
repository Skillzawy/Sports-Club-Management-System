

public final class PaymentDialogs {

    private PaymentDialogs() {
    }

    
    public static void viewReceipt(Payment p) {
        Ui.showText("Receipt", ConsoleCapture.text(p::displayReceipt));
    }
}