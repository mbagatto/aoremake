package io.github.aoremake.shared.concurrent;

import java.util.concurrent.atomic.AtomicBoolean;

/*
 * Hilo con las banderas `keep running` e `is alive`. Envuelve un `java.lang.Thread`
 * en vez de heredarlo, porque isAlive() y join() de Thread son `final`.
 */
public abstract class Worker {
    private final AtomicBoolean alive = new AtomicBoolean(false);
    private final AtomicBoolean keepRunning = new AtomicBoolean(true);
    private Thread thread;

    public void start() {
        alive.set(true);
        thread = new Thread(this::runAndMarkDead);
        thread.start();
    }

    public void stop() {
        keepRunning.set(false);
    }

    /*
     * Espera a que el `worker` termine. Si nunca se arrancó, no hace nada.
     * Si interrumpen al hilo que espera, devuelve sin que el worker haya terminado;
     * la interrupción queda marcada para quien llamó.
     */
    public void join() {
        if (thread == null) {
            return;
        }
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean isAlive() {
        return alive.get();
    }

    protected boolean shouldKeepRunning() {
        return keepRunning.get();
    }

    protected abstract void run();

    // private methods
    private void runAndMarkDead() {
        try {
            run();
        } finally {
            alive.set(false);
        }
    }
}
