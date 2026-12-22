import java.time.LocalDate;

public class Payment implements Payable {
    private int paymentId;
    private Member member;
    private SportActivity activity;
    private double amount;
    private LocalDate paymentDate;
    private String status;     // PENDING / PAID / FAILED

    public Payment(int id, Member member, SportActivity activity, double amount) {
        this.paymentId = id;
        this.member = member;
        this.activity = activity;
        this.amount = amount;
        this.paymentDate = LocalDate.now();
        this.status = "PENDING";
    }

    public int getId() { return paymentId; }

    public double getAmount() { return amount; }

    public boolean isPaid() { return status.equals("PAID"); }

    public void markPaid() { status = "PAID"; }

    // the amount must be exactly the fee of the activity
    public boolean validate() throws InvalidPaymentException {
        if (amount <= 0 || Math.abs(amount - calculateFee()) > 0.001) {
            status = "FAILED";
            throw new InvalidPaymentException(paymentId);
        }
        return true;
    }

    @Override
    public double calculateFee() {
        return activity.getFee();
    }

    public void displayReceipt() {
        System.out.println("---------- RECEIPT ----------");
        System.out.println("Payment #" + paymentId + " | " + paymentDate);
        System.out.println("Member:   " + member.getName());
        System.out.println("Activity: " + activity.getTitle());
        System.out.println("Amount:   " + amount + " | Status: " + status);
        System.out.println("-----------------------------");
    }

    @Override
    public String toString() {
        return "Payment #" + paymentId + " | " + member.getName() + " | " + activity.getTitle()
                + " | " + amount + " | " + paymentDate + " | " + status;
    }
    public Member getMember() { return member; }

    public SportActivity getActivity() { return activity; }

    public LocalDate getPaymentDate() { return paymentDate; }

    public String getStatus() { return status; }
}
