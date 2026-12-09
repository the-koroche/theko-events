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

import java.util.Objects;

/**
 * Callback invoked when a listener or consumer throws during dispatch.
 *
 * <p>Handlers registered with {@link EventDispatcher#addExceptionHandler(Class,
 * EventExceptionHandler)} are checked from newest to oldest. A handler that
 * returns normally marks the exception as handled. If a handler throws, the
 * dispatcher reports that failure and continues searching for another handler.
 *
 * @param <E> event type
 * @param <L> listener type
 * @param <X> throwable type handled by this callback
 *
 * @see EventDispatcher
 * @see Event
 * @see Listener
 *
 * @author Theko
 * @since 1.0
 */
@FunctionalInterface
public interface EventExceptionHandler<E extends Event, L extends Listener<E>, X extends Throwable> {

    /**
     * Handles an exception thrown while processing an event.
     *
     * @param listener listener that was processing the event, or {@code null}
     *                 when the failure came from an {@link EventConsumer}
     * @param event event being processed
     * @param exception thrown exception
     */
    void handle(L listener, E event, X exception);

    /**
     * Returns a composed handler that invokes this handler and then {@code next}.
     *
     * <p>If this handler throws, {@code next} is not invoked.
     *
     * @param next handler to invoke after this handler
     * @return composed handler
     * @throws NullPointerException if {@code next} is {@code null}
     */
    default EventExceptionHandler<E, L, X> andThen(EventExceptionHandler<E, L, X> next) {
        Objects.requireNonNull(next, "Next handler must not be null.");
        return (listener, event, exception) -> {
            this.handle(listener, event, exception);
            next.handle(listener, event, exception);
        };
    }
}
