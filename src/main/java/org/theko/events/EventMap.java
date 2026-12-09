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

import java.util.HashMap;
import java.util.function.BiConsumer;

/**
 * Mutable builder map that associates event classification keys with listener handlers.
 *
 * <p>An {@code EventMap} does not dispatch events. It only stores mappings that
 * are later installed on an {@link EventDispatcher} with
 * {@link EventDispatcher#setEventMap(java.util.Map)}.
 *
 * <pre>{@code
 * EventMap<MyEvent, MyListener, String> map = new EventMap<>();
 * map.put("opened", MyListener::onOpened);
 *
 * dispatcher.setEventMap(map);
 * }</pre>
 *
 * <p><strong>Thread safety:</strong> this class extends {@link HashMap} and is
 * not thread-safe. Configure it before passing it to the dispatcher. The
 * dispatcher copies the map when {@code setEventMap} is called.
 *
 * @param <E> event type
 * @param <L> listener type
 * @param <T> event classification key type
 *
 * @see Event
 * @see Listener
 * @see EventDispatcher
 * @see BiConsumer
 *
 * @author Theko
 * @since 1.0
 */
public class EventMap<E extends Event, L extends Listener<E>, T>
        extends HashMap<T, BiConsumer<L, E>> {

    private static final long serialVersionUID = 1L;
}
