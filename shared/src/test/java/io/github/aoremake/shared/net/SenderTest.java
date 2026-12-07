package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.MoveCommand;
import io.github.aoremake.shared.protocol.ProtocolWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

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

        ByteArrayOutputStream sent = new ByteArrayOutputStream();
        Sender sender = new Sender(new ProtocolWriter(new DataOutputStream(sent)), queue);

        // act
        sender.start();
        sender.join();

        // assert
        assertThat(sender.isAlive()).isFalse();
        assertThat(sent.toByteArray()).isEqualTo(bytesOf(first, second));
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void stopWakesUpASenderBlockedInPop() {
        // arrange
        Queue<Message> queue = new Queue<>(5);
        ByteArrayOutputStream sent = new ByteArrayOutputStream();
        Sender sender = new Sender(new ProtocolWriter(new DataOutputStream(sent)), queue);
        sender.start();
        queue.push(new MoveCommand(Direction.RIGHT));
        waitUntilSomethingIsSent(sent);

        // act
        sender.stop();
        sender.join();

        // assert
        assertThat(sender.isAlive()).isFalse();
    }

    private byte[] bytesOf(Message... messages) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(bytes));
        for (Message message : messages) {
            writer.write(message);
        }
        return bytes.toByteArray();
    }

    private void waitUntilSomethingIsSent(ByteArrayOutputStream sent) {
        while (sent.size() == 0) {
            Thread.onSpinWait();
        }
    }
}
