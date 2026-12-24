# Vehicle Finance System backend starter

Based on the supplied corporate case study. **Educational MVP, not a complete production lending system.**

## Stack
Java 21, Spring Boot 4.1.1, Spring Cloud 2025.1.2 (verify release availability and compatibility before build), MySQL 8.4, Gateway WebFlux, OpenFeign, Spring Security JWT (HS256 demo).

## Modules / ports
Eureka Server 8761, Gateway 8080, IAM 8081, Customer/KYC 8082, Dealer 8083, Vehicle 8084, Loan 8085.
Each module has its own MySQL schema. IDs are `Long` and cross-service references are IDs, not JPA associations.

## Run locally
1. Install JDK 21, Maven 3.9+, Docker Desktop.
2. `docker compose up -d`
3. Run `mvn spring-boot:run` inside `eureka-server` first. Open http://localhost:8761.
4. In **separate terminals**, run `mvn spring-boot:run` in each service folder (IAM, Customer, Dealer, Vehicle, Loan, Gateway).
6. POST `http://localhost:8080/api/auth/register` with `{"email":"demo@example.com","password":"Password123!"}`.
6. POST `/api/auth/login` with same JSON, copy `accessToken`.
7. Send `Authorization: Bearer <token>` to protected endpoints.

Customer/KYC, Dealer, Vehicle, Loan and Gateway register `127.0.0.1` with Eureka for single-machine development. For separate hosts or containers, set `EUREKA_INSTANCE_IP` per service to an IP reachable by its callers. In Spring Tool Suite, refresh and rebuild the affected projects after external configuration changes, then stop and start the services. Check the registered addresses in Eureka and allow the gateway to refresh its registry before retrying requests.

### Local login duration
Start `iam-service` with the `local` Spring profile for one-hour access tokens. In STS, set `SPRING_PROFILES_ACTIVE=local` in the IAM launch configuration's Environment tab, or run `mvn spring-boot:run -Dspring-boot.run.profiles=local` from `iam-service`. Without `local`, tokens last 15 minutes. Set `JWT_TTL_SECONDS` to override either duration. Restart IAM and sign in again after changes. The JWT lifetime and the login response's `expiresIn` use the same number of seconds.

## APIs
- POST `/api/auth/register`, POST `/api/auth/login`
- GET `/api/customers`, GET `/api/dealers`, GET `/api/vehicles`
- POST `/api/customers`, `/api/dealers`, `/api/vehicles` are ADMIN-only (no public admin provisioning in this demo)
- POST `/api/loans` `{"vehicleId":1,"downPayment":100000,"tenureMonths":48,"priceVersion":1}`
- GET `/api/loans` returns only the signed-in user's loans
- POST `/api/loans/{id}/submit` validates vehicle version and transitions DRAFT to KYC_PENDING

## Deliberately not implemented
KYC evidence/consent and analyst review, dealer maker-checker, full vehicle price history, credit/underwriting, offers, funding, notification, audit history, outbox/events, idempotency persistence, full authorization matrix, refresh tokens, key rotation, service identities, database migrations, tests, and deployment manifests. Do not use this starter for real customers or money.

## Security notes
All services validate JWT independently. Feign forwards the caller token to vehicle service. The shared HS256 secret and `ddl-auto:update` are **local-demo shortcuts only**. For production, use asymmetric signing with JWKS, issuer/audience validation, per-service database accounts, Flyway, gateway network restrictions, RBAC + ownership checks, rate limits and idempotency. IAM roles are CUSTOMER by default; never expose self-service role elevation.

## Known limitations
No build/test executed in this environment. Check exact Cloud BOM release and Boot 4 starter artifact coordinates in your Maven repository. MySQL initialization scripts only run on a fresh data volume. `createDatabaseIfNotExist` is a dev convenience.

## Eureka discovery
All six client apps register with Eureka at `http://localhost:8761/eureka/`. Gateway routes use `lb://service-name` and Feign uses `@FeignClient(name="vehicle-service")`; both use Spring Cloud LoadBalancer. Start Eureka before the services. Registry dashboard: http://localhost:8761. The Eureka dashboard is unauthenticated in this **local demo** and must be protected or network-isolated outside development.
