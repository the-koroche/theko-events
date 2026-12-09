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

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Manages listener and consumer registrations for an event dispatcher.
 *
 * <p>Registrations are grouped by {@link ListenerPriority}. Items with a lower
 * numeric priority are returned first, and items with equal priorities retain
 * their registration order.
 *
 * <p>Registration and removal operations are thread-safe. Retrieval methods
 * return immutable snapshots, so dispatch can proceed without holding the
 * manager's registration lock.
 *
 * @param <E> event type
 * @param <L> listener type
 * @param <T> event classification type
 *
 * @see Listener
 * @see EventConsumer
 * @see ListenerPriority
 *
 * @author Theko
 * @since 2.0.0
 */
public class ListenersManager<E extends Event, L extends Listener<E>, T> {

    private static final ListenerPriority DEFAULT_PRIORITY = ListenerPriority.NORMAL;

    private final Map<ListenerPriority, CopyOnWriteArrayList<L>> listeners =
            new ConcurrentHashMap<>();
    private final Map<ListenerPriority, CopyOnWriteArrayList<EventConsumerWrapper>> consumers =
            new ConcurrentHashMap<>();

    private final Object listenerLock = new Object();
    private final Object consumerLock = new Object();

    /**
     * Associates a consumer with the event classification for which it is registered.
     */
    private final class EventConsumerWrapper {
        private final EventConsumer<E, T> consumer;
        private final T eventType;

        private EventConsumerWrapper(EventConsumer<E, T> consumer, T eventType) {
            this.consumer = consumer;
            this.eventType = eventType;
        }
    }

    /**
     * Creates an empty listener manager.
     */
    public ListenersManager() {
    }

    /**
     * Registers a listener at the specified priority.
     *
     * <p>The same listener instance may be registered more than once. Each
     * registration is retained until {@link #removeListener(Listener)} is called.
     *
     * @param priority listener priority
     * @param listener listener instance
     * @throws NullPointerException if either argument is {@code null}
     */
    public void addListener(ListenerPriority priority, L listener) {
        Objects.requireNonNull(priority, "Priority must not be null.");
        Objects.requireNonNull(listener, "Listener must not be null.");

        synchronized (listenerLock) {
            listeners.computeIfAbsent(priority, ignored -> new CopyOnWriteArrayList<>())
                    .add(listener);
        }
    }

    /**
     * Registers a listener at {@link ListenerPriority#NORMAL}.
     *
     * @param listener listener instance
     * @throws NullPointerException if listener is {@code null}
     */
    public void addListener(L listener) {
        addListener(DEFAULT_PRIORITY, listener);
    }

    /**
     * Checks whether a listener has at least one registration.
     *
     * @param listener listener instance
     * @return {@code true} if the listener is registered
     */
    public boolean hasListener(L listener) {
        if (listener == null) {
            return false;
        }

        synchronized (listenerLock) {
            return listeners.values().stream()
                    .anyMatch(list -> list.contains(listener));
        }
    }

    /**
     * Removes every registration equal to the supplied listener, across all priorities.
     *
     * @param listener listener instance to remove
     * @return {@code true} if at least one registration was removed
     */
    public boolean removeListener(L listener) {
        if (listener == null) {
            return false;
        }

        synchronized (listenerLock) {
            boolean removed = false;
            for (CopyOnWriteArrayList<L> list : listeners.values()) {
                removed |= list.removeIf(candidate -> Objects.equals(candidate, listener));
            }
            return removed;
        }
    }

    /**
     * Returns an immutable snapshot of all listeners, ordered by priority.
     *
     * @return listeners in dispatch order
     */
    public List<L> getListeners() {
        synchronized (listenerLock) {
            return listeners.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .flatMap(entry -> entry.getValue().stream())
                    .collect(Collectors.toUnmodifiableList());
        }
    }

