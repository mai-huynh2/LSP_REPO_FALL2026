# Question 1

Ngoc-Mai Huynh

## Part C A: Pattern identification

I used the Strategy pattern. `PaymentStrategy` defines `processPayment(double amount)`, and `CreditCardPayment`, `PayPalPayment`, and `BankTransferPayment` implement it independently. `PaymentProcessor` is the context: it stores the selected strategy and delegates processing to that object.

The client changes the selected behavior by calling `setPaymentType(String)` on the same processor. That changes the strategy reference, so switching payment methods does not require constructing another processor.

## Part C B: Design justification

The main variation in the original program is how each payment method processes an amount. Strategy fits because these behaviors have the same operation but different implementations. Keeping each behavior in its own class lets a change to PayPal processing stay in `PayPalPayment`.

In my implementation, `processPayment(double)` checks whether a strategy has been selected and then calls `strategy.processPayment(amount)`. It contains no payment-type comparisons. The check for a missing strategy protects the required selection state; it does not choose a payment algorithm.

The processor's private map connects case-insensitive payment names to strategy objects. `setPaymentType` looks up the name and throws `IllegalArgumentException("Unsupported payment type")` if it is not registered. `Locale.ROOT` makes the name conversion independent of the computer's default locale. An unsupported selection leaves the previously selected strategy unchanged.

Each strategy uses the original string concatenation with the `double` amount. This preserves messages such as `Credit Card payment: $100.0`, including the original numeric formatting. No amount validation was added, so zero and negative values still produce payment messages. A new processor has no selected strategy, and attempting to process a payment then throws `IllegalStateException`.

The extra `registerPaymentType(String, PaymentStrategy)` method is the extension point for new named behaviors. New strategies can be registered without changing `processPayment`, the existing strategy classes, or the processor implementation. The tradeoff is that the design introduces an interface and several small classes for behavior that was originally in one method. That separation is useful here because the requirements expect more payment methods and runtime switching.

## Part D: Apple Pay and Google Pay

I would add `ApplePayPayment.java` and `GooglePayPayment.java` in the Question 1 package. Both would implement `PaymentStrategy` and provide their own `processPayment(double amount)` behavior. Their messages would follow the new requirements once those messages are specified.

The application setup would register them on the processor:

```java
processor.registerPaymentType("APPLEPAY", new ApplePayPayment());
processor.registerPaymentType("GOOGLEPAY", new GooglePayPayment());
```

The client could then call `setPaymentType("APPLEPAY")` or `setPaymentType("GOOGLEPAY")` and process an amount using the same processor. These registration calls would be added to the application's setup code. `PaymentStrategy`, `PaymentProcessor`, its existing methods, and the three existing payment classes would not need modification. I would add tests for both new messages and switching between the new and existing methods.
