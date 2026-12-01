package com.laundrylink.bl.exception;

/** Wraps JDBC errors so controllers can report them without leaking SQL details. */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message, Throwable cause) { super(message, cause); }
}
