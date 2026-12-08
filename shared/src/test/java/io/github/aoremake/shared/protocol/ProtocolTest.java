package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;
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

    @Test
    void playerMovedEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerMovedEvent event = new PlayerMovedEvent(7, new Position(3, 5), Direction.RIGHT);

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerMovedEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerMovedEvent event = new PlayerMovedEvent(7, new Position(3, 5), Direction.LEFT);

        // act&assert
        assertThat(bytesOf(event)).isEqualTo(new byte[] {(byte) 0x81, 0, 0, 0, 7, 0, 3, 0, 5, 3});
    }

    @Test
    void playerMovedWithAnUnknownDirectionCodeThrowsProtocolException() {
        // arrange
        byte[] bytes = {
            (byte) 0x81,    // opcode PLAYER_MOVED
            0, 0, 0, 7,     // playerId = 7
            0, 3, 0, 5,     // position = (3, 5)
            9               // código de dirección que no existe
        };

        // act&assert
        assertThatThrownBy(() -> readerOf(bytes).read())
            .isInstanceOf(ProtocolException.class)
            .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void welcomeEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        WelcomeEvent event = new WelcomeEvent(8, new Position(5, 5));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void welcomeEventWritesTheCorrectBytes() throws IOException {
        // arrange
        WelcomeEvent event = new WelcomeEvent(8, new Position(3, 2));

        // act&assert
        assertThat(bytesOf(event)).isEqualTo(new byte[] {(byte) 0x80, 0, 0, 0, 8, 0, 3, 0, 2});
    }

    @Test
    void playerSpawnedEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerSpawnedEvent event = new PlayerSpawnedEvent(5, new Position(4, 6));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerSpawnedEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerSpawnedEvent event = new PlayerSpawnedEvent(5, new Position(6, 4));

        // act&assert
        assertThat(bytesOf(event)).isEqualTo(new byte[] {(byte) 0x82, 0, 0, 0, 5, 0, 6, 0, 4});
    }

    @Test
    void playerLeftEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerLeftEvent event = new PlayerLeftEvent(10);

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerLeftEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerLeftEvent event = new PlayerLeftEvent(10);

        // act&assert
        assertThat(bytesOf(event)).isEqualTo(new byte[] {(byte) 0x83, 0, 0, 0, 10});
    }
}
