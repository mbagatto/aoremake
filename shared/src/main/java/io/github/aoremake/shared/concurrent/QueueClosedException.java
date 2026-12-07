package io.github.aoremake.shared.concurrent;

public class QueueClosedException extends RuntimeException {
    public QueueClosedException(String message) { super(message); }
}
