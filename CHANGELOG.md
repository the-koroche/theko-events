# Changelog

All notable changes to Theko-Events are documented here.

## [4.0.1] - 2026-12-10

### Fixed

- Custom exception handlers now run before the default `Throwable` fallback.
- Removing a listener removes every registration across all priorities.
- Removing a consumer removes every registration across event types and priorities.
- Dispatching with a null event type now invokes only global consumers.
- Corrected the `ListenersManageable` and `EventMap` Javadoc examples.

### Thread safety

- Listener and consumer registrations use copy-on-write snapshots.
- Listener and consumer add/remove operations are coordinated to avoid races between duplicate registrations and removal.
- Event consumption now uses an atomic compare-and-set operation.
- Event-map replacement now publishes a complete immutable snapshot.
- Dynamic-event payload reads and writes are synchronized individually.

### Documentation and build

- Rewrote the README with API examples, dispatch semantics, concurrency guarantees, and build instructions.
- Expanded and corrected public Javadocs.
- Kept GPG signing opt-in through the `release-signing` Maven profile.
- Configured Maven to compile against Java 14 and fail the Javadoc build on documentation errors.

## [4.0.0] - 2026-08-25

- Introduced the 4.x event-dispatcher API.
- Added listener and consumer management, event mapping, priorities, and exception handling.
