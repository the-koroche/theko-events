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
 * Immutable numeric priority used to order listeners and consumers.
 *
 * <p>Lower numeric values execute earlier. The standard priorities are
 * {@link #CRITICAL} (0), {@link #HIGH} (25), {@link #NORMAL} (50),
 * {@link #LOW} (75), and {@link #LOWEST} (100). Custom non-negative values
 * may be supplied to the constructor.
 *
 * @see Listener
 * @see EventDispatcher
 * @see ListenersManager
 *
 * @author Theko
 * @since 1.0
 */
public class ListenerPriority implements Comparable<ListenerPriority> {

    /** Critical priority (0). */
    public static final ListenerPriority CRITICAL = new ListenerPriority(0);

    /** High priority (25). */
    public static final ListenerPriority HIGH = new ListenerPriority(25);

    /** Normal priority (50). */
    public static final ListenerPriority NORMAL = new ListenerPriority(50);

    /** Low priority (75). */
    public static final ListenerPriority LOW = new ListenerPriority(75);

    /** Lowest priority (100). */
    public static final ListenerPriority LOWEST = new ListenerPriority(100);

    private final int priority;

    /**
     * Creates a priority with the supplied numeric value.
     *
     * @param priority non-negative priority value; lower values execute earlier
     * @throws IllegalArgumentException if priority is negative
     */
    public ListenerPriority(int priority) {
        if (priority < 0) {
            throw new IllegalArgumentException("Priority must be non-negative.");
        }
        this.priority = priority;
    }

    /**
     * Returns the numeric priority.
     *
     * @return numeric priority
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Compares this priority with another by numeric value.
     *
     * @param other priority to compare
     * @return a negative value, zero, or a positive value as this priority is
     *         lower than, equal to, or higher than the other priority
     */
    @Override
    public int compareTo(ListenerPriority other) {
        return Integer.compare(priority, other.priority);
    }

    /**
     * Compares priorities by numeric value.
     *
     * @param object object to compare
     * @return {@code true} when the other object has the same priority value
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        ListenerPriority that = (ListenerPriority) object;
        return priority == that.priority;
    }

    /**
     * Returns the hash code derived from the numeric priority.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(priority);
    }

    /**
     * Returns the standard priority name or a custom-value representation.
     *
     * @return {@code CRITICAL}, {@code HIGH}, {@code NORMAL}, {@code LOW},
     *         {@code LOWEST}, or {@code CUSTOM(n)}
     */
    @Override
    public String toString() {
        switch (priority) {
            case 0:
                return "CRITICAL";
            case 25:
                return "HIGH";
            case 50:
                return "NORMAL";
            case 75:
                return "LOW";
            case 100:
                return "LOWEST";
            default:
                return "CUSTOM(" + priority + ")";
        }
    }
}
