# 🚀 SpaceTravel — Interplanetary Ticket Booking System

A Java training project using **Hibernate**, **Flyway**, and **H2** to implement CRUD services for an interplanetary transport company.

---

## 📋 Table of Contents

- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Data Model](#data-model)
- [Database Migrations](#database-migrations)
- [CRUD Services](#crud-services)
- [Validation](#validation)
- [How to Run](#how-to-run)
- [Tests](#tests)

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Main language |
| Gradle | 8.6 | Build system |
| Hibernate ORM | 6.4.4 | JPA provider, ORM mappings |
| H2 Database | 2.2.224 | In-memory database |
| Flyway | 10.10.0 | DB versioning and migrations |
| SLF4J + Logback | 2.0.12 / 1.5.3 | Logging |
| JUnit 5 | 5.10.2 | Unit testing |

---

## 📁 Project Structure

```
spacetravel/
├── build.gradle                          # Gradle configuration
├── settings.gradle
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/
    │   │   ├── Main.java                 # Entry point with CRUD demo
    │   │   ├── entity/
    │   │   │   ├── Client.java           # Client entity
    │   │   │   ├── Planet.java           # Planet entity
    │   │   │   └── Ticket.java           # Ticket entity (ManyToOne)
    │   │   ├── service/
    │   │   │   ├── ClientCrudService.java
    │   │   │   ├── PlanetCrudService.java
    │   │   │   └── TicketCrudService.java
    │   │   └── util/
    │   │       └── HibernateUtil.java    # Flyway + EMF initialisation
    │   └── resources/
    │       ├── META-INF/
    │       │   └── persistence.xml       # Hibernate configuration
    │       ├── logback.xml               # Logging configuration
    │       └── db/migration/
    │           ├── V1__create_db.sql     # Migration: schema
    │           └── V2__populate_db.sql   # Migration: seed data
    └── test/
        └── java/com/spacetravel/
            ├── ClientCrudServiceTest.java
            ├── PlanetCrudServiceTest.java
            └── TicketCrudServiceTest.java
```

---

## 🗄 Data Model

### Client

| Field | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` | PK, AUTO_INCREMENT |
| `name` | `VARCHAR(200)` | NOT NULL, length 3–200 |

### Planet

| Field | Type | Constraints |
|---|---|---|
| `id` | `VARCHAR(50)` | PK, only `[A-Z0-9]+` |
| `name` | `VARCHAR(500)` | NOT NULL, length 1–500 |

### Ticket

| Field | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` | PK, AUTO_INCREMENT |
| `created_at` | `TIMESTAMP` | NOT NULL, UTC |
| `client_id` | `BIGINT` | FK → `client(id)` ON DELETE CASCADE |
| `from_planet_id` | `VARCHAR(50)` | FK → `planet(id)` |
| `to_planet_id` | `VARCHAR(50)` | FK → `planet(id)` |

### Relationships (ERD)

```
Client  ──────< Ticket >────── Planet (from)
                    └────────── Planet (to)
```

- `Client` → `Ticket`: **One-to-Many** (one client can have many tickets)
- `Planet` → `Ticket`: **One-to-Many** × 2 (departure / arrival planet)
- `Ticket` → `Client`: **Many-to-One**
- `Ticket` → `Planet`: **Many-to-One** × 2

---

## 🗃 Database Migrations

Flyway runs migrations automatically on application startup (inside `HibernateUtil`).

### V1\_\_create\_db.sql
Creates all three tables with full constraints (PK, FK, CHECK):
- `client`
- `planet`
- `ticket` with foreign keys to `client` and `planet`

### V2\_\_populate\_db.sql
Seeds the database with initial data:
- **5 planets**: Earth, Mars, Venus, Jupiter, Saturn
- **10 clients**: Alice Johnson, Bob Smith, Carol White…
- **10 tickets**: various routes between planets

---

## ⚙️ CRUD Services

### ClientCrudService

```java
ClientCrudService service = new ClientCrudService();

// Create
Client client = service.create("Alice Johnson");

// Read
Optional<Client> found = service.findById(1L);
List<Client> all = service.findAll();

// Update
service.update(1L, "Alice Smith");

// Delete
service.delete(1L);
```

### PlanetCrudService

```java
PlanetCrudService service = new PlanetCrudService();

Planet planet = service.create("NEPTUNE", "Neptune");
Optional<Planet> found = service.findById("MARS");
service.update("MARS", "Mars (Red Planet)");
service.delete("NEPTUNE");
```

### TicketCrudService

```java
TicketCrudService service = new TicketCrudService();

// Requires existing client and planets in the DB
Ticket ticket = service.create(1L, "EARTH", "MARS");

List<Ticket> all = service.findAll();                  // uses JOIN FETCH
List<Ticket> byClient = service.findByClientId(1L);

service.update(ticket.getId(), null, "MARS", "VENUS"); // null = keep existing
service.delete(ticket.getId());
```

---

## ✅ Validation

| Scenario | Exception |
|---|---|
| Client name < 3 characters | `IllegalArgumentException` |
| Client name > 200 characters | `IllegalArgumentException` |
| Planet ID contains lowercase or special characters | `IllegalArgumentException` |
| `clientId = null` when creating a ticket | `IllegalArgumentException` |
| `fromPlanetId = null` or `toPlanetId = null` | `IllegalArgumentException` |
| Client with given ID does not exist | `IllegalArgumentException: Client not found` |
| Planet with given ID does not exist | `IllegalArgumentException: Planet not found` |

---

## 🚀 How to Run

### Requirements
- Java 17+
- Gradle 8.6+ (or IntelliJ IDEA — it picks up Gradle automatically)

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/YOUR_USERNAME/spacetravel.git
cd spacetravel

# 2. Run the main class (demonstrates all CRUD operations)
./gradlew run

# 3. Run all tests
./gradlew test
```

> **Note:** H2 is an in-memory database — data exists only for the lifetime of the process.
> Flyway migrations run automatically on every startup.

### ⚠️ persistence.xml — package name

If IntelliJ generated your project with a different base package (e.g. `com.example`),
open `src/main/resources/META-INF/persistence.xml` and update the `<class>` entries:

```xml
<!-- change com.spacetravel to your actual package -->
<class>com.example.entity.Client</class>
<class>com.example.entity.Planet</class>
<class>com.example.entity.Ticket</class>
```

Alternatively, replace the `<class>` tags with a single line and Hibernate will
auto-discover all `@Entity` classes on the classpath:

```xml
<exclude-unlisted-classes>false</exclude-unlisted-classes>
```

---

## 🧪 Tests

The project contains **32 test cases** (JUnit 5):

- `ClientCrudServiceTest` — 10 tests: create / read / update / delete + edge cases
- `PlanetCrudServiceTest` — 10 tests: ID format validation + full CRUD
- `TicketCrudServiceTest` — 12 tests: full CRUD + all invalid-data scenarios

```bash
./gradlew test

# HTML report:
# build/reports/tests/test/index.html
```

---

## 🏗 How It Works

```
Application start
     │
     ▼
HibernateUtil (static initialiser)
     │
     ├─► Flyway.migrate()
     │     ├── V1__create_db.sql    (creates tables)
     │     └── V2__populate_db.sql  (seeds data)
     │
     └─► Persistence.createEntityManagerFactory("spacetravel")
               │
               └── persistence.xml  (H2 + Hibernate settings)
```

---

