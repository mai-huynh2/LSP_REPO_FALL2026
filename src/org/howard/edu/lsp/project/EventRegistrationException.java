package org.howard.edu.lsp.project;

/** Indicates that an operation violates an application rule. */
public class EventRegistrationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /** Creates an exception with an explanation of the invalid operation. */
    public EventRegistrationException(String message) { super(message); }
}
