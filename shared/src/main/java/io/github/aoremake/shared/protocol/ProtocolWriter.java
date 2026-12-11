package io.github.aoremake.shared.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

public class ProtocolWriter {
    private final DataOutputStream out;

    public ProtocolWriter(DataOutputStream out) {
        this.out = out;
    }

    public void write(Message message) throws IOException {
        out.writeByte(message.opcode());
        message.writeTo(out);
        out.flush();
    }
}
