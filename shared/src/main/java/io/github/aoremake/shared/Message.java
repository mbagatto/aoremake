package io.github.aoremake.shared;

import java.io.DataOutputStream;
import java.io.IOException;

public interface Message {
    int opcode();
    void writeTo(DataOutputStream stream) throws IOException;
}
