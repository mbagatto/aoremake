package io.github.aoremake.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProtocolTest {

    private ProtocolReader readerOf(byte[] bytes) {
        return new ProtocolReader(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    private byte[] bytesOf(Message message) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ProtocolWriter(new DataOutputStream(bytes)).write(message);
        return bytes.toByteArray();
    }

    private Message roundTrip(Message original) throws IOException {
        return readerOf(bytesOf(original)).read();
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void moveCommandSurvivesTheRoundTrip(Direction direction) throws IOException {
        // arrange
        MoveCommand original = new MoveCommand(direction);

        // act&assert
        assertThat(roundTrip(original)).isEqualTo(original);
    }

    @Test
    void moveCommandUsingRightDirectionWritesTheCorrectBytes() throws IOException {
        // arrange
        MoveCommand command = new MoveCommand(Direction.RIGHT);

        // act&assert
        assertThat(bytesOf(command)).isEqualTo(new byte[] {0x01, 0x04});
    }

    @Test
    void unknownOpcodeThrowsProtocolException() {
        // arrange
        ProtocolReader reader = readerOf(new byte[] {0x7F});

        // act&assert
        assertThatThrownBy(reader::read)
            .isInstanceOf(ProtocolException.class);
    }

    @Test
    void unknownDirectionCodeThrowsProtocolException() {
        // arrange
        ProtocolReader reader = readerOf(new byte[] {0x01, 0x09});

        // act&assert
        assertThatThrownBy(reader::read).
            isInstanceOf(ProtocolException.class);
    }
}
