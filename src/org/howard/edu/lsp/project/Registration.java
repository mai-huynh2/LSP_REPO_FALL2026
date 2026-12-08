package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/** Immutable record linking exactly one attendee to exactly one event by ID. */
public final class Registration {
    private final String id, attendeeId, eventId;
    private final LocalDateTime timestamp;
    private final RegistrationStatus status;
    /** Creates a registration snapshot with its original timestamp. */
    Registration(String id, String attendeeId, String eventId,
                 LocalDateTime timestamp, RegistrationStatus status) {
        this.id = id; this.attendeeId = attendeeId; this.eventId = eventId;
        this.timestamp = timestamp; this.status = status;
    }
    /** Returns the unique registration identifier. */
    public String getId() { return id; }
    /** Returns the associated attendee identifier. */
    public String getAttendeeId() { return attendeeId; }
    /** Returns the associated event identifier. */
    public String getEventId() { return eventId; }
    /** Returns the original registration timestamp. */
    public LocalDateTime getTimestamp() { return timestamp; }
    /** Returns the current registration status. */
    public RegistrationStatus getStatus() { return status; }
}
