package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.util.List;

/** Tests event lifecycle, validation and authorization. */
class EventServiceTest {
    private EventRegistrationService service;
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 1, 12, 0);
    /** Creates a clean system with a fixed clock for every test. */
    @BeforeEach
    void setUp() {
        service = new EventRegistrationService(Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC));

    }
    /** Verifies all event attributes and retrieval. */
    @Test
    void createAndRetrieve() {
        Event e = service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        assertEquals("E1", e.getId());
        assertEquals("Workshop", e.getName());
        assertEquals("Description", e.getDescription());
        assertEquals("Hall", e.getLocation());
        assertEquals(now.plusDays(1), e.getDateTime());
        assertEquals(2, e.getCapacity());
        assertEquals(EventStatus.OPEN, e.getStatus());
        assertSame(e, service.getEvent("E1"));
        assertEquals(List.of(e), service.getEvents());
    }
    /** Rejects event creation without authorization. */
    @Test
    void unauthorizedCreate() {
        assertThrows(EventRegistrationException.class, () -> service.createEvent(false, "E1", "W", "D", "H", now, 1));
        assertTrue(service.getEvents().isEmpty());
    }
    /** Rejects a duplicate event ID without replacing the original. */
    @Test
    void duplicateId() {
        Event e = service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        assertThrows(EventRegistrationException.class, () -> service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2));
        assertSame(e, service.getEvent("E1"));
    }
    /** Rejects missing details and nonpositive capacity. */
    @Test
    void invalidFields() {
        assertThrows(EventRegistrationException.class, () -> service.createEvent(true, "E1", " ", "D", "H", now, 1));
        assertThrows(EventRegistrationException.class, () -> service.createEvent(true, "E1", "W", "D", "H", null, 1));
        assertThrows(EventRegistrationException.class, () -> service.createEvent(true, "E1", "W", "D", "H", now, 0));
        assertThrows(EventRegistrationException.class, () -> service.createEvent(true, "E1", "W", "D", "H", now, -1));
        assertTrue(service.getEvents().isEmpty());
    }
    /** Rejects retrieval and lifecycle operations for missing events. */
    @Test
    void unknownEvent() {
        assertThrows(EventRegistrationException.class, () -> service.getEvent("missing"));
        assertThrows(EventRegistrationException.class, () -> service.closeEvent("missing"));
        assertThrows(EventRegistrationException.class, () -> service.cancelEvent("missing"));
        assertThrows(EventRegistrationException.class, () -> service.updateEvent("missing", "N", "D", "L", now, 1));
    }
    /** Allows event updates before the scheduled start. */
    @Test
    void updateBeforeStart() {
        service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        Event e = service.updateEvent("E1", "New", "New description", "New hall", now.plusDays(2), 3);
        assertEquals("New", e.getName());
        assertEquals("New description", e.getDescription());
        assertEquals("New hall", e.getLocation());
        assertEquals(now.plusDays(2), e.getDateTime());
        assertEquals(3, e.getCapacity());
        assertEquals(EventStatus.OPEN, e.getStatus());
        assertSame(e, service.getEvent("E1"));
    }
    /** Rejects modification at the exact start time and after it. */
    @Test
    void updateAtOrAfterStart() {
        service.createEvent(true, "E1", "W", "D", "H", now, 1);
        service.createEvent(true, "E2", "W", "D", "H", now.minusMinutes(1), 1);
        assertThrows(EventRegistrationException.class, () -> service.updateEvent("E1", "N", "D", "L", now.plusDays(1), 1));
        assertThrows(EventRegistrationException.class, () -> service.updateEvent("E2", "N", "D", "L", now.plusDays(1), 1));
    }
    /** Closes an open event and rejects a second closure. */
    @Test
    void closeEvent() {
        service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        assertEquals(EventStatus.CLOSED, service.closeEvent("E1").getStatus());
        assertEquals(EventStatus.CLOSED, service.getEvent("E1").getStatus());
        assertThrows(EventRegistrationException.class, () -> service.closeEvent("E1"));
    }
    /** Cancels open and closed events and rejects invalid transitions. */
    @Test
    void cancelEvent() {
        service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        service.createEvent(true, "E2", "W", "D", "H", now.plusDays(1), 1);
        service.closeEvent("E2");
        assertEquals(EventStatus.CANCELED, service.cancelEvent("E1").getStatus());
        assertEquals(EventStatus.CANCELED, service.cancelEvent("E2").getStatus());
        assertThrows(EventRegistrationException.class, () -> service.cancelEvent("E1"));
        assertThrows(EventRegistrationException.class, () -> service.closeEvent("E1"));
    }
    /** Prevents callers from modifying the event list. */
    @Test
    void readOnlyEvents() {
        service.createEvent(true, "E1", "Workshop", "Description", "Hall", now.plusDays(1), 2);
        assertThrows(UnsupportedOperationException.class, () -> service.getEvents().clear());
    }
}
