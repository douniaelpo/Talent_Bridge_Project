package com.talentbridge.exception;

public class TransitionNotAllowed extends RuntimeException {
    public TransitionNotAllowed(String message) {
        super(message);
    }
}
