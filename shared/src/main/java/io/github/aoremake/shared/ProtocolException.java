package io.github.aoremake.shared;

import java.io.IOException;

public class ProtocolException extends IOException {
    public ProtocolException(String message) {
        super(message);
    }

    public ProtocolException(String message, Exception cause) { super(message, cause); }
}
