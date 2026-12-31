package org.sanmarcux.polleria.shared.exception;

/** The request is valid but clashes with the current data. The message is shown to users. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
