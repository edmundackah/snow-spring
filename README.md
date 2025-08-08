# Snow Broker API

A Spring Boot port of the Node/Express ServiceNow (SNOW) broker, mirroring the API contract and behavior. It uses OpenFeign for SNOW calls, MapStruct for mapping, Lombok for models, a global exception handler, and WireMock for offline development.

## Endpoints
- `GET /change/{group}/{changeRecord}`
- `GET /validate/change/{group}/{changeRecord}`
- `GET /incident/{incident}`
- `GET /validate/incident/{incident}`

## Configuration
Application properties are in `src/main/resources/application.properties`. Override via profiles.

Required properties:
- `snow.url` (e.g. `https://your-instance.service-now.com`)
- `snow.client-id`
- `snow.client-secret`
- `snow.username`
- `snow.password`

SNOW endpoints (override if needed):
- `snow.endpoints.oauth-token=/oauth_token.do`
- `snow.endpoints.change-request=/api/now/table/change_request`
- `snow.endpoints.incident=/api/now/table/incident`
- `snow.endpoints.assignment-group=/api/now/table/sys_user_group`

Profiles:
- Default: real SNOW URL from `snow.url`
- `wiremock`: set `snow.url=http://localhost:8081` in `application-wiremock.properties`
- `test`: used by integration tests (sets `snow.url` to WireMock dynamic port)

## WireMock for Offline Development
Root-level stubs for a standalone WireMock server live under the repository `wiremock/` directory as requested.

To run a local WireMock for manual testing:

```bash
# 1) Download the standalone JAR (place it in the repo root)
#   See: WireMock standalone JAR downloads
# 2) Start WireMock on port 8089 and point it to the ./wiremock folder
java -jar wiremock-standalone.jar --port 8089 --root-dir ./wiremock
```

Then point the app to WireMock:

```properties
snow.url=http://localhost:8089
spring.profiles.active=wiremock
```

Directory layout expected by WireMock:
```
wiremock/
  mappings/           # JSON stub mappings
  __files/            # (optional) response bodies if using bodyFileName in mappings
```

WireMock (JUnit) uses dynamic ports via `@AutoConfigureWireMock(port = 0)` and test JSON templates under `src/test/resources/wiremock` loaded by `SnowApiStub`.

## Building & Running

Build:
```bash
mvn clean verify
```

Run locally:
```bash
mvn spring-boot:run
```

Run with WireMock profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=wiremock
```

## Tests
- Unit tests (Surefire): controllers, services, clients
- Integration tests (Failsafe + RestAssured + WireMock): `com.example.snowbroker.it.*IT`
- Karate parity tests (optional profile): compares Spring vs Express responses

Karate profile:
```bash
mvn -Pkarate-test -Dspring.baseUrl=http://localhost:4000 -Dexpress.baseUrl=http://localhost:3000 test
```


## Secrets

Do not commit secrets. Use environment variables or externalised configuration to populate required properties at runtime.
