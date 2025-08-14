package com.example.webflux.demo.filter;

import com.example.webflux.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FilterTests {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testUnauthorizedAccess() {
        webTestClient.get().uri("/func/users")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testAuthorizedAccess() {
        webTestClient.get().uri("/func/users")
                .header("Authorization", "Bearer my-secret-token")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(User.class)
                .hasSize(4);
    }

    @Test
    void testSecuredNotifications() {
        webTestClient.get().uri("/func/notifications")
                .exchange()
                .expectStatus().isUnauthorized();

        // Get JWT
        String token = webTestClient.post().uri("/auth/login")
                .bodyValue(Map.of("username", "admin", "password", "password"))
                .exchange()
                .expectStatus().isOk()
                .returnResult(Map.class)
                .getResponseBody()
                .blockFirst()
                .get("token").toString();

        // Access secured SSE
        webTestClient.get().uri("/func/notifications")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk();
    }
}
