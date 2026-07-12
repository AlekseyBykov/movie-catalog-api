## Movie Catalog API

Movie Catalog API is a lightweight REST-style HTTP service built with Java 21 and the JDK `HttpServer`, without Spring
or other web frameworks.

The project explores how a small HTTP application can evolve through incremental refactoring toward a **Ports and
Adapters (Hexagonal)** architecture while remaining independent from both the HTTP framework and the persistence
implementation.

## Architecture

The project follows a Ports and Adapters (Hexagonal) architecture:

```text
                HTTP
                  │
                  ▼
        Incoming adapters
                  │
                  ▼
       Application services
                  │
                  ▼
              Domain model
                  │
                  ▼
         Repository ports
                  │
                  ▼
        Outgoing adapters
```

The application core depends only on abstractions. HTTP transport, routing, serialization and persistence are infrastructure concerns and can evolve independently from the business logic.

## Current features

- JDK `HttpServer` based HTTP server
- REST-style Movie Catalog API
- In-memory repository
- Explicit HTTP routing
- Centralized HTTP error handling
- Path parameter routing (`/movies/{id}`)
- JSON request/response handling
- Manual dependency injection (Composition Root)
