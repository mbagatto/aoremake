package io.github.aoremake.shared.protocol;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

final class ProtocolBytes {

    static byte[] bytesOf(Message message) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ProtocolWriter(new DataOutputStream(bytes)).write(message);
        return bytes.toByteArray();
    }
}
