package org.howard.edu.lsp.finalexam.question1;

/** Processes payments using PayPal. */
public class PayPalPayment implements PaymentStrategy {
    /** Creates the PayPal payment behavior. */
    public PayPalPayment() {
    }

    /**
     * Returns the original PayPal payment message.
     * @param amount the amount, without additional validation
     * @return the payment message
     */
    @Override
    public String processPayment(double amount) {
        return "PayPal payment: $" + amount;
    }
}
