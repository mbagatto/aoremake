package io.github.aoremake.server.game;

import io.github.aoremake.shared.concurrent.Worker;

import java.time.Duration;

/*
 * Worker que ejecuta tick() a ritmo constante. Si una vuelta se atrasa, descarta
 * los turnos perdidos sin acumular desfasaje.
 */
public abstract class ConstantRateLoop extends Worker {
    private final long rate;

    protected ConstantRateLoop(Duration period) {
        this.rate = period.toNanos();
    }

    @Override
    protected final void run() {
        long t1 = System.nanoTime();
        while (shouldKeepRunning()) {
            tick();
            long t2 = System.nanoTime();
            long rest = rate - (t2 - t1);
            if (rest < 0) {
                long behind = -rest;
                long lost = behind - behind % rate;
                t1 += lost;
            } else {
                sleep(rest);
            }
            t1 += rate;
        }
    }

    protected abstract void tick();

    private void sleep(long nanos) {
        try {
            Thread.sleep(Duration.ofNanos(nanos));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            stop();
        }
    }
}
