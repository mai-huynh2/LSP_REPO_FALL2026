package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Delegates payments to a strategy selected at runtime. */
public final class PaymentProcessor {
    private final Map<String, PaymentStrategy> paymentTypes = new HashMap<>();
    private PaymentStrategy strategy;

    /** Registers the supported behaviors without selecting a payment type. */
    public PaymentProcessor() {
        registerPaymentType("CREDIT", new CreditCardPayment());
        registerPaymentType("PAYPAL", new PayPalPayment());
        registerPaymentType("BANK", new BankTransferPayment());
    }

    /**
     * Adds a named payment behavior or replaces its existing registration.
     * Selection still takes place through setPaymentType.
     * @param paymentType the case-insensitive name
     * @param paymentStrategy the behavior to associate with that name
     * @throws NullPointerException if either argument is null
     */
    public void registerPaymentType(String paymentType, PaymentStrategy paymentStrategy) {
        Objects.requireNonNull(paymentType, "Payment type is required");
        Objects.requireNonNull(paymentStrategy, "Payment strategy is required");
        paymentTypes.put(paymentType.toUpperCase(Locale.ROOT), paymentStrategy);
    }

    /**
     * Selects a registered behavior without creating another processor.
     * @param paymentType the case-insensitive payment name
     * @throws IllegalArgumentException if the name is unsupported or null
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy selected = paymentType == null ? null
                : paymentTypes.get(paymentType.toUpperCase(Locale.ROOT));
        if (selected == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        strategy = selected;
    }

    /**
     * Processes an amount using the currently selected behavior.
     * @param amount the amount, including zero and negative amounts
     * @return the original payment message
     * @throws IllegalStateException if a payment type has not been selected
     */
    public String processPayment(double amount) {
        if (strategy == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return strategy.processPayment(amount);
    }
}
