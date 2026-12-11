package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandReaderTest {

    @Test
    void rejectsAServerEventOpcode() {
        // arrange
        byte[] bytes = {(byte) 0x83, 0, 0, 0, 1};

        // act&assert
        assertThatThrownBy(readerOf(bytes)::read).isInstanceOf(ProtocolException.class);
    }

    @Test
    void moveCommandUsingRightDirectionWritesTheCorrectBytes() throws IOException {
        // arrange
        MoveCommand command = new MoveCommand(Direction.RIGHT);

        // act&assert
        assertThat(ProtocolBytes.bytesOf(command)).isEqualTo(new byte[] {0x01, 0x04});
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
    void unknownOpcodeThrowsProtocolException() {
        // arrange
        CommandReader reader = readerOf(new byte[] {0x7F});

        // act&assert
        assertThatThrownBy(reader::read)
            .isInstanceOf(ProtocolException.class);
    }

    @Test
    void unknownDirectionCodeThrowsProtocolException() {
        // arrange
        CommandReader reader = readerOf(new byte[] {0x01, 0x09});

        // act&assert
        assertThatThrownBy(reader::read)
            .isInstanceOf(ProtocolException.class)
            .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    private CommandReader readerOf(byte[] bytes) {
        return new CommandReader(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    private ClientCommand roundTrip(ClientCommand original) throws IOException {
        return readerOf(ProtocolBytes.bytesOf(original)).read();
    }
}
