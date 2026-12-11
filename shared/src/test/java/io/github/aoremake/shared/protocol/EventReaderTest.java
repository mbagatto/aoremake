package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventReaderTest {

    @Test
    void rejectsAClientCommandOpcode() {
        byte[] bytes = {0x01, 0x04};   // MOVE RIGHT, un comando válido

        assertThatThrownBy(readerOf(bytes)::read).isInstanceOf(ProtocolException.class);
    }

    @Test
    void unknownOpcodeThrowsProtocolException() {
        byte[] bytes = {(byte) 0xFF};   // rango de eventos, sin asignar

        assertThatThrownBy(readerOf(bytes)::read).isInstanceOf(ProtocolException.class);
    }

    @Test
    void playerMovedEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerMovedEvent event = new PlayerMovedEvent(new PlayerId(7), new Pose(new Position(3, 5), Direction.RIGHT));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerMovedEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerMovedEvent event = new PlayerMovedEvent(new PlayerId(7), new Pose(new Position(3, 5), Direction.LEFT));

        // act&assert
        assertThat(ProtocolBytes.bytesOf(event)).isEqualTo(new byte[] {(byte) 0x81, 0, 0, 0, 7, 0, 3, 0, 5, 3});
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
        WelcomeEvent event = new WelcomeEvent(new PlayerId(8), new Pose(new Position(5, 5), Direction.DOWN));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void welcomeEventWritesTheCorrectBytes() throws IOException {
        // arrange
        WelcomeEvent event = new WelcomeEvent(new PlayerId(8), new Pose(new Position(3, 2), Direction.DOWN));

        // act&assert
        assertThat(ProtocolBytes.bytesOf(event)).isEqualTo(new byte[] {(byte) 0x80, 0, 0, 0, 8, 0, 3, 0, 2, 2});
    }

    @Test
    void playerSpawnedEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerSpawnedEvent event = new PlayerSpawnedEvent(new PlayerId(5), new Pose(new Position(4, 6), Direction.DOWN));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerSpawnedEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerSpawnedEvent event = new PlayerSpawnedEvent(new PlayerId(5), new Pose(new Position(6, 4), Direction.DOWN));

        // act&assert
        assertThat(ProtocolBytes.bytesOf(event)).isEqualTo(new byte[] {(byte) 0x82, 0, 0, 0, 5, 0, 6, 0, 4, 2});
    }

    @Test
    void playerLeftEventSurvivesTheRoundTrip() throws IOException {
        // arrange
        PlayerLeftEvent event = new PlayerLeftEvent(new PlayerId(10));

        // act&assert
        assertThat(roundTrip(event)).isEqualTo(event);
    }

    @Test
    void playerLeftEventWritesTheCorrectBytes() throws IOException {
        // arrange
        PlayerLeftEvent event = new PlayerLeftEvent(new PlayerId(10));

        // act&assert
        assertThat(ProtocolBytes.bytesOf(event)).isEqualTo(new byte[] {(byte) 0x83, 0, 0, 0, 10});
    }

    private EventReader readerOf(byte[] bytes) {
        return new EventReader(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    private ServerEvent roundTrip(ServerEvent original) throws IOException {
        return readerOf(ProtocolBytes.bytesOf(original)).read();
    }
}
