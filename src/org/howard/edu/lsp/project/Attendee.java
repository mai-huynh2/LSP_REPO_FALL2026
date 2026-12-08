package org.howard.edu.lsp.project;

/** Immutable record of a person eligible to attend events. */
public final class Attendee {
    private final String id, firstName, lastName, email;
    /** Creates an attendee record from validated information. */
    Attendee(String id, String firstName, String lastName, String email) {
        this.id = id; this.firstName = firstName; this.lastName = lastName; this.email = email;
    }
    /** Returns the unique attendee identifier. */
    public String getId() { return id; }
    /** Returns the first name. */
    public String getFirstName() { return firstName; }
    /** Returns the last name. */
    public String getLastName() { return lastName; }
    /** Returns the email address. */
    public String getEmail() { return email; }
}
