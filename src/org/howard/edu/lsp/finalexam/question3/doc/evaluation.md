# Question 3 Part A: Design evaluation

Ngoc-Mai Huynh

## Too many responsibilities in one class

`ReservationProcessor.processReservation()` selects a facility rate, applies a requester discount, formats and prints a confirmation, appends a record to a file, handles file errors, announces a notification, and prints the processing time. These responsibilities change for different reasons. A new pricing policy, a new record format, or a different notification channel would all require editing the same class. This gives the class low cohesion and violates the Single Responsibility Principle.

## Exposed state and weak encapsulation

All six reservation fields are public and mutable. Other code can change `hours`, `facilityType`, or requester information directly, so the processor does not control its own state through a defined interface. The fields also mix three concepts: a requester, a facility, and a particular reservation. Encapsulating those concepts in separate objects would make their relationships and ownership clearer.

## Type decisions are built into the processing workflow

The facility type is represented by a string that `processReservation()` compares against `CLASSROOM`, `CONFERENCE_ROOM`, and `AUDITORIUM` to select a rate. The same method checks `requesterType` to choose discount factors. The processor therefore owns both the overall workflow and the details of two pricing decisions. Adding a facility category or changing the discount policy requires modifying the workflow, which makes extension harder and conflicts with the Open/Closed Principle.

## Business processing depends directly on technical details

The processor constructs `FileWriter`, hardcodes `reservations.txt` and the comma-separated record layout, writes directly to `System.out`, and calls `LocalDateTime.now()`. The high-level reservation workflow is coupled to storage, presentation, and time-access details. There is no repository or notifier interface through which these behaviors can be replaced. Even testing a price calculation involves a method that also performs file and console operations.

## Reservation concepts lack clear collaborators

There is no reservation object representing the requester, facility, duration, and calculated total together. Instead, one procedural method works on loose fields and local variables. There is also no separate owner for pricing, persistence, or notification. The result is a processor that performs the work of several domain and service objects instead of coordinating collaborators with focused responsibilities.

These are design problems even when the supplied program runs correctly. The main issue is how responsibilities, state, and dependencies are organized, rather than formatting or missing input checks.
