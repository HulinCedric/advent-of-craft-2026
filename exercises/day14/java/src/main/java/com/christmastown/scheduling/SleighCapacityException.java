package com.christmastown.scheduling;

/**
 * Thrown when the sleigh team size is outside acceptable bounds.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class SleighCapacityException extends ReindeerSchedulingException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs with a message.
     *
     * @param message the detail message
     */
    public SleighCapacityException(String message) {
        super(message);
    }
}
