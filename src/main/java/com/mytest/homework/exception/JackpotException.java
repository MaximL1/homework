package com.mytest.homework.exception;

/**
 * Custom exception thrown for jackpot-related errors.
 */
public class JackpotException extends RuntimeException {
    public JackpotException(String message) {
        super(message);
    }

    public JackpotException(String message, Throwable cause) {
        super(message, cause);
    }
}
