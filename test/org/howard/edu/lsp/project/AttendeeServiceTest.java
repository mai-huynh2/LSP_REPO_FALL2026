package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.util.List;

/** Tests independent attendee records and validation. */
class AttendeeServiceTest {
    private EventRegistrationService service;
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 1, 12, 0);
    /** Creates a clean system with a fixed clock for every test. */
    @BeforeEach
    void setUp() {
        service = new EventRegistrationService(Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC));

    }
    /** Verifies attendee attributes and retrieval. */
    @Test
    void createAndRetrieve() {
        Attendee a = service.createAttendee("A1", "Ada", "Jones", "ada@example.com");
        assertEquals("A1", a.getId());
        assertEquals("Ada", a.getFirstName());
        assertEquals("Jones", a.getLastName());
        assertEquals("ada@example.com", a.getEmail());
        assertSame(a, service.getAttendee("A1"));
        assertEquals(List.of(a), service.getAttendees());
    }
    /** Rejects duplicate attendee identifiers. */
    @Test
    void duplicateId() {
        Attendee a = service.createAttendee("A1", "Ada", "Jones", "ada@example.com");
        assertThrows(EventRegistrationException.class, () -> service.createAttendee("A1", "Other", "Name", "other@example.com"));
        assertSame(a, service.getAttendee("A1"));
    }
    /** Rejects blank identifiers, names and invalid email. */
    @Test
    void invalidAttendee() {
        assertThrows(EventRegistrationException.class, () -> service.createAttendee(" ", "A", "B", "a@b.com"));
        assertThrows(EventRegistrationException.class, () -> service.createAttendee("A1", "", "B", "a@b.com"));
        assertThrows(EventRegistrationException.class, () -> service.createAttendee("A1", "A", null, "a@b.com"));
        assertThrows(EventRegistrationException.class, () -> service.createAttendee("A1", "A", "B", "invalid"));
        assertTrue(service.getAttendees().isEmpty());
    }
    /** Rejects lookup for an unknown attendee. */
    @Test
    void unknownAttendee() {
        assertThrows(EventRegistrationException.class, () -> service.getAttendee("missing"));
    }
    /** Prevents external changes to attendee collection. */
    @Test
    void readOnlyAttendees() {
        service.createAttendee("A1", "Ada", "Jones", "ada@example.com");
        assertThrows(UnsupportedOperationException.class, () -> service.getAttendees().clear());
    }
}
