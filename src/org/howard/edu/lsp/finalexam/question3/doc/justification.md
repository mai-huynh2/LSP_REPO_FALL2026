# Question 3 Part C: Design justification

Ngoc-Mai Huynh

The CRC design gives each major responsibility an owner. `StandardPricingPolicy` calculates charges, `FileReservationRepository` handles the file and record format, `ConsoleReservationNotifier` handles the notification message, and `ConfirmationPrinter` handles presentation. `ReservationService` coordinates them in the original order. A storage-format change therefore affects the repository rather than the pricing rule or the whole processing method. This addresses the low cohesion and multiple reasons to change identified in Part A.

`Requester`, `Facility`, and `Reservation` replace the loose public fields with private, constructor-initialized state. A reservation now explicitly connects one requester, one facility, a duration, and a calculated total. Confirmation and persistence use the same reservation details. Outside code cannot directly rewrite the submitted reservation's fields between those steps.

The service asks a `PricingPolicy` to calculate the total instead of selecting a discount itself. `FacilityCatalog` owns supported facility rates, and `StandardPricingPolicy` owns requester factors. Their lookup data preserves the existing rules while letting setup register another category without changing the coordination logic. A more substantial pricing change can be implemented through another `PricingPolicy`. This moves the variation out of the workflow and gives it an extension point.

The `ReservationRepository` and `ReservationNotifier` interfaces also remove the service's direct dependency on `FileWriter` and a particular notification implementation. A test can supply an in-memory repository and a recording notifier. The injected clock makes the processing timestamp controllable in a test. These collaborators make the business workflow easier to test without writing a real file or depending on the current time.

The redesign preserves the existing functionality: the three hourly rates, student and faculty factors, full price for other requester categories, confirmation messages, appended record layout, notification text, and final timestamp. It also preserves continuing after a reported file-writing error. The extra interfaces and data objects add some setup code, but each has a distinct role and allows changes to be tested and made in a smaller part of the application.
