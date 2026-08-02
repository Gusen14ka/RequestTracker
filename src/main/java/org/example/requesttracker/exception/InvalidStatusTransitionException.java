package org.example.requesttracker.exception;

import org.example.requesttracker.domain.RequestStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(RequestStatus from, RequestStatus to) {
        super("Недопустимый переход статуса: " + from + " -> " + to);
    }
}
