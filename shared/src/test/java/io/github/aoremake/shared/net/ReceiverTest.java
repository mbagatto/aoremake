package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.MoveCommand;
import io.github.aoremake.shared.protocol.ProtocolReader;
import io.github.aoremake.shared.protocol.ProtocolWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.*;

import static org.assertj.core.api.Assertions.assertThat;

class ReceiverTest {

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void readsEveryMessageAndStopsAtTheEndOfTheStream() throws IOException {
        // arrange
        Message first = new MoveCommand(Direction.UP);
        Message second = new MoveCommand(Direction.LEFT);
        Queue<Message> queue = new Queue<>(5);

        ByteArrayInputStream incoming = new ByteArrayInputStream(bytesOf(first, second));
        Receiver receiver = new Receiver(new ProtocolReader(new DataInputStream(incoming)), queue);

        // act
        receiver.start();
        receiver.join();

        // assert
        assertThat(receiver.isAlive()).isFalse();
        assertThat(queue.pop()).isEqualTo(first);
        assertThat(queue.pop()).isEqualTo(second);
        assertThat(queue.tryPop()).isEmpty();
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void invalidDataStopsTheReceiver() {
        // arrange
        Queue<Message> queue = new Queue<>(5);

        ByteArrayInputStream incoming = new ByteArrayInputStream(new byte[] {0x7F}); // opcode sin asignar
        Receiver receiver = new Receiver(new ProtocolReader(new DataInputStream(incoming)), queue);

        // act
        receiver.start();
        receiver.join();

        // assert
        assertThat(receiver.isAlive()).isFalse();
        assertThat(queue.tryPop()).isEmpty();
    }

    private byte[] bytesOf(Message... messages) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(bytes));
        for (Message message : messages) {
            writer.write(message);
        }
        return bytes.toByteArray();
    }
}
