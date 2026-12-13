package com.christmastown.scheduling;

/**
 * Base exception for all reindeer scheduling failures.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class ReindeerSchedulingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs with a message.
     *
     * @param message the detail message
     */
    public ReindeerSchedulingException(String message) {
        super(message);
    }

    /**
     * Constructs with a message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public ReindeerSchedulingException(String message, Throwable cause) {
        super(message, cause);
    }
}
