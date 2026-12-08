package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/** Immutable snapshot of a university-sponsored event. */
public final class Event {
    private final String id, name, description, location;
    private final LocalDateTime dateTime;
    private final int capacity;
    private final EventStatus status;

    /** Creates an event snapshot; the service validates event information. */
    Event(String id, String name, String description, String location,
          LocalDateTime dateTime, int capacity, EventStatus status) {
        this.id = id; this.name = name; this.description = description;
        this.location = location; this.dateTime = dateTime;
        this.capacity = capacity; this.status = status;
    }
    /** Returns the unique event identifier. */
    public String getId() { return id; }
    /** Returns the event name. */
    public String getName() { return name; }
    /** Returns the event description. */
    public String getDescription() { return description; }
    /** Returns the event location. */
    public String getLocation() { return location; }
    /** Returns the scheduled date and time. */
    public LocalDateTime getDateTime() { return dateTime; }
    /** Returns the maximum attendee capacity. */
    public int getCapacity() { return capacity; }
    /** Returns the current event status. */
    public EventStatus getStatus() { return status; }
}
