package org.howard.edu.lsp.finalexam.question1;

/** Processes payments using Credit Card. */
public class CreditCardPayment implements PaymentStrategy {
    /** Creates the Credit Card payment behavior. */
    public CreditCardPayment() {
    }

    /**
     * Returns the original Credit Card payment message.
     * @param amount the amount, without additional validation
     * @return the payment message
     */
    @Override
    public String processPayment(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
