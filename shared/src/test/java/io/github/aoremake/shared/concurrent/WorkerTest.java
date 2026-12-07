package io.github.aoremake.shared.concurrent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.assertj.core.api.Assertions.assertThat;

class WorkerTest {
    private final Worker worker = new LoopingWorker();

    @AfterEach
    void clean() {
        worker.stop();
        worker.join();
    }

    @Test
    void isAliveRightAfterStart() {
        // act
        worker.start();

        // assert
        assertThat(worker.isAlive()).isTrue();
    }

    @Test
    void workerThatNeverStartedIsNotAlive() {
        // act&assert
        assertThat(worker.isAlive()).isFalse();
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void stopAndJoinMakesWorkerDead() {
        // arrange
        worker.start();

        // act
        worker.stop();
        worker.join();

        // assert
        assertThat(worker.isAlive()).isFalse();
    }

    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void workerIsDeadAfterRunThrows() {
        // arrange
        Worker failingWorker = new FailingWorker();

        // act
        failingWorker.start();
        failingWorker.join();

        // assert
        assertThat(failingWorker.isAlive()).isFalse();
    }

    /* Subclase: worker de prueba que da vueltas hasta que le pidan parar */
    private static class LoopingWorker extends Worker {
        @Override
        protected void run() {
            while (shouldKeepRunning()) {
                Thread.onSpinWait();
            }
        }
    }

    /* Subclase: worker de prueba que lanza una excepción enseguida */
    private static class FailingWorker extends Worker {
        @Override
        protected void run() {
            throw new RuntimeException("Falla de prueba");
        }
    }
}
