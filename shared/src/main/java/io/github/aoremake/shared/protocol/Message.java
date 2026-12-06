package io.github.aoremake.shared.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

public interface Message {
    int opcode();
    void writeTo(DataOutputStream out) throws IOException;
}
