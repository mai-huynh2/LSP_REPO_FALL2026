package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Manages events, attendees and registrations in memory and enforces their shared rules. */
public final class EventRegistrationService {
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    private final Map<String, Registration> registrations = new LinkedHashMap<>();
    private final Clock clock;
    private long nextRegistration = 1;

    /** Creates an empty system using the local system clock. */
    public EventRegistrationService() { this(Clock.systemDefaultZone()); }
    /** Creates an empty system with a supplied clock for repeatable testing. */
    public EventRegistrationService(Clock clock) {
        if (clock == null) throw new EventRegistrationException("Clock is required.");
        this.clock = clock;
    }
    /** Creates an OPEN event if the caller has event-creation permission. */
    public synchronized Event createEvent(boolean authorized, String id, String name,
            String description, String location, LocalDateTime dateTime, int capacity) {
        if (!authorized) throw new EventRegistrationException("Event creation requires authorization.");
        id = required(id, "Event ID");
        if (events.containsKey(id)) throw new EventRegistrationException("Duplicate event ID: " + id);
        Event event = buildEvent(id, name, description, location, dateTime, capacity, EventStatus.OPEN);
        events.put(id, event);
        return event;
    }
    /** Retrieves an event by ID or throws if it does not exist. */
    public synchronized Event getEvent(String id) {
        Event event = events.get(id);
        if (event == null) throw new EventRegistrationException("Event not found: " + id);
        return event;
    }
    /** Returns a read-only list of all events. */
    public synchronized List<Event> getEvents() { return List.copyOf(events.values()); }
    /** Updates event details before its scheduled start, without reducing capacity below active registrations. */
    public synchronized Event updateEvent(String id, String name, String description,
            String location, LocalDateTime dateTime, int capacity) {
        Event old = getEvent(id);
        if (!LocalDateTime.now(clock).isBefore(old.getDateTime()))
            throw new EventRegistrationException("Event cannot be modified at or after its start.");
        if (capacity < activeCount(id))
            throw new EventRegistrationException("Capacity cannot be below active registrations.");
        Event event = buildEvent(id, name, description, location, dateTime, capacity, old.getStatus());
        events.put(id, event);
        return event;
    }
    /** Closes an OPEN event so that it accepts no new registrations. */
    public synchronized Event closeEvent(String id) {
        Event event = getEvent(id);
        if (event.getStatus() != EventStatus.OPEN)
            throw new EventRegistrationException("Only an OPEN event can be closed.");
        return changeStatus(event, EventStatus.CLOSED);
    }
    /** Cancels an OPEN or CLOSED event so that it accepts no new registrations. */
    public synchronized Event cancelEvent(String id) {
        Event event = getEvent(id);
        if (event.getStatus() == EventStatus.CANCELED)
            throw new EventRegistrationException("Event is already canceled.");
        return changeStatus(event, EventStatus.CANCELED);
    }
    /** Creates a new independent attendee record with a unique ID. */
    public synchronized Attendee createAttendee(String id, String firstName, String lastName, String email) {
        id = required(id, "Attendee ID");
        if (attendees.containsKey(id)) throw new EventRegistrationException("Duplicate attendee ID: " + id);
        email = required(email, "Email");
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new EventRegistrationException("Enter a valid email address.");
        Attendee attendee = new Attendee(id, required(firstName, "First name"), required(lastName, "Last name"), email);
        attendees.put(id, attendee);
        return attendee;
    }
    /** Retrieves an attendee by ID or throws if the attendee does not exist. */
    public synchronized Attendee getAttendee(String id) {
        Attendee attendee = attendees.get(id);
        if (attendee == null) throw new EventRegistrationException("Attendee not found: " + id);
        return attendee;
    }
    /** Returns a read-only list of all attendees. */
    public synchronized List<Attendee> getAttendees() { return List.copyOf(attendees.values()); }
    /** Registers an existing attendee for an existing OPEN event with space and no prior registration. */
    public synchronized Registration register(String attendeeId, String eventId) {
        getAttendee(attendeeId);
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.OPEN)
            throw new EventRegistrationException("Event is not OPEN.");
        for (Registration r : registrations.values()) {
            if (r.getAttendeeId().equals(attendeeId) && r.getEventId().equals(eventId))
                throw new EventRegistrationException("Attendee has already registered for this event.");
        }
        if (activeCount(eventId) >= event.getCapacity())
            throw new EventRegistrationException("Event is at capacity.");
        String id = "R" + nextRegistration++;
        Registration registration = new Registration(id, attendeeId, eventId,
                LocalDateTime.now(clock), RegistrationStatus.ACTIVE);
        registrations.put(id, registration);
        return registration;
    }
    /** Retrieves a registration including its current status. */
    public synchronized Registration getRegistration(String id) {
        Registration registration = registrations.get(id);
        if (registration == null) throw new EventRegistrationException("Registration not found: " + id);
        return registration;
    }
    /** Cancels an ACTIVE registration, retaining its record and releasing its seat. */
    public synchronized Registration cancelRegistration(String id) {
        Registration old = getRegistration(id);
        if (old.getStatus() != RegistrationStatus.ACTIVE)
            throw new EventRegistrationException("Registration is already canceled.");
        Registration updated = new Registration(id, old.getAttendeeId(), old.getEventId(),
                old.getTimestamp(), RegistrationStatus.CANCELED);
        registrations.put(id, updated);
        return updated;
    }
    /** Returns all registration records, including canceled records. */
    public synchronized List<Registration> getRegistrations() { return List.copyOf(registrations.values()); }
    /** Returns the number of unoccupied seats, regardless of event status. */
    public synchronized int getAvailableCapacity(String eventId) {
        return getEvent(eventId).getCapacity() - activeCount(eventId);
    }
    /** Returns attendees with ACTIVE registrations for the specified event. */
    public synchronized List<Attendee> getAttendeesForEvent(String eventId) {
        getEvent(eventId);
        List<Attendee> result = new ArrayList<>();
        for (Registration r : registrations.values()) {
            if (r.getEventId().equals(eventId) && r.getStatus() == RegistrationStatus.ACTIVE)
                result.add(getAttendee(r.getAttendeeId()));
        }
        return List.copyOf(result);
    }
    /** Returns events for which the attendee holds an ACTIVE registration. */
    public synchronized List<Event> getEventsForAttendee(String attendeeId) {
        getAttendee(attendeeId);
        List<Event> result = new ArrayList<>();
        for (Registration r : registrations.values()) {
            if (r.getAttendeeId().equals(attendeeId) && r.getStatus() == RegistrationStatus.ACTIVE)
                result.add(getEvent(r.getEventId()));
        }
        return List.copyOf(result);
    }
    /** Counts active registrations, excluding canceled records. */
    private int activeCount(String eventId) {
        int count = 0;
        for (Registration r : registrations.values())
            if (r.getEventId().equals(eventId) && r.getStatus() == RegistrationStatus.ACTIVE) count++;
        return count;
    }
    /** Validates required event details and creates an immutable snapshot. */
    private Event buildEvent(String id, String name, String description, String location,
            LocalDateTime dateTime, int capacity, EventStatus status) {
        if (dateTime == null) throw new EventRegistrationException("Event date and time are required.");
        if (capacity <= 0) throw new EventRegistrationException("Capacity must be positive.");
        return new Event(id, required(name, "Event name"), required(description, "Description"),
                required(location, "Location"), dateTime, capacity, status);
    }
    /** Stores a new event snapshot with the specified lifecycle state. */
    private Event changeStatus(Event old, EventStatus status) {
        Event event = new Event(old.getId(), old.getName(), old.getDescription(), old.getLocation(),
                old.getDateTime(), old.getCapacity(), status);
        events.put(old.getId(), event);
        return event;
    }
    /** Trims and validates a required text field. */
    private String required(String value, String field) {
        if (value == null || value.isBlank()) throw new EventRegistrationException(field + " is required.");
        return value.trim();
    }
}
