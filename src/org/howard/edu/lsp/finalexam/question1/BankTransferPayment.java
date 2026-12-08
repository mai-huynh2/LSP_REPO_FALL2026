package org.howard.edu.lsp.finalexam.question1;

/** Processes payments using Bank Transfer. */
public class BankTransferPayment implements PaymentStrategy {
    /** Creates the Bank Transfer payment behavior. */
    public BankTransferPayment() {
    }

    /**
     * Returns the original Bank Transfer payment message.
     * @param amount the amount, without additional validation
     * @return the payment message
     */
    @Override
    public String processPayment(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
