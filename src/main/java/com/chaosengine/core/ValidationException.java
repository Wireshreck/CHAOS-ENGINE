package com.chaosengine.core;

/** Thrown when a configuration value or modifier definition is invalid. */
public class ValidationException extends IllegalArgumentException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