    /**
     * Registers a consumer for one event type. A {@code null} event type denotes
     * a global consumer that receives every dispatched event.
     *
     * <p>The same consumer instance may have multiple registrations. Removing it
     * removes all of them.
     *
     * @param priority consumer priority
     * @param eventType event type, or {@code null} for all event types
     * @param consumer consumer instance
     * @throws NullPointerException if priority or consumer is {@code null}
     */
    public void addConsumer(ListenerPriority priority, T eventType, EventConsumer<E, T> consumer) {
        Objects.requireNonNull(priority, "Priority must not be null.");
        Objects.requireNonNull(consumer, "Consumer must not be null.");

        EventConsumerWrapper wrapper = new EventConsumerWrapper(consumer, eventType);
        synchronized (consumerLock) {
            consumers.computeIfAbsent(priority, ignored -> new CopyOnWriteArrayList<>())
                    .add(wrapper);
        }
    }

    /**
     * Registers a global consumer at the specified priority.
     *
     * @param priority consumer priority
     * @param consumer consumer instance
     * @throws NullPointerException if either argument is {@code null}
     */
    public void addConsumer(ListenerPriority priority, EventConsumer<E, T> consumer) {
        addConsumer(priority, null, consumer);
    }

    /**
     * Registers a consumer for the specified event type at normal priority.
     *
     * @param eventType event type, or {@code null} for all event types
     * @param consumer consumer instance
     * @throws NullPointerException if consumer is {@code null}
     */
    public void addConsumer(T eventType, EventConsumer<E, T> consumer) {
        addConsumer(DEFAULT_PRIORITY, eventType, consumer);
    }

    /**
     * Registers a global consumer at normal priority.
     *
     * @param consumer consumer instance
     * @throws NullPointerException if consumer is {@code null}
     */
    public void addConsumer(EventConsumer<E, T> consumer) {
        addConsumer(DEFAULT_PRIORITY, null, consumer);
    }

    /**
     * Checks whether a consumer has at least one registration.
     *
     * @param consumer consumer instance
     * @return {@code true} if the consumer is registered
     */
    public boolean hasConsumer(EventConsumer<E, T> consumer) {
        if (consumer == null) {
            return false;
        }

        synchronized (consumerLock) {
            return consumers.values().stream()
                    .flatMap(List::stream)
                    .anyMatch(wrapper -> Objects.equals(wrapper.consumer, consumer));
        }
    }

    /**
     * Removes every registration equal to the supplied consumer, regardless of
     * event type or priority.
     *
     * @param consumer consumer instance to remove
     * @return {@code true} if at least one registration was removed
     */
    public boolean removeConsumer(EventConsumer<E, T> consumer) {
        if (consumer == null) {
            return false;
        }

        synchronized (consumerLock) {
            boolean removed = false;
            for (CopyOnWriteArrayList<EventConsumerWrapper> list : consumers.values()) {
                removed |= list.removeIf(wrapper -> Objects.equals(wrapper.consumer, consumer));
            }
            return removed;
        }
    }

    /**
     * Returns an immutable snapshot of all consumers, ordered by priority.
     *
     * @return consumers in dispatch order
     */
    public List<EventConsumer<E, T>> getConsumers() {
        synchronized (consumerLock) {
            return consumers.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .flatMap(entry -> entry.getValue().stream())
                    .map(wrapper -> wrapper.consumer)
                    .collect(Collectors.toUnmodifiableList());
        }
    }

    /**
     * Returns consumers applicable to the supplied event type.
     *
     * <p>For a non-null type, both consumers registered for that exact type and
     * global consumers are returned. For {@code null}, only global consumers
     * are returned.
     *
     * @param eventType event type, or {@code null} when dispatching without a type
     * @return matching consumers in priority and registration order
     */
    public List<EventConsumer<E, T>> getConsumers(T eventType) {
        synchronized (consumerLock) {
            if (eventType == null) {
                return consumers.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .flatMap(entry -> entry.getValue().stream())
                        .filter(wrapper -> wrapper.eventType == null)
                        .map(wrapper -> wrapper.consumer)
                        .collect(Collectors.toUnmodifiableList());
            }

            return consumers.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .flatMap(entry -> entry.getValue().stream())
                    .filter(wrapper -> Objects.equals(wrapper.eventType, eventType)
                            || wrapper.eventType == null)
                    .map(wrapper -> wrapper.consumer)
                    .collect(Collectors.toUnmodifiableList());
        }
    }
}
