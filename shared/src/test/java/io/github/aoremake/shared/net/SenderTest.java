package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.MoveCommand;
import io.github.aoremake.shared.protocol.ProtocolWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.InOrder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SenderTest {

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void sendsEveryQueuedMessageAndStopsWhenTheQueueIsClosed() throws IOException {
        // arrange
        Message first = new MoveCommand(Direction.UP);
        Message second = new MoveCommand(Direction.LEFT);
        Queue<Message> queue = new Queue<>(5);
        queue.push(first);
        queue.push(second);
        queue.close();

        ProtocolWriter writer = mock(ProtocolWriter.class);
        Sender<Message> sender = new Sender<>(writer, queue);

        // act
        sender.start();
        sender.join();

        // assert
        assertThat(sender.isAlive()).isFalse();
        InOrder inOrder = inOrder(writer);
        inOrder.verify(writer).write(first);
        inOrder.verify(writer).write(second);
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void stopWakesUpASenderBlockedInPop() throws IOException {
        // arrange
        Queue<Message> queue = new Queue<>(5);
        ProtocolWriter writer = mock(ProtocolWriter.class);
        Sender<Message> sender = new Sender<>(writer, queue);
        Message message = new MoveCommand(Direction.RIGHT);
        sender.start();
        queue.push(message);
        verify(writer, timeout(1000)).write(message);

        // act
        sender.stop();
        sender.join();

        // assert
        assertThat(sender.isAlive()).isFalse();
    }
}
