package com.hs.gateway.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hs.gateway.dto.GatewayErrorResponseWriter;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.WebFilterChainProxy;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

class GuestSecurityTest {
    @Test void notificationHandshakeDoesNotExposeTheRestFeed() {
        try(var context=new AnnotationConfigApplicationContext(TestConfiguration.class)) {
            var client=WebTestClient.bindToWebHandler(exchange->exchange.getResponse().setComplete())
                    .webFilter(context.getBean(WebFilterChainProxy.class)).build();
            client.get().uri("/api/v1/notifications/socket.io/?EIO=4&transport=websocket").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/notifications/socket.io/").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/notifications/feed").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/admin/operational-incidents").exchange().expectStatus().isUnauthorized();
        }
    }
    @Configuration
    @EnableWebFluxSecurity
    @Import(SecurityConfig.class)
    static class TestConfiguration {
        @Bean
        ReactiveJwtDecoder jwtDecoder() {
            return token -> Mono.error(new JwtException("No test JWT accepted"));
        }

        @Bean
        GatewayErrorResponseWriter errors() {
            return new GatewayErrorResponseWriter(new ObjectMapper());
        }
    }

    @Test
    void coreHealthProbesAreAnonymousOnlyForExactGetPaths() {
        try (var context = new AnnotationConfigApplicationContext(TestConfiguration.class)) {
            var client = WebTestClient.bindToWebHandler(exchange -> exchange.getResponse().setComplete())
                    .webFilter(context.getBean(WebFilterChainProxy.class)).build();
            for (String path : new String[]{"/api/v1/actuator/health",
                    "/api/v1/actuator/health/readiness", "/api/v1/actuator/health/liveness"}) {
                client.get().uri(path).exchange().expectStatus().isOk();
                client.post().uri(path).exchange().expectStatus().isUnauthorized();
                client.delete().uri(path).exchange().expectStatus().isUnauthorized();
            }
            for (String path : new String[]{"/api/v1/actuator/info", "/api/v1/actuator/env",
                    "/api/v1/actuator/metrics", "/api/v1/actuator/health/db",
                    "/api/v1/actuator/health/readiness/details", "/api/v1/users/me"}) {
                client.get().uri(path).exchange().expectStatus().isUnauthorized();
            }
        }
    }

    @Test
    void onlyGuestAiAndPublicListingsAreAnonymousNotAccountHistoryOrAdmin() {
        try (var context = new AnnotationConfigApplicationContext(TestConfiguration.class)) {
            var client = WebTestClient.bindToWebHandler(exchange -> exchange.getResponse().setComplete())
                    .webFilter(context.getBean(WebFilterChainProxy.class)).build();
            client.get().uri("/api/v1/ai/guest/agent/conversations").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/membership/sepay/ipn").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/webhooks/didit").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/membership/sepay/ipn").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/membership/vnpay/ipn").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/membership/me").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/internal/notification-recipients").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/internal/notification-recipients").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/internal/users/example/permissions").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/users/me/kyc/vnpt/session").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/users/me/kyc/vnpt/sessions/attempt/sdk/upload").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/users/me/kyc/vnpt/sessions/attempt/sdk/face").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/users/me/kyc/vnpt/sessions/attempt/finalize").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/notifications/admin/broadcast").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/membership/checkout").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/ai/guest/agent/ask").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/public/listings/ai/search").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/public/listings/ai/nearby-summary").exchange().expectStatus().isOk();
            client.get().uri("/api/v1/public/listings/room/nearby-places").exchange().expectStatus().isOk();
            client.get().uri("/api/v1/public/listings/ai/nearby-places/search?keyword=school").exchange().expectStatus().isOk();
            client.get().uri("/api/v1/admin/nearby-scans").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/admin/listings/room/nearby-scans").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/ai/price/area/defaults?wardId=1&category=ROOM").exchange().expectStatus().isOk();
            client.get().uri("/api/v1/ai/price/area/estimate?wardId=1&category=ROOM&areaM2=25").exchange().expectStatus().isOk();
            client.post().uri("/api/v1/ai/price/area/defaults").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/ai/price/area/estimate").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/ai/price/area").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/ai/price/area/other").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/ai/price/estimate").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/ai/price/model-info").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/ai/agent/conversations").exchange().expectStatus().isUnauthorized();
            client.post().uri("/api/v1/ai/agent/ask").exchange().expectStatus().isUnauthorized();
            client.get().uri("/api/v1/admin/ai/knowledge/documents").exchange().expectStatus().isUnauthorized();
        }
    }
}
