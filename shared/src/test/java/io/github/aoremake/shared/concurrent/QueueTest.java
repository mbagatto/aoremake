package io.github.aoremake.shared.concurrent;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.fail;

class QueueTest {
    private final Queue<Integer> queue = new Queue<>(5);

    @Test
    void pushFollowedByPopReturnsTheSameElement() {
        // arrange
        int expected = 7;
        queue.push(expected);

        // act
        int obtained = queue.pop();

        // assert
        assertThat(obtained).isEqualTo(expected);
    }

    @Test
    void elementsArePoppedInPushOrder() {
        // arrange
        int firstExpected = 1;
        int secondExpected = 2;
        int thirdExpected = 3;
        queue.push(firstExpected);
        queue.push(secondExpected);
        queue.push(thirdExpected);

        // act
        int firstObtained = queue.pop();
        int secondObtained = queue.pop();
        int thirdObtained = queue.pop();

        // assert
        assertThat(firstObtained).isEqualTo(firstExpected);
        assertThat(secondObtained).isEqualTo(secondExpected);
        assertThat(thirdObtained).isEqualTo(thirdExpected);
    }

    @Test
    void tryPopInAnEmptyQueueReturnsEmptyOptional() {
        // act&assert
        assertThat(queue.tryPop()).isEmpty();
    }

    @Test
    void tryPushInAFullQueueReturnsFalse() {
        // arrange
        Queue<Integer> oneElemQueue = new Queue<>(1);
        oneElemQueue.push(1);

        // act&assert
        assertThat(oneElemQueue.tryPush(2)).isFalse();
    }

    @Test
    void tryPushWithSpaceReturnsTrueAndStoresTheElement() {
        // arrange
        int expected = 1;

        // act
        boolean result = queue.tryPush(expected);

        // assert
        assertThat(result).isTrue();
        assertThat(queue.pop()).isEqualTo(expected);
    }

    @Test
    void afterClosingAnEmptyQueuePopThrowsQueueClosedException() {
        // arrange
        queue.close();

        // act&assert
        assertThatThrownBy(queue::pop).isInstanceOf(QueueClosedException.class);
    }

    @Test
    void afterClosingAQueuePushThrowsQueueClosedException() {
        // arrange
        queue.close();

        // act&assert
        assertThatThrownBy(() -> queue.push(1))
            .isInstanceOf(QueueClosedException.class);
    }

    @Test
    void elementsPushedBeforeClosingCanStillBePopped() {
        // arrange
        int expected = 1;
        queue.push(expected);
        queue.close();

        // act&assert
        assertThat(queue.pop()).isEqualTo(expected);
    }

    @Test
    void tryPushInAClosedQueueThrowsQueueClosedException() {
        // arrange
        queue.close();

        // act&assert
        assertThatThrownBy(() -> queue.tryPush(1)).isInstanceOf(QueueClosedException.class);
    }

    @Test
    void tryPopInAClosedAndEmptyQueueThrowsQueueClosedException() {
        // arrange
        queue.close();

        // act&assert
        assertThatThrownBy(queue::tryPop).isInstanceOf(QueueClosedException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void invalidCapacityThrowsIllegalArgumentException(int capacity) {
        assertThatThrownBy(() -> new Queue<Integer>(capacity))
            .isInstanceOf(IllegalArgumentException.class);
    }

    /*
        CONCURRENT TESTS
     */

    @Nested
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    class ConcurrentTests {

        @Test
        void popWaitsUntilAnotherThreadPushes() throws InterruptedException {
            // arrange
            AtomicInteger popped = new AtomicInteger();
            Thread consumer = startBlocked(() -> popped.set(queue.pop()));

            // act
            queue.push(7);
            consumer.join(1000);

            // assert
            assertThat(consumer.isAlive()).isFalse();
            assertThat(popped.get()).isEqualTo(7);
        }

        @Test
        void closeWakesUpAWaitingPop() throws InterruptedException {
            // arrange
            AtomicReference<Throwable> thrown = new AtomicReference<>();
            Thread consumer = startBlocked(() -> {
                try {
                    queue.pop();
                } catch (Throwable e) {
                    thrown.set(e);
                }
            });

            // act
            queue.close();
            consumer.join(1000);

            // assert
            assertThat(consumer.isAlive()).isFalse();
            assertThat(thrown.get()).isInstanceOf(QueueClosedException.class);
        }

        @Test
        void pushWaitsUntilAnotherThreadPops() throws InterruptedException {
            // arrange
            Queue<Integer> oneElemQueue = new Queue<>(1);
            oneElemQueue.push(1);
            Thread producer = startBlocked(() -> oneElemQueue.push(2));

            // act
            int firstElem = oneElemQueue.pop();
            producer.join(1000);

            // assert
            assertThat(producer.isAlive()).isFalse();
            assertThat(firstElem).isEqualTo(1);
            assertThat(oneElemQueue.pop()).isEqualTo(2);
        }

        @Test
        void closeWakesUpAWaitingPush() throws InterruptedException {
            // arrange
            Queue<Integer> oneElemQueue = new Queue<>(1);
            oneElemQueue.push(1);
            AtomicReference<Throwable> thrown = new AtomicReference<>();
            Thread producer = startBlocked(() -> {
                try {
                    oneElemQueue.push(2);
                } catch (Throwable e) {
                    thrown.set(e);
                }
            });

            // act
            oneElemQueue.close();
            producer.join(1000);

            // assert
            assertThat(producer.isAlive()).isFalse();
            assertThat(thrown.get()).isInstanceOf(QueueClosedException.class);
        }

        @Test
        void tryPushWakesUpAWaitingPop() throws InterruptedException {
            // arrange
            AtomicInteger popped = new AtomicInteger();
            Thread consumer = startBlocked(() -> popped.set(queue.pop()));

            // act
            queue.tryPush(7);
            consumer.join(1000);

            // assert
            assertThat(consumer.isAlive()).isFalse();
            assertThat(popped.get()).isEqualTo(7);
        }

        @Test
        void tryPopWakesUpAWaitingPush() throws InterruptedException {
            // arrange
            Queue<Integer> oneElemQueue = new Queue<>(1);
            oneElemQueue.push(1);
            Thread producer = startBlocked(() -> oneElemQueue.push(2));

            // act
            oneElemQueue.tryPop();
            producer.join(1000);

            // assert
            assertThat(producer.isAlive()).isFalse();
            assertThat(oneElemQueue.pop()).isEqualTo(2);
        }
    }

    private void waitUntilBlocked(Thread thread) {
        while (true) {
            Thread.State state = thread.getState();
            if (state == Thread.State.WAITING) {
                return;
            }
            if (state == Thread.State.TERMINATED) {
                fail("El hilo terminó sin bloquearse");
            }
            Thread.onSpinWait();
        }
    }

    private Thread startBlocked(Runnable action) {
        Thread thread = new Thread(action);
        thread.start();
        waitUntilBlocked(thread);
        return thread;
    }
}
