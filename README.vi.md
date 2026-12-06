<div align="center">

# HomeSpace API Gateway

**Cổng vào duy nhất cho mọi client: xác thực JWT, định tuyến, giới hạn tốc độ và chịu lỗi.**

**Tiếng Việt** · [English](README.md)

![Java 21](https://img.shields.io/badge/Java%2021-2563eb?style=flat-square) ![Spring Cloud Gateway](https://img.shields.io/badge/Spring%20Cloud%20Gateway-2563eb?style=flat-square) ![Redis](https://img.shields.io/badge/Redis-2563eb?style=flat-square) ![Resilience4j](https://img.shields.io/badge/Resilience4j-2563eb?style=flat-square) ![Last commit](https://img.shields.io/github/last-commit/homespace-platform/hs-gateway-server?style=flat-square&label=last%20commit) ![Commits](https://img.shields.io/github/commit-activity/t/homespace-platform/hs-gateway-server?style=flat-square&label=commits) [![CI](https://img.shields.io/github/actions/workflow/status/homespace-platform/hs-gateway-server/publish-image.yml?style=flat-square&label=build)](https://github.com/homespace-platform/hs-gateway-server/actions)

</div>

---

## Tổng quan

Gateway là điểm vào backend công khai duy nhất (`api.homespace.id.vn`, cổng `8080`). Gateway xác thực JWT Keycloak, giới hạn tốc độ theo IP, viết lại đường dẫn, bảo vệ service phía sau bằng circuit breaker và chuyển danh tính đã xác thực qua các header `X-User-*` kèm secret nội bộ dùng chung.

## Tính năng chính

- **Bảo mật** — xác thực JWT theo JWKS của Keycloak và phân quyền theo đường dẫn.
- **Giới hạn tốc độ** — token bucket trên Redis theo IP client.
- **Service discovery** — route cân bằng tải (`lb://`) qua Eureka.
- **Chịu lỗi** — circuit breaker chặn lỗi dây chuyền.
- **Chuyển danh tính** — gắn `X-User-Id`, `X-User-Email`, `X-User-Role`… cho service phía sau.

## Vai trò trong hệ thống

| | |
|---|---|
| **Cổng / điểm truy cập** | `8080` |
| **Phụ thuộc** | Eureka, Keycloak (JWKS), Redis |
| **Được dùng bởi** | hs-web-app, hs-admin-portal, hs-mobile-app |
| **Triển khai** | Docker image → Dokploy Compose |

### Kiến trúc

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

## Công nghệ

| Hạng mục | Công nghệ |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1, Spring Cloud Gateway (WebFlux), Spring Cloud 2025.1 |
| Data | Redis (rate limiter) |
| Resilience | Resilience4j circuit breaker |

## Bắt đầu

**Yêu cầu:** JDK 21, Eureka (`hs-discovery-server`), Redis và Keycloak (`hs-infra`) đang chạy.

**Chạy local**

```bash
cp .env.example .env
./mvnw spring-boot:run
```

**Kiểm thử và build**

```bash
./mvnw test
```

## Cấu hình

Chỉ dùng biến môi trường (xem `.env.example`): `EUREKA_CLIENT_SERVICE_URL`, `JWT_JWK_SET_URI`, `JWT_ISSUER_URI`, `CORS_ALLOWED_ORIGINS`, `REDIS_*`, `GATEWAY_RATE_LIMITER_*`, `GATEWAY_INTERNAL_SECRET`. Secret nội bộ phải giống nhau ở gateway, core, AI và notification, tối thiểu 32 ký tự ngẫu nhiên.

## Cấu trúc thư mục

| Đường dẫn | Mô tả |
|---|---|
| `src/main/java` | Bảo mật, filter, cấu hình route |
| `src/main/resources` | `application.properties` |
| `deploy/` | Hướng dẫn triển khai Dokploy |
| `compose.production.yml` | Compose production |

## Tài liệu

- [Triển khai Dokploy](deploy/dokploy.md)
- [Luồng request và cấu hình AI local](docs/DEV_NOTES.md)

## Repo liên quan

[`hs-discovery-server`](https://github.com/homespace-platform/hs-discovery-server) · [`hs-core-api`](https://github.com/homespace-platform/hs-core-api) · [`hs-infra`](https://github.com/homespace-platform/hs-infra) · [`hs-web-app`](https://github.com/homespace-platform/hs-web-app)

---

<div align="center">

Thuộc **[Nền tảng HomeSpace](https://github.com/homespace-platform)**

</div>
