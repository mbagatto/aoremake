package io.github.aoremake.shared.concurrent;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*
 * Cola para pasar elementos entre hilos, con tamaño máximo. push/pop esperan
 * si está llena/vacía; tryPush/tryPop no esperan. close() despierta a todos
 * y hace que no entren más elementos.
 */
public class Queue<T> {
    private final ArrayDeque<T> elements;
    private final ReentrantLock lock;
    private final Condition notEmpty;
    private final Condition notFull;
    private final int capacity;
    private boolean closed;

    public Queue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
        }

        this.elements = new ArrayDeque<>();
        this.lock = new ReentrantLock();
        this.notEmpty = lock.newCondition();
        this.notFull = lock.newCondition();
        this.capacity = capacity;
    }

    public void push(T element) {
        lock.lock();
        try {
            while (isFull() && !closed) {
                notFull.awaitUninterruptibly();
            }
            if (closed) {
                throw new QueueClosedException("La cola está cerrada");
            }
            elements.addLast(element);
            notEmpty.signalAll();
        } finally {
            // se libera el lock, tanto si devuelve un elemento como si se lanza la excepción
            lock.unlock();
        }
    }

    public boolean tryPush(T element) {
        lock.lock();
        try {
            if (closed) {
                throw new QueueClosedException("La cola está cerrada");
            }
            if (isFull()) {
                return false;
            }
            elements.addLast(element);
            notEmpty.signalAll();
            return true;
        } finally {
            // se libera el lock
            lock.unlock();
        }
    }

    public T pop() {
        lock.lock();
        try {
            while (isEmpty()) { // es un while y no un if por los `spurious wake-ups`
                if (closed) {
                    throw new QueueClosedException("La cola está cerrada");
                }
                notEmpty.awaitUninterruptibly();
            }
            T element = elements.removeFirst();
            notFull.signalAll();
            return element;
        } finally {
            // se libera el lock, tanto si devuelve un elemento como si se lanza la excepción
            lock.unlock();
        }
    }

    public Optional<T> tryPop() {
        lock.lock();
        try {
            if (closed && isEmpty()) {
                throw new QueueClosedException("La cola está cerrada y vacía");
            }
            if (isEmpty()) {
                return Optional.empty();
            }
            Optional<T> element = Optional.of(elements.removeFirst());
            notFull.signalAll();
            return element;
        } finally {
            // se libera el lock
            lock.unlock();
        }
    }

    public void close() {
        lock.lock();
        try {
            closed = true;
            notEmpty.signalAll();
            notFull.signalAll();
        } finally {
            // se libera el lock
            lock.unlock();
        }
    }

    // private methods
    private boolean isFull() { return elements.size() >= capacity; }

    private boolean isEmpty() { return elements.isEmpty(); }
}
