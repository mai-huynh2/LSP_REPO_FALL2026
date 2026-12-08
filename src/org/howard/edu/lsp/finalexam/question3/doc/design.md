# Question 3 Part B: CRC cards

Ngoc-Mai Huynh

## Card 1

**Class:** ReservationService

**Responsibilities:** Coordinate one reservation request. Ask `FacilityCatalog` for the requested facility, ask `PricingPolicy` for the total, and create a `Reservation` from the request details and total. Ask `ConfirmationPrinter` to print the confirmation, attempt to save through `ReservationRepository`, and ask `ReservationNotifier` to announce the confirmation. Obtain the processing time through an injected `java.time.Clock` and print the final timestamp through the printer. Preserve the original sequence: confirmation, file append, notification, processing-time output. If saving raises `IOException`, report it using the original stack-trace behavior and continue to the notification and timestamp, as the supplied implementation does.

**Collaborators:** Requester, FacilityCatalog, Facility, PricingPolicy, Reservation, ReservationRepository, ReservationNotifier, ConfirmationPrinter, java.time.Clock.

## Card 2

**Class:** Requester

**Responsibilities:** Keep a requester's name, email address, and requester category together behind private fields. Provide read access for pricing, confirmation, storage, and notification. Use constructor-initialized values so the details of a submitted request are not changed directly by outside code.

**Collaborators:** Reservation, PricingPolicy, StandardPricingPolicy, ConfirmationPrinter, FileReservationRepository, ConsoleReservationNotifier.

## Card 3

**Class:** Facility

**Responsibilities:** Represent the requested facility's name, category, and hourly rate using private, constructor-initialized fields. Provide the details needed to calculate a charge and identify the facility in confirmation output and saved records.

**Collaborators:** FacilityCatalog, Reservation, PricingPolicy, StandardPricingPolicy, ConfirmationPrinter, FileReservationRepository.

## Card 4

**Class:** FacilityCatalog

**Responsibilities:** Keep the supported facility categories and rates in a private lookup map. Initially register the exact keys `CLASSROOM`, `CONFERENCE_ROOM`, and `AUDITORIUM` with hourly rates 50.0, 100.0, and 250.0. Resolve a category and supplied facility name into a `Facility`. Preserve the original case-sensitive category lookup and throw `IllegalArgumentException("Unsupported facility type")` for an unsupported category. Allow application setup to register an additional category and rate without editing the reservation workflow.

**Collaborators:** Facility, ReservationService.

## Card 5

**Class:** Reservation

**Responsibilities:** Keep the requester, facility, hours, and calculated total together as one reservation. Use private, constructor-initialized fields and provide read access to collaborators. Represent the values used for the confirmation and saved record without performing console or file operations.

**Collaborators:** Requester, Facility, ReservationService, ReservationRepository, FileReservationRepository, ReservationNotifier, ConsoleReservationNotifier, ConfirmationPrinter.

## Card 6

**Class:** PricingPolicy (interface)

**Responsibilities:** Define the operation for calculating a reservation total from a requester, facility, and number of hours. Allow the workflow to use pricing behavior without depending on one concrete rule implementation.

**Collaborators:** Requester, Facility, ReservationService, StandardPricingPolicy.

## Card 7

**Class:** StandardPricingPolicy

**Responsibilities:** Implement `PricingPolicy`. Calculate `facility.hourlyRate × hours`, then apply the requester factor. Keep the factors in a private lookup map with exact keys `STUDENT` mapped to 0.50 and `FACULTY` mapped to 0.75. Use 1.0 for other requester categories, matching the supplied code. Preserve the original arithmetic and zero or negative duration behavior. Allow setup to register a category's factor without changing `ReservationService`.

**Collaborators:** PricingPolicy, Requester, Facility, ReservationService.

## Card 8

**Class:** ReservationRepository (interface)

**Responsibilities:** Define an operation for saving a reservation. Keep the workflow independent of a particular storage mechanism. Make an unsuccessful save visible to the caller so the service can preserve the original error-handling sequence.

**Collaborators:** Reservation, ReservationService, FileReservationRepository.

## Card 9

**Class:** FileReservationRepository

**Responsibilities:** Implement `ReservationRepository`. Append records to the configured file, initially `reservations.txt`. Own the `FileWriter` and serialization details. Preserve the original line layout: requester name, facility name, hours, and total separated by commas and followed by `\n`. Close the writer after each operation and let `IOException` reach the service for reporting.

**Collaborators:** ReservationRepository, Reservation, Requester, Facility, ReservationService.

## Card 10

**Class:** ReservationNotifier (interface)

**Responsibilities:** Define the operation for notifying the requester about a reservation. Allow the notification mechanism to vary independently of pricing and storage.

**Collaborators:** Reservation, ReservationService, ConsoleReservationNotifier.

## Card 11

**Class:** ConsoleReservationNotifier

**Responsibilities:** Implement `ReservationNotifier`. Preserve the supplied program's notification behavior by printing `Sending confirmation to ` followed by the requester's email address. It does not send a real email, since the original program only prints a notification message.

**Collaborators:** ReservationNotifier, Reservation, Requester, ReservationService.

## Card 12

**Class:** ConfirmationPrinter

**Responsibilities:** Own the console presentation. Print the original confirmation heading and the `Requester: `, `Facility: `, `Hours: `, and `Total: $` lines using the reservation's details. Also print `Reservation processed at ` followed by the supplied processing time. Keep the original numeric string conversion and output order; do not add currency rounding.

**Collaborators:** Reservation, Requester, Facility, ReservationService.

## Object setup

Application setup creates the configured catalog, pricing policy, file repository, notifier, printer, and clock, and passes them to `ReservationService`. The service depends on the pricing, repository, and notifier interfaces. The standard objects preserve the supplied behavior; alternative implementations can be provided without changing the reservation data objects.
