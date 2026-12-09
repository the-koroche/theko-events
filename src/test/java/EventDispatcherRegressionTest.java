import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.theko.events.Event;
import org.theko.events.EventConsumer;
import org.theko.events.EventDispatcher;
import org.theko.events.EventMap;
import org.theko.events.Listener;
import org.theko.events.ListenerPriority;

class EventDispatcherRegressionTest {

    private static final class ProbeEvent extends Event {
    }

    private interface ProbeListener extends Listener<ProbeEvent> {
        void onProbe(ProbeEvent event);
    }

    private static final class MarkerException extends RuntimeException {
    }

    @Test
    void customExceptionHandlerRunsBeforeDefaultHandler() {
        EventDispatcher<ProbeEvent, ProbeListener, String> dispatcher = new EventDispatcher<>();
        EventMap<ProbeEvent, ProbeListener, String> eventMap = dispatcher.createEventMap();
        eventMap.put("probe", (listener, event) -> {
            throw new MarkerException();
        });
        dispatcher.setEventMap(eventMap);
        dispatcher.addListener(event -> { });

        AtomicInteger handled = new AtomicInteger();
        dispatcher.addExceptionHandler(MarkerException.class,
                (listener, event, exception) -> handled.incrementAndGet());

        dispatcher.dispatch("probe", new ProbeEvent());

        assertEquals(1, handled.get());
    }

    @Test
    void removingListenerRemovesEveryRegistration() {
        EventDispatcher<ProbeEvent, ProbeListener, String> dispatcher = new EventDispatcher<>();
        EventMap<ProbeEvent, ProbeListener, String> eventMap = dispatcher.createEventMap();
        eventMap.put("probe", ProbeListener::onProbe);
        dispatcher.setEventMap(eventMap);

        AtomicInteger calls = new AtomicInteger();
        ProbeListener listener = event -> calls.incrementAndGet();
        dispatcher.addListener(listener);
        dispatcher.addListener(ListenerPriority.HIGH, listener);
        dispatcher.addListener(ListenerPriority.LOW, listener);
        dispatcher.addListener(listener);

        assertTrue(dispatcher.removeListener(listener));
        assertFalse(dispatcher.hasListener(listener));

        dispatcher.dispatch("probe", new ProbeEvent());
        assertEquals(0, calls.get());
    }

    @Test
    void removingConsumerRemovesEveryRegistration() {
        EventDispatcher<ProbeEvent, ProbeListener, String> dispatcher = new EventDispatcher<>();
        AtomicInteger calls = new AtomicInteger();
        EventConsumer<ProbeEvent, String> consumer =
                (type, event) -> calls.incrementAndGet();

        dispatcher.addConsumer("first", consumer);
        dispatcher.addConsumer("second", consumer);
        dispatcher.addConsumer("first", consumer);

        assertTrue(dispatcher.hasConsumer(consumer));
        assertTrue(dispatcher.removeConsumer(consumer));
        assertFalse(dispatcher.hasConsumer(consumer));

        dispatcher.dispatch("first", new ProbeEvent());
        dispatcher.dispatch("second", new ProbeEvent());
        assertEquals(0, calls.get());
    }

    @Test
    void nullEventTypeSelectsOnlyGlobalConsumers() {
        EventDispatcher<ProbeEvent, ProbeListener, String> dispatcher = new EventDispatcher<>();
        AtomicInteger globalCalls = new AtomicInteger();
        AtomicInteger typedCalls = new AtomicInteger();

        dispatcher.addConsumer((type, event) -> globalCalls.incrementAndGet());
        dispatcher.addConsumer("specific", (type, event) -> typedCalls.incrementAndGet());

        assertEquals(1, dispatcher.getConsumers((String) null).size());

        dispatcher.dispatch(null, new ProbeEvent());

        assertEquals(1, globalCalls.get());
        assertEquals(0, typedCalls.get());
    }

    @Test
    void consumeIsAtomicAcrossThreads() throws InterruptedException, ExecutionException, TimeoutException {
        ProbeEvent event = new ProbeEvent();
        int workers = 16;
        ExecutorService executor = Executors.newFixedThreadPool(workers);
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < workers; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Start signal timed out");
                    }
                    return event.consume();
                }));
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS), "Workers did not become ready");
            start.countDown();

            int successfulConsumers = 0;
            for (Future<Boolean> result : results) {
                if (result.get(5, TimeUnit.SECONDS)) {
                    successfulConsumers++;
                }
            }

            assertEquals(1, successfulConsumers);
            assertTrue(event.isConsumed());
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
