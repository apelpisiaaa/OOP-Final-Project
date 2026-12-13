package university.interfaces;

public interface Payments {
    double calculateTuition();
    void processPayment(double amount);
    double getBalance();
}
