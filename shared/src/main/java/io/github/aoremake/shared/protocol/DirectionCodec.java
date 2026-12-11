package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * Lee y escribe una Direction con su código de 1 byte.
 * Centraliza la traducción de códigos inválidos a ProtocolException.
 */
final class DirectionCodec {
    private DirectionCodec() {}

    static Direction readFrom(DataInputStream in) throws IOException {
        int code = in.readUnsignedByte();
        try {
            return Direction.fromCode(code);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException("Código de dirección desconocido: " + code, e);
        }
    }

    static void writeTo(DataOutputStream out, Direction direction) throws IOException {
        out.writeByte(direction.code());
    }
}
