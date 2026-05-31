package io.github.josephkelly31;

public class BigNetException extends Exception {
    public BigNetException(String message) {
        super(message);
    }

    public BigNetException(String message, Throwable cause) {
        super(message, cause);
    }
}