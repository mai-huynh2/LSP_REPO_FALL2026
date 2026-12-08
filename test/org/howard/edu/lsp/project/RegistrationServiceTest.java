package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.util.List;

/** Tests registration rules, capacity, cancellation and queries. */
class RegistrationServiceTest {
    private EventRegistrationService service;
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 1, 12, 0);
    /** Creates a clean system with a fixed clock for every test. */
    @BeforeEach
    void setUp() {
        service = new EventRegistrationService(Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC));
        service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        service.createAttendee("A1", "Ada", "Jones", "ada@example.com");
        service.createAttendee("A2", "Ben", "Smith", "ben@example.com");
        service.createAttendee("A3", "Cam", "Lee", "cam@example.com");
    }
    /** Verifies association, identifier, timestamp, status and capacity. */
    @Test
    void registerSuccess() {
        Registration r = service.register("A1", "E1");
        assertNotNull(r.getId());
        assertEquals("A1", r.getAttendeeId());
        assertEquals("E1", r.getEventId());
        assertEquals(now, r.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
        assertSame(r, service.getRegistration(r.getId()));
        assertEquals(List.of(r), service.getRegistrations());
        assertEquals(1, service.getAvailableCapacity("E1"));
    }
    /** Requires existing events and attendees. */
    @Test
    void missingRecords() {
        assertThrows(EventRegistrationException.class, () -> service.register("missing", "E1"));
        assertThrows(EventRegistrationException.class, () -> service.register("A1", "missing"));
        assertTrue(service.getRegistrations().isEmpty());
    }
    /** Rejects a second registration for the same attendee and event. */
    @Test
    void duplicateRegistration() {
        service.register("A1", "E1");
        assertThrows(EventRegistrationException.class, () -> service.register("A1", "E1"));
        assertEquals(1, service.getRegistrations().size());
    }
    /** Allows the last seat and rejects any registration beyond capacity. */
    @Test
    void fullCapacity() {
        Registration a = service.register("A1", "E1");
        Registration b = service.register("A2", "E1");
        assertNotEquals(a.getId(), b.getId());
        assertEquals(0, service.getAvailableCapacity("E1"));
        assertThrows(EventRegistrationException.class, () -> service.register("A3", "E1"));
        assertEquals(2, service.getRegistrations().size());
    }
    /** Rejects registration for a closed event. */
    @Test
    void closedEvent() {
        service.closeEvent("E1");
        assertThrows(EventRegistrationException.class, () -> service.register("A1", "E1"));
        assertTrue(service.getRegistrations().isEmpty());
    }
    /** Rejects registration for a canceled event. */
    @Test
    void canceledEvent() {
        service.cancelEvent("E1");
        assertThrows(EventRegistrationException.class, () -> service.register("A1", "E1"));
        assertTrue(service.getRegistrations().isEmpty());
    }
    /** Retains cancellation history and frees a seat for another attendee. */
    @Test
    void cancelRestoresCapacity() {
        Registration r = service.register("A1", "E1");
        service.register("A2", "E1");
        Registration c = service.cancelRegistration(r.getId());
        assertEquals(RegistrationStatus.CANCELED, c.getStatus());
        assertEquals(r.getTimestamp(), c.getTimestamp());
        assertEquals(r.getId(), c.getId());
        assertSame(c, service.getRegistration(r.getId()));
        assertEquals(1, service.getAvailableCapacity("E1"));
        service.register("A3", "E1");
        assertEquals(0, service.getAvailableCapacity("E1"));
        assertEquals(3, service.getRegistrations().size());
    }
    /** Rejects missing or already canceled registrations. */
    @Test
    void cancelInvalid() {
        assertThrows(EventRegistrationException.class, () -> service.getRegistration("missing"));
        assertThrows(EventRegistrationException.class, () -> service.cancelRegistration("missing"));
        Registration r = service.register("A1", "E1");
        service.cancelRegistration(r.getId());
        assertThrows(EventRegistrationException.class, () -> service.cancelRegistration(r.getId()));
    }
    /** Enforces the one-registration-per-pair interpretation after cancellation. */
    @Test
    void noRepeatAfterCancel() {
        Registration r = service.register("A1", "E1");
        service.cancelRegistration(r.getId());
        assertThrows(EventRegistrationException.class, () -> service.register("A1", "E1"));
        assertEquals(2, service.getAvailableCapacity("E1"));
    }
    /** Returns active attendees only and excludes other events. */
    @Test
    void attendeesForEvent() {
        Registration r = service.register("A1", "E1");
        service.register("A2", "E1");
        service.createEvent(true, "E2", "W", "D", "H", now.plusDays(1), 2);
        service.register("A3", "E2");
        service.cancelRegistration(r.getId());
        assertEquals(List.of(service.getAttendee("A2")), service.getAttendeesForEvent("E1"));
        assertThrows(EventRegistrationException.class, () -> service.getAttendeesForEvent("missing"));
    }
    /** Returns active registrations across multiple events. */
    @Test
    void eventsForAttendee() {
        Registration r = service.register("A1", "E1");
        Event e = service.createEvent(true, "E2", "W", "D", "H", now.plusDays(1), 2);
        service.register("A1", "E2");
        assertEquals(2, service.getEventsForAttendee("A1").size());
        service.cancelRegistration(r.getId());
        assertEquals(List.of(e), service.getEventsForAttendee("A1"));
        assertTrue(service.getEventsForAttendee("A2").isEmpty());
        assertThrows(EventRegistrationException.class, () -> service.getEventsForAttendee("missing"));
    }
    /** Rejects reducing capacity below registrations and permits the exact boundary. */
    @Test
    void capacityUpdate() {
        service.register("A1", "E1");
        service.register("A2", "E1");
        assertThrows(EventRegistrationException.class, () -> service.updateEvent("E1", "N", "D", "L", now.plusDays(2), 1));
        assertEquals(2, service.getEvent("E1").getCapacity());
        assertEquals(0, service.getAvailableCapacity("E1"));
        service.updateEvent("E1", "N", "D", "L", now.plusDays(2), 2);
        assertEquals(0, service.getAvailableCapacity("E1"));
        service.updateEvent("E1", "N", "D", "L", now.plusDays(2), 3);
        assertEquals(1, service.getAvailableCapacity("E1"));
    }
    /** Returns empty read-only results and rejects unknown capacity lookups. */
    @Test
    void emptyAndReadOnlyQueries() {
        assertTrue(service.getAttendeesForEvent("E1").isEmpty());
        assertTrue(service.getEventsForAttendee("A1").isEmpty());
        assertEquals(2, service.getAvailableCapacity("E1"));
        assertThrows(EventRegistrationException.class, () -> service.getAvailableCapacity("missing"));
        service.register("A1", "E1");
        assertThrows(UnsupportedOperationException.class, () -> service.getRegistrations().clear());
        assertThrows(UnsupportedOperationException.class, () -> service.getAttendeesForEvent("E1").clear());
        assertThrows(UnsupportedOperationException.class, () -> service.getEventsForAttendee("A1").clear());
    }
}
