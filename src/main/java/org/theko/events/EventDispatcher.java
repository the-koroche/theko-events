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

import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

/**
 * Dispatches events to registered listeners and consumers.
 *
 * <p>Listeners are invoked first, in ascending priority order. Consumers are
 * invoked afterward, also in ascending priority order. A consumed event stops
 * further propagation. Dispatch runs synchronously on the calling thread.
 *
 * <p>Registration, event-map replacement, and exception-handler registration
 * are safe to perform concurrently with dispatch.
 *
 * @param <E> event type
 * @param <L> listener type
 * @param <T> event classification type
 *
 * @see Event
 * @see Listener
 * @see EventConsumer
 * @see EventExceptionHandler
 * @see ListenerPriority
 * @see ListenersManager
 *
 * @author Theko
 * @since 1.0
 */
public class EventDispatcher<E extends Event, L extends Listener<E>, T>
        implements ListenersManageable<E, L, T> {

    private final EventExceptionHandler<E, L, Throwable> defaultExceptionHandler =
            new EventExceptionHandler<E, L, Throwable>() {
                @Override
                public void handle(L listener, E event, Throwable exception) {
                    boolean isConsumer = listener == null;
                    String source = isConsumer ? "consumer" : listener.getClass().getSimpleName();
                    String message = String.format(
                            "Unhandled exception in %s, event: %s, exception: %s",
                            source, event.getClass().getSimpleName(),
                            exception.getClass().getSimpleName());
                    logUnhandledException(message, exception);
                }
            };

    private final ListenersManager<E, L, T> listenersManager = new ListenersManager<>();
    private volatile Map<T, BiConsumer<L, E>> eventMap = Collections.emptyMap();
    private final List<ExceptionHandlerWrapper<?>> exceptionHandlers =
            new CopyOnWriteArrayList<>();

    private class ExceptionHandlerWrapper<X extends Throwable> {
        private final EventExceptionHandler<E, L, X> handler;
        private final Class<X> exceptionType;

        private ExceptionHandlerWrapper(
                EventExceptionHandler<E, L, X> handler, Class<X> exceptionType) {
            this.handler = handler;
            this.exceptionType = exceptionType;
        }

        private boolean canHandle(Throwable exception) {
            return exceptionType.isInstance(exception);
        }

        @SuppressWarnings("unchecked")
        private void handle(L listener, E event, Throwable exception) {
            handler.handle(listener, event, (X) exception);
        }
    }

    /**
     * Creates a dispatcher with a default exception handler that writes unhandled
     * listener and consumer exceptions to {@code System.err}.
     */
    public EventDispatcher() {
        addExceptionHandler(Throwable.class, defaultExceptionHandler);
    }

    /**
     * Writes an unhandled dispatch exception. Subclasses may override this method
     * to integrate another logging system.
     *
     * @param message diagnostic message
     * @param exception exception thrown by a listener or consumer
     */
    protected void logUnhandledException(String message, Throwable exception) {
        System.err.println(message);
        exception.printStackTrace(System.err);
    }

    /**
     * Atomically replaces all event-handler mappings with an immutable snapshot
     * of the supplied map.
     *
     * <p>Changes made to the supplied map after this method returns do not affect
     * this dispatcher. The supplied map must not be modified by another thread
     * while this method is copying it.
     *
     * @param map event type to listener-handler mappings
     * @throws NullPointerException if map is {@code null} or contains a null key/value
     */
    public void setEventMap(Map<T, BiConsumer<L, E>> map) {
        Objects.requireNonNull(map, "Event map must not be null.");
        eventMap = Map.copyOf(map);
    }

    /**
     * Creates an empty event map compatible with this dispatcher.
     *
     * @return a new event map
     */
    public EventMap<E, L, T> createEventMap() {
        return new EventMap<>();
    }

    /**
     * Returns the listener manager used by this dispatcher.
     *
     * @return this dispatcher's listener manager
     */
    @Override
    public ListenersManager<E, L, T> getListenersManager() {
        return listenersManager;
    }

    /**
     * Registers an exception handler for the specified exception type.
     *
     * <p>Handlers are checked in reverse registration order: the most recently
     * registered matching handler runs first. Registering another handler for
     * the same exception class replaces the previous registration. The default
     * {@code Throwable} handler is installed by the constructor and runs last.
     *
     * @param <X> exception type handled by the callback
     * @param exceptionType exception class
     * @param handler callback
     * @throws NullPointerException if either argument is {@code null}
     */
    public synchronized <X extends Throwable> void addExceptionHandler(
            Class<X> exceptionType, EventExceptionHandler<E, L, X> handler) {
        Objects.requireNonNull(exceptionType, "Exception type must not be null.");
        Objects.requireNonNull(handler, "Exception handler must not be null.");

        exceptionHandlers.removeIf(wrapper -> wrapper.exceptionType.equals(exceptionType));
        exceptionHandlers.add(new ExceptionHandlerWrapper<>(handler, exceptionType));
    }

    /**
     * Dispatches an event synchronously.
     *
     * <p>For a non-null event type, the mapped handler is invoked for each listener
     * in priority order. Consumers registered globally or for the matching type
     * are then invoked. For a null event type, listeners are skipped and only
     * global consumers are invoked.
     *
     * <p>Consumption stops propagation immediately. Exceptions thrown by handlers
     * are passed to the registered exception-handler chain; dispatch continues
     * with the next listener or consumer unless the event was consumed.
     *
     * @param eventType classification key, or {@code null} for global consumers only
     * @param event event instance
     * @throws NullPointerException if event is {@code null}
     */
    public void dispatch(T eventType, E event) {
        Objects.requireNonNull(event, "Event must not be null.");

        Map<T, BiConsumer<L, E>> currentEventMap = eventMap;
        BiConsumer<L, E> handler = eventType == null ? null : currentEventMap.get(eventType);

        if (eventType != null && handler != null) {
            for (L listener : listenersManager.getListeners()) {
                if (event.isConsumed()) {
                    break;
                }
                try {
                    handler.accept(listener, event);
                } catch (Throwable exception) {
                    handleException(listener, event, exception);
                }
            }
        }

        for (EventConsumer<E, T> consumer : listenersManager.getConsumers(eventType)) {
            if (event.isConsumed()) {
                break;
            }
            try {
                consumer.consume(eventType, event);
            } catch (Throwable exception) {
                handleException(null, event, exception);
            }
        }
    }

    private void handleException(L listener, E event, Throwable exception) {
        ListIterator<ExceptionHandlerWrapper<?>> iterator =
                exceptionHandlers.listIterator(exceptionHandlers.size());
        while (iterator.hasPrevious()) {
            ExceptionHandlerWrapper<?> wrapper = iterator.previous();
            if (!wrapper.canHandle(exception)) {
                continue;
            }

            try {
                wrapper.handle(listener, event, exception);
                return;
            } catch (Throwable handlerException) {
                System.err.println("Exception handler failed: " + handlerException.getMessage());
                handlerException.printStackTrace(System.err);
            }
        }

        exception.printStackTrace(System.err);
    }
}
