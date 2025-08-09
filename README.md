# Snow Broker API

Spring Boot implementation of a ServiceNow (SNOW) broker, mirroring an existing Node/Express service.

Technologies: Spring Boot, OpenFeign (OkHttp), MapStruct, Lombok, Spring Validation, WireMock, RestAssured, and Springdoc OpenAPI.

## Contents
- Overview
- Prerequisites
- Quick start
- Configuration
  - ServiceNow credentials
  - Endpoints
  - Proxy (single URL)
  - Timeouts
  - Profiles
- Running
- Testing
- WireMock (offline development)
- OpenAPI docs
- Secrets

## Overview
This service validates and retrieves ServiceNow entities (change records, incidents, and assignment groups) and exposes REST endpoints:

- `GET /change/{group}/{changeRecord}`
- `GET /validate/change/{group}/{changeRecord}`
- `GET /incident/{incident}`
- `GET /validate/incident/{incident}`

## Prerequisites
- Java 17+
- Maven 3.9+

## Quick start
```bash
mvn clean verify
mvn spring-boot:run
```

## Configuration
Application properties live in `src/main/resources/application.properties`. Override via environment variables or Spring profiles as needed.

### ServiceNow credentials
- `snow.url` (e.g., `https://your-instance.service-now.com`)
- `snow.client-id`
- `snow.client-secret`
- `snow.username`
- `snow.password`

### Endpoints (override if your instance differs)
- `snow.endpoints.oauth-token=/oauth_token.do`
- `snow.endpoints.change-request=/api/now/table/change_request`
- `snow.endpoints.incident=/api/now/table/incident`
- `snow.endpoints.assignment-group=/api/now/table/sys_user_group`

### Proxy (single URL)
Proxy is optional. To enable it, set only this property; if absent or empty, no proxy is used.

```properties
snow.proxy.url=http://user:pass@proxy.example.com:8080
```

Notes:
- Username/password are optional; if present, they will be used for proxy authentication.
- URL-encode special characters in credentials (e.g., `pass@word` → `pass%40word`).

### Timeouts
- `snow.timeout-ms=10000` (default 10s) applies to connect/read/write timeouts for outbound calls.

### Profiles
- Default: uses `snow.url` to call real SNOW.
- `wiremock`: configure `snow.url=http://localhost:8081` in `application-wiremock.properties` and run WireMock locally.
- `test`: used by integration tests; Feign base URL is set to a dynamic WireMock port.

## Running
```bash
mvn spring-boot:run
```

Run with WireMock profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=wiremock
```

## Testing
- Unit tests: controllers, services, clients
- Integration tests: RestAssured + WireMock (`com.example.snowbroker.it.*IT`)
- Karate parity tests (optional): compare responses with the original Express service

Run Karate profile:
```bash
mvn -Pkarate-test -Dspring.baseUrl=http://localhost:4000 -Dexpress.baseUrl=http://localhost:3000 test
```

## WireMock (offline development)
Root-level stubs are under the `wiremock/` directory.

Run a local WireMock for manual testing:
```bash
cd wiremock
java -jar wiremock-standalone-3.13.0.jar --port 8081
```

Point the app to WireMock via profile:
```properties
spring.profiles.active=wiremock
```

Directory layout expected by WireMock:
```
wiremock/
  mappings/
  __files/
```

JUnit tests use `@AutoConfigureWireMock(port = 0)` and templates under `src/test/resources/wiremock` loaded by `SnowApiStub`.

## OpenAPI docs
Springdoc UI is available when the app is running at `/swagger-ui.html`.

## Secrets
Do not commit secrets. Provide values via environment variables or externalized configuration at runtime.
