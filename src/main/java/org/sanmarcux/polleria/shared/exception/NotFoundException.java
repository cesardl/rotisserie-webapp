package org.sanmarcux.polleria.shared.exception;

/** The message is shown to users. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
