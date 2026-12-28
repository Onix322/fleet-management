# Fleet Management

> **In short:** A Java 21 fleet-management backend built as a modular monolith with embedded Tomcat, Jersey, Guice, Hibernate, and PostgreSQL.
>
> **Start here:** [Quick start](#quick-start) · [Framework](docs/FRAMEWORK.md) · [Application](docs/APPLICATION.md)

## Documentation

| Layer | Document | Contents |
| --- | --- | --- |
| Framework | [docs/FRAMEWORK.md](docs/FRAMEWORK.md) | Technical modules, contracts, startup, DI, persistence, extension points |
| Framework | [docs/CONFIGURATION.md](docs/CONFIGURATION.md) | Configuration source, property ownership (general, database connection, Hibernate), type parsing |
| Application | [docs/APPLICATION.md](docs/APPLICATION.md) | Implementation model for features, entities, services, repositories, and REST resources |
| Application | [docs/API.md](docs/API.md) | HTTP conventions, resource patterns, errors, pagination, and versioning |
| Development | [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) | Build, run, IDE setup, conventions, testing |

---

Backend application for fleet management, written in Java 21 and organized as a Maven multi-module project.

The application runs on an embedded Apache Tomcat server, exposes a JAX-RS (Jersey) REST layer, uses Google Guice for dependency injection, and persists data with Hibernate / JPA on PostgreSQL. PostgreSQL and Hibernate are the **default implementations** of the `Database` and `ORM` contracts; both can be replaced by binding the same contracts to different implementations. Each HTTP request keeps one persistence session open until the response is serialized, so lazy associations load on demand.

## Overview

Fleet Management is split into a framework layer, a support module, and an application layer:

| Layer | Modules | Change profile |
| --- | --- | --- |
| Framework | `config`, `persistence`, `server`, `launcher` | Stable technical infrastructure and contracts |
| Support | `initializer`, `http-core` | Generic repository/entity registration; HTTP primitives, error exceptions and mapper |
| Application | `app` | Fleet-management features, REST resources, and entities; evolves frequently |

The framework provides configuration, persistence, and HTTP hosting behind contracts. It ships with **PostgreSQL** and **Hibernate** as the default `Database` and `ORM` implementations; the application composes those contracts into fleet-management features.

Detailed framework documentation: [docs/FRAMEWORK.md](docs/FRAMEWORK.md).  
Detailed application documentation: [docs/APPLICATION.md](docs/APPLICATION.md).

---

## Technology stack

| Technology | Role |
| --- | --- |
| Java 21 | Language and runtime |
| Maven | Build and module management |
| Apache Tomcat (embedded) | Servlet container |
| Jersey (JAX-RS) | REST layer |
| Google Guice | Dependency injection |
| HK2 Guice Bridge | Jersey ↔ Guice integration |
| Hibernate ORM | Persistence (default `ORM` implementation) |
| Jakarta Persistence | JPA API used by the ORM layer |
| PostgreSQL JDBC Driver | Database driver (default `Database` implementation) |
| Jackson | JSON serialization |
| SLF4J + Logback | Logging |
| Lombok | Boilerplate reduction |
| JUnit Jupiter + Mockito | Testing |

PostgreSQL and Hibernate are defaults, not hard-coded dependencies. Exact versions are declared in the parent [`pom.xml`](pom.xml).

---

## Architecture at a glance

```mermaid
graph TD
    subgraph Framework["Framework layer"]
        Config[config]
        Persistence[persistence]
        Server[server]
        Launcher[launcher]
    end

    subgraph Support["Support"]
        Initializer[initializer]
    end

    App[app<br/>application layer]

    Launcher --> App
    Launcher --> Server
    Launcher --> Persistence
    Launcher --> Initializer
    Launcher --> Config

    App --> Persistence
    App --> Server
    App --> Initializer
    App --> Config

    Initializer --> Persistence
    Persistence --> Config
    Server --> Config
```

| Module | Layer | Responsibility |
| --- | --- | --- |
| `config` | Framework | `Configuration` contract; loads and typed-reads `application.properties` |
| `persistence` | Framework | `Database` and `ORM` contracts, `BaseRepository`, PostgreSQL/Hibernate implementations, request-scoped session filter |
| `server` | Framework | `Server` contract; embedded Tomcat, Jersey servlet, Guice/HK2 bridges |
| `launcher` | Framework | `LauncherModule`, the composition root, and the application entry point |
| `initializer` | Support | `InitializerModule` and `TypeFactory` for generic repositories and entity registration |
| `http-core` | Support | HTTP primitives (`HttpMethod`), HTTP/WebDAV error exceptions on top of `Response.Status`, plus their `ExceptionMapper` |
| `app` | Application | Feature modules, JAX-RS resources, domain model, JPA entities |

Framework modules are documented in [docs/FRAMEWORK.md](docs/FRAMEWORK.md). The application layer is documented in [docs/APPLICATION.md](docs/APPLICATION.md).

---

## Requirements

- JDK 21
- Maven 3.9 or newer
- PostgreSQL reachable at the configured host and port
- Optional: IntelliJ IDEA (open the repository root as a Maven project)

The default connection settings and all runtime properties are defined in [`config/src/main/resources/application.properties`](config/src/main/resources/application.properties).

---

## Quick start

### 1. Prepare the database

Make sure PostgreSQL is running and that the database and credentials match the configuration in `config/src/main/resources/application.properties`.

See [docs/CONFIGURATION.md](docs/CONFIGURATION.md) for the property reference. The default schema strategy is `hibernate.hbm2ddl.auto=create-drop`, so the schema is recreated on every startup.

### 2. Build

```bash
mvn -o package
```

The build produces one library JAR per module under each module's `target/` directory.

### 3. Run

The entry point is `com.onix322.launcher.LauncherModule`.

**From IntelliJ IDEA:**

1. Open the project as a Maven project.
2. Make sure the project SDK is JDK 21 and annotation processing is enabled.
3. Run the `main` method in `launcher/src/main/java/com/onix322/launcher/LauncherModule.java`.

**From the command line:**

```bash
mvn -o -DskipTests install
mvn -pl launcher exec:java -Dexec.mainClass=com.onix322.launcher.LauncherModule
```

The second command uses the Maven Exec plugin, which Maven resolves from the configured repositories. `LauncherModule.main` calls `Server.launch(new LauncherModule())`.

### 4. Verify

```bash
curl -i http://localhost:8080/
```

A missing resource produces a `404`; the important check is that Tomcat answers. See [docs/API.md](docs/API.md) for HTTP conventions.

The application listens on port `8080` by default and blocks the main thread on the Tomcat `await()` loop.

---

## Configuration

Configuration is loaded from `config/src/main/resources/application.properties` at startup.

The complete property reference, supported types, and Guice binding behavior are documented in [docs/CONFIGURATION.md](docs/CONFIGURATION.md). The source of truth for values is the properties file itself.

[docs/CONFIGURATION.md](docs/CONFIGURATION.md) separates the general properties from the implementation-specific ones: `server.*` (server and Jersey) and `database.url`, `database.user`, `database.password` (generic database connection) are independent of any particular database or ORM, while `hibernate.*` belongs to the default Hibernate implementation.

---

## API

HTTP conventions and endpoint patterns are documented in [docs/API.md](docs/API.md).

The application exposes REST resources from the `app` module. Adding or changing an endpoint is an application-layer change; see [docs/APPLICATION.md](docs/APPLICATION.md).
