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

/**
 * Functional callback for processing dispatched events.
 *
 * <p>A consumer can be registered for one event classification or globally.
 * Global consumers receive events dispatched with any type and are also the
 * only consumers invoked by {@code dispatch(null, event)}.
 *
 * <p>Consumers are invoked after regular listeners. They run synchronously on
 * the dispatching thread and may call {@link Event#consume()} to stop further
 * propagation.
 *
 * @param <E> event type
 * @param <T> event classification type
 *
 * @see Event
 * @see EventDispatcher
 * @see Listener
 *
 * @author Theko
 * @since 1.0
 */
@FunctionalInterface
public interface EventConsumer<E extends Event, T> extends Listener<E> {

    /**
     * Processes an event.
     *
     * @param type event classification key; {@code null} for a global consumer
     * @param event event instance
     */
    void consume(T type, E event);
}
