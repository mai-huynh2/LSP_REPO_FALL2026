package org.howard.edu.lsp.finalexam.question1;

/** Defines an interchangeable payment-processing behavior. */
public interface PaymentStrategy {
    /**
     * Processes an amount without changing its numeric representation.
     * @param amount the payment amount, including zero or negative values
     * @return the payment message
     */
    String processPayment(double amount);
}
