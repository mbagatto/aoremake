package io.github.aoremake.shared.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/*
 * Cualquier mensaje del protocolo, en cualquier dirección.
 * Sabe su opcode y cómo escribir sus datos; el ProtocolWriter escribe el opcode.
 */
public interface Message {
    int opcode();
    void writeTo(DataOutputStream out) throws IOException;
}
