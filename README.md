# Theko-Events

**Theko-Events** is a lightweight, type-safe event dispatching library for Java 14+.

It provides synchronous event delivery, listener priorities, typed routing, functional consumers, event cancellation, configurable exception handling, and a dynamic event option.

## Features

- Generic event, listener, and event-classification types.
- Listener registration with ordered priorities.
- Method-reference based routing through `EventMap`.
- Functional `EventConsumer` registrations, including global consumers.
- Event consumption to stop further propagation.
- Typed and chainable exception handlers.
- Dynamic events with string-keyed payloads.
- Thread-safe listener/consumer registration and removal.
- Immutable event-map snapshots for safe replacement during dispatch.
- No third-party runtime dependencies.

## Requirements

- Java 14 or newer.
- Maven for building from source.

## Installation

Add Theko-Events to your Maven project:

```xml
<dependency>
    <groupId>io.github.the-koroche</groupId>
    <artifactId>theko-events</artifactId>
    <version>4.0.1</version>
</dependency>
```

You can also download the JAR, sources, and Javadoc archives from the [GitHub Releases](https://github.com/the-koroche/theko-events/releases) page.

## Quick start

Create an event type and a listener interface:

```java
import org.theko.events.Event;

public final class MessageEvent extends Event {
    private final String message;

    public MessageEvent(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
```

```java
import org.theko.events.Listener;

public interface MessageListener extends Listener<MessageEvent> {
    void onMessage(MessageEvent event);
}
```

Configure the dispatcher, map an event key to a listener method, register a listener, and dispatch:

```java
import org.theko.events.EventDispatcher;
import org.theko.events.EventMap;

public final class Example {
    public static void main(String[] args) {
        EventDispatcher<MessageEvent, MessageListener, String> dispatcher =
                new EventDispatcher<>();

        EventMap<MessageEvent, MessageListener, String> eventMap =
                dispatcher.createEventMap();
        eventMap.put("message", MessageListener::onMessage);
        dispatcher.setEventMap(eventMap);

        dispatcher.addListener(event ->
                System.out.println("Received: " + event.getMessage()));

        dispatcher.dispatch("message", new MessageEvent("Hello, world!"));
    }
}
```

The event map is configured before dispatch in this example. Calling `setEventMap`
copies the supplied map into an immutable snapshot, so later changes to the original
map do not affect the dispatcher.

## Consumers

A consumer is a functional alternative to a listener implementation:

```java
dispatcher.addConsumer("message", (type, event) ->
        System.out.println("Consumer received: " + event.getMessage()));
```

Consumers can also be registered without an event key. Such consumers are global
and receive events dispatched with any non-null key:

```java
dispatcher.addConsumer((type, event) ->
        System.out.println("Dispatched event type: " + type));
```

For `dispatch(null, event)`, listener handlers are skipped and only global
consumers are invoked.

The same consumer instance may be registered multiple times. Calling
`removeConsumer(consumer)` removes every registration of that consumer, regardless
of event key or priority. The equivalent rule applies to `removeListener(listener)`.

## Listener priorities

Lower numeric values run first. The predefined priorities are:

| Priority | Value |
|---|---:|
| `CRITICAL` | 0 |
| `HIGH` | 25 |
| `NORMAL` | 50 |
| `LOW` | 75 |
| `LOWEST` | 100 |

Create custom priorities with any non-negative integer:

```java
dispatcher.addListener(new ListenerPriority(10), listener);
```

Listeners are dispatched before consumers. Within each group, items are ordered
by priority; registrations with equal priority retain their registration order.

## Event consumption

A listener or consumer can stop further event propagation:

```java
dispatcher.addListener(event -> {
    if (event.getMessage().isEmpty()) {
        event.consume();
    }
});
```

The first successful call to `consume()` changes the event state and returns
`true`. Subsequent calls return `false`. The consumed state is atomic.

## Exception handling

The dispatcher installs a default `Throwable` handler that reports unhandled
exceptions to `System.err`. Register a more specific handler to override that
fallback for a particular exception type:

```java
dispatcher.addExceptionHandler(IllegalStateException.class,
        (listener, event, exception) ->
                System.err.println("Listener failed: " + exception.getMessage()));
```

Handlers are checked in reverse registration order. The most recently registered
matching handler runs first. If a handler itself throws, the dispatcher reports
that failure and continues to the next matching handler. The default handler is
the final fallback unless it has been explicitly replaced.

`EventExceptionHandler.andThen(...)` is also available for composing callbacks.

## Dynamic events

When a dedicated event class is unnecessary, use `DynamicEventDispatcher`:

```java
import org.theko.events.DynamicEvent;
import org.theko.events.DynamicEventDispatcher;

DynamicEventDispatcher dispatcher = new DynamicEventDispatcher();

dispatcher.addConsumer("user.login", (type, event) -> {
    String username = (String) event.get("username");
    System.out.println("User logged in: " + username);
});

dispatcher.dispatch("user.login", new DynamicEvent()
        .with("username", "theko")
        .with("source", "desktop"));
```

A `DynamicEvent` stores values as `Object`; callers are responsible for checking
and converting payload types. Individual payload reads and writes are thread-safe,
but mutable objects stored as payload values are not made thread-safe by the event.

## Thread safety and dispatch model

Dispatch is synchronous and runs on the thread that calls `dispatch`. The library
does not create threads or schedule callbacks.

The following operations are safe to perform concurrently with dispatch:

- Registering and removing listeners and consumers.
- Reading listener and consumer snapshots.
- Replacing the dispatcher's event map.
- Registering exception handlers.
- Reading and writing individual `DynamicEvent` payload entries.
- Consuming an event.

Listener and consumer callbacks may therefore run concurrently when multiple
threads dispatch events at the same time. Applications must make callback
implementations and shared state safe for their own concurrency model. Event
payload classes should generally be immutable; thread-safe dispatcher collections
cannot protect mutable user-owned objects.

`EventMap` itself is a mutable `HashMap` and is not thread-safe. Build or modify
an event map before passing it to `setEventMap`; the dispatcher keeps its own
immutable copy.

## Building from source

Run the test suite:

```bash
mvn test
```

Build the library, source JAR, and Javadoc JAR:

```bash
mvn package
```

GPG signing is optional for local builds. To enable the release-signing profile,
configure your GPG key and run:

```bash
mvn verify -Dgpg.sign=true
```

## Project layout

```text
src/
  main/java/org/theko/events/   Library sources
  test/java/                    JUnit 5 tests
pom.xml                         Maven build configuration
LICENSE                         MIT license
```

## License

Theko-Events is distributed under the [MIT License](LICENSE).
