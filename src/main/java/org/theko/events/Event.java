/*
 * MIT License
 *
 * Copyright (c) 2025-present Alex Soloviov (aka Theko)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package org.theko.events;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Base class for events dispatched by {@link EventDispatcher}.
 *
 * <p>Each event records its creation time and has an atomic consumed state.
 * Event subclasses should keep their own payload immutable where practical.
 *
 * @see EventDispatcher
 * @see EventConsumer
 * @see Listener
 *
 * @author Theko
 * @since 1.0
 */
public abstract class Event {

    private final long timestamp;
    private final AtomicBoolean consumed = new AtomicBoolean();

    /**
     * Creates an event and records the current system time in milliseconds.
     */
    protected Event() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Returns the time at which this event was created.
     *
     * @return creation timestamp in milliseconds since the Unix epoch
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Atomically marks this event as consumed.
     *
     * <p>Only the first call changes the state and returns {@code true}. A
     * consumed event is not delivered to subsequent listeners or consumers
     * during dispatch.
     *
     * @return {@code true} only for the call that changes the state
     */
    public boolean consume() {
        return consumed.compareAndSet(false, true);
    }

    /**
     * Returns whether this event has been consumed.
     *
     * @return {@code true} if consumption has been requested
     */
    public boolean isConsumed() {
        return consumed.get();
    }

    /**
     * Returns a diagnostic representation of this event.
     *
     * @return event timestamp and current consumed state
     */
    @Override
    public String toString() {
        return "Event{" +
                "timestamp=" + timestamp +
                ", isConsumed=" + isConsumed() +
                '}';
    }
}
