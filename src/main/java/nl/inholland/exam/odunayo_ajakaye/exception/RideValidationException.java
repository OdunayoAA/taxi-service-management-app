package nl.inholland.exam.odunayo_ajakaye.exception;

import org.springframework.http.HttpStatus;

public class RideValidationException extends RuntimeException {
    private final HttpStatus status;

    public RideValidationException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public RideValidationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
