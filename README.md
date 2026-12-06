<div align="center">

# HomeSpace API Gateway

**Single entry point for every client: JWT validation, routing, rate limiting and resilience.**

**English** · [Tiếng Việt](README.vi.md)

![Java 21](https://img.shields.io/badge/Java%2021-2563eb?style=flat-square) ![Spring Cloud Gateway](https://img.shields.io/badge/Spring%20Cloud%20Gateway-2563eb?style=flat-square) ![Redis](https://img.shields.io/badge/Redis-2563eb?style=flat-square) ![Resilience4j](https://img.shields.io/badge/Resilience4j-2563eb?style=flat-square) ![Last commit](https://img.shields.io/github/last-commit/homespace-platform/hs-gateway-server?style=flat-square&label=last%20commit) ![Commits](https://img.shields.io/github/commit-activity/t/homespace-platform/hs-gateway-server?style=flat-square&label=commits) [![CI](https://img.shields.io/github/actions/workflow/status/homespace-platform/hs-gateway-server/publish-image.yml?style=flat-square&label=build)](https://github.com/homespace-platform/hs-gateway-server/actions)

</div>

---

## Overview

The gateway is the only public backend endpoint (`api.homespace.id.vn`, port `8080`). It verifies Keycloak JWTs, applies per-IP rate limits, rewrites paths, protects downstream services with circuit breakers and forwards the authenticated identity as trusted `X-User-*` headers signed with an internal shared secret.

## Key features

- **Security** — verifies JWTs against the Keycloak JWKS and authorises paths.
- **Rate limiting** — Redis token bucket per client IP.
- **Service discovery** — load-balanced routes (`lb://`) through Eureka.
- **Resilience** — circuit breaker stops cascading failures.
- **Identity propagation** — injects `X-User-Id`, `X-User-Email`, `X-User-Role` and more.

## Role in the platform

| | |
|---|---|
| **Port / endpoint** | `8080` |
| **Depends on** | Eureka, Keycloak (JWKS), Redis |
| **Used by** | hs-web-app, hs-admin-portal, hs-mobile-app |
| **Deployment** | Docker image → Dokploy Compose |

### Architecture

```mermaid
flowchart LR
    web["Web<br/>Next.js"] & mobile["Mobile<br/>Expo"] & admin["Admin<br/>React + Vite"] --> gw["API Gateway<br/>:8080"]
    gw --> core["Core API<br/>:8081"] & ai["AI Service<br/>:8084"] & chat["Chat<br/>:8082"] & news["News<br/>:8083"] & notif["Notification<br/>:8085"]
    gw -. discovery .-> eureka["Discovery<br/>:8761"]
    kc["Keycloak"] -. JWT .-> gw
    core --> pg[("PostgreSQL")] & redis[("Redis")]
    core --> chain["Smart contracts<br/>Sepolia"]
    ai --> pgv[("pgvector")] & mongo[("MongoDB")]
    ai -. price model .- ml["Machine learning lab"]
    chat & news & notif --> mongo
    core & chat & news & kc --> kafka{{"Kafka"}} --> notif
    classDef cur fill:#2563eb,stroke:#1e3a8a,color:#fff,stroke-width:3px
    class gw cur
```

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1, Spring Cloud Gateway (WebFlux), Spring Cloud 2025.1 |
| Data | Redis (rate limiter) |
| Resilience | Resilience4j circuit breaker |

## Getting started

**Prerequisites:** JDK 21, a running Eureka (`hs-discovery-server`), Redis and Keycloak (`hs-infra`).

**Run locally**

```bash
cp .env.example .env
./mvnw spring-boot:run
```

**Test and build**

```bash
./mvnw test
```

## Configuration

Environment variables only (see `.env.example`): `EUREKA_CLIENT_SERVICE_URL`, `JWT_JWK_SET_URI`, `JWT_ISSUER_URI`, `CORS_ALLOWED_ORIGINS`, `REDIS_*`, `GATEWAY_RATE_LIMITER_*`, `GATEWAY_INTERNAL_SECRET`. The internal secret must be identical in the gateway, core, AI and notification services and must be at least 32 random characters.

## Project structure

| Path | Description |
|---|---|
| `src/main/java` | Security, filters, route configuration |
| `src/main/resources` | `application.properties` |
| `deploy/` | Dokploy deployment guide |
| `compose.production.yml` | Production Compose file |

## Documentation

- [Dokploy deployment](deploy/dokploy.md)
- [Request flow and local AI setup notes](docs/DEV_NOTES.md)

## Related repositories

[`hs-discovery-server`](https://github.com/homespace-platform/hs-discovery-server) · [`hs-core-api`](https://github.com/homespace-platform/hs-core-api) · [`hs-infra`](https://github.com/homespace-platform/hs-infra) · [`hs-web-app`](https://github.com/homespace-platform/hs-web-app)

---

<div align="center">

Part of **[HomeSpace Platform](https://github.com/homespace-platform)**

</div>
