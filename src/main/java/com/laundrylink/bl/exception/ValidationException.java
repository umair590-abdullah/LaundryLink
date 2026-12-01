package com.laundrylink.bl.exception;

/** A friendly error caused by data that does not meet a business rule. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}
