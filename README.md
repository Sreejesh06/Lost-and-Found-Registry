# Lost & Found Registry

Spring Boot application for managing lost and found items on campus. Students can report lost items, staff can log found items, and administrators can reconcile matches.

## Tech Stack
- Java 17, Spring Boot 3 (Web, Data JPA, Thymeleaf)
- H2 in-memory database for quick start (PostgreSQL ready for production)
- Maven for build and dependency management

## Getting Started

### Prerequisites
- JDK 17+
- Maven 3.9+

### Clone & Run (default H2 profile)
```bash
git clone https://github.com/Sreejesh06/Lost-and-Found-Registry.git
cd Lost-and-Found-Registry
mvn spring-boot:run
```

The application starts on `http://localhost:8080`. The H2 console is available at `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:mem:lostfounddb`, user `sa`, and empty password.

### Switch to PostgreSQL
1. Create a database (default name `lostfounddb`).
2. Edit `src/main/resources/application.properties` and comment the H2 section while uncommenting the PostgreSQL block.
3. Update the URL, username, and password for your environment.
4. Restart the application.

### Build Jar & Run
```bash
mvn clean package
java -jar target/lostfound-registry-0.0.1-SNAPSHOT.jar
```

### Run Tests
```bash
mvn test
```

## Project Structure
```
src/main/java/com/lostfound/
├── controller      # REST & Thymeleaf controllers
├── dto             # Form/request payloads
├── model           # JPA entities and enums
├── repository      # Spring Data repositories
└── service         # Business services
```

Templates for basic UI live in `src/main/resources/templates`, and static assets in `src/main/resources/static`.

## API Overview
- `POST /api/users` – register a user
- `GET /api/users` – list users
- `POST /api/items?reporterId={id}` – create a lost/found item report
- `GET /api/items` – list items
- `GET /api/items/{id}` – item details
- `PUT /api/items/{id}` – update item details or status
- `DELETE /api/items/{id}` – remove an item
- `GET /api/items/search?name|category|location=` – search inventory
- `POST /api/item-logs` – track item lifecycle events
- `GET /api/item-logs/item/{id}` – timeline for an item
- `GET /api/reports/lost-items` – report of currently lost items
- `GET /api/reports/found-items` – report of currently found items

## Next Steps
- Add authentication/authorization (Spring Security with USER/ADMIN roles)
- Replace DTOs with validated request objects
- Support media uploads for item photos
- Integrate notifications when potential matches appear

