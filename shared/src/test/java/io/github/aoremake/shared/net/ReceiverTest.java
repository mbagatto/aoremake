package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.MessageReader;
import io.github.aoremake.shared.protocol.MoveCommand;
import io.github.aoremake.shared.protocol.ProtocolException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.EOFException;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReceiverTest {

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void readsEveryMessageAndStopsAtTheEndOfTheStream() throws IOException {
        // arrange
        Message first = new MoveCommand(Direction.UP);
        Message second = new MoveCommand(Direction.LEFT);
        Queue<Message> queue = new Queue<>(5);
        MessageReader<Message> reader = mock();
        when(reader.read())
            .thenReturn(first, second)
            .thenThrow(new EOFException());
        Receiver<Message> receiver = new Receiver<>(reader, queue);

        // act
        receiver.start();
        receiver.join();

        // assert
        assertThat(receiver.isAlive()).isFalse();
        assertThat(queue.tryPop()).contains(first);
        assertThat(queue.tryPop()).contains(second);
        assertThat(queue.tryPop()).isEmpty();
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void invalidDataStopsTheReceiver() throws IOException {
        // arrange
        Queue<Message> queue = new Queue<>(5);
        MessageReader<Message> reader = mock();
        when(reader.read()).thenThrow(new ProtocolException("Opcode desconocido"));
        Receiver<Message> receiver = new Receiver<>(reader, queue);

        // act
        receiver.start();
        receiver.join();

        // assert
        assertThat(receiver.isAlive()).isFalse();
        assertThat(queue.tryPop()).isEmpty();
    }
}
