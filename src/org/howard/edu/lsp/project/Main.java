package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/** Optional driver that demonstrates the core service without a graphical interface. */
public final class Main {
    /** Prevents instantiation of the driver. */
    private Main() { }
    /** Runs a small example using fictional data; arguments are not required. */
    public static void main(String[] args) {
        System.out.println("Welcome to the Howard University Event Registration System!");
        EventRegistrationService service = new EventRegistrationService();
        Event event = service.createEvent(true, "E1", "Student Workshop", "Campus workshop",
                "Student Center", LocalDateTime.now().plusDays(7), 2);
        Attendee attendee = service.createAttendee("A1", "Sample", "Student", "student@example.com");
        Registration registration = service.register(attendee.getId(), event.getId());
        System.out.println("Event: " + event.getName());
        System.out.println("Registration: " + registration.getId() + " (" + registration.getStatus() + ")");
        System.out.println("Available seats: " + service.getAvailableCapacity(event.getId()));
        service.cancelRegistration(registration.getId());
        System.out.println("Available seats after cancellation: " + service.getAvailableCapacity(event.getId()));
    }
}
