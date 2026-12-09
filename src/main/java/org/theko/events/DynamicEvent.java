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
import java.util.HashMap;
import java.util.Map;

/**
 * An event with a mutable string-keyed payload.
 *
 * <p>Use this event when defining a dedicated {@link Event} subclass would be
 * unnecessary. Payload values are stored as {@link Object}; callers are
 * responsible for checking or converting their types.
 *
 * <p>Individual {@link #put(String, Object)} and {@link #get(String)} operations
 * are thread-safe. This does not make mutable payload values themselves
 * thread-safe.
 *
 * @see DynamicEventDispatcher
 * @see Event
 *
 * @author Theko
 * @since 3.2.0
 */
public class DynamicEvent extends Event {

    private final Map<String, Object> data =
            Collections.synchronizedMap(new HashMap<>());

    /**
     * Stores a value and returns this event for method chaining.
     *
     * @param key payload key; may be {@code null}
     * @param value payload value; may be {@code null}
     * @return this event
     */
    public DynamicEvent with(String key, Object value) {
        put(key, value);
        return this;
    }

    /**
     * Stores or replaces a payload value.
     *
     * @param key payload key; may be {@code null}
     * @param value payload value; may be {@code null}
     */
    public void put(String key, Object value) {
        data.put(key, value);
    }

    /**
     * Returns the payload value associated with a key.
     *
     * @param key payload key
     * @return stored value, or {@code null} if no value is associated with the key
     */
    public Object get(String key) {
        return data.get(key);
    }
}
