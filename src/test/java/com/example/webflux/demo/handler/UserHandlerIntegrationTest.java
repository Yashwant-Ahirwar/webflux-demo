package com.example.webflux.demo.handler;

import com.example.webflux.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserHandlerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private static final String AUTH_TOKEN = "Bearer my-secret-token";

    @Test
    void testCreateUser() {
        User newUser = new User();
        newUser.setId("u10");
        newUser.setName("Alice Smith");
        newUser.setEmail("alice@example.com");
        newUser.setDob(LocalDate.of(1995, 3, 10));

        webTestClient.post().uri("/func/user")
                .header("Authorization", AUTH_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(newUser)
                .exchange()
                .expectStatus().isCreated() // <--- 201
                .expectBody()
                .jsonPath("$.id").isEqualTo("u10")
                .jsonPath("$.name").isEqualTo("Alice Smith");
    }

    @Test
    void testGetAllUsers() {
        webTestClient.get().uri("/func/users")
                .header("Authorization", AUTH_TOKEN)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(User.class)
                .hasSize(4);
    }

    @Test
    void testGetUserById() {
        webTestClient.get().uri("/func/user/u10")
                .header("Authorization", AUTH_TOKEN)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("u10")
                .jsonPath("$.name").isEqualTo("Alice Smith");
    }

    @Test
    void testUpdateUser() {
        User updateUser = new User();
        updateUser.setName("Alice Updated");
        updateUser.setEmail("alice.updated@example.com");
        updateUser.setDob(LocalDate.of(1995, 3, 10));

        webTestClient.put().uri("/func/user/u10")
                .header("Authorization", AUTH_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateUser)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Alice Updated");
    }

    @Test
    void testDeleteUser() {
        webTestClient.delete().uri("/func/user/u10")
                .header("Authorization", AUTH_TOKEN)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void testCreateUserValidationFail() {
        User invalidUser = new User();
        invalidUser.setId("u11");
        invalidUser.setName(""); // invalid
        invalidUser.setEmail("not-an-email"); // invalid

        webTestClient.post().uri("/func/user")
                .header("Authorization", AUTH_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidUser)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("Validation failed")
                .jsonPath("$.fields.name").exists()
                .jsonPath("$.fields.email").exists();
    }

    @Test
    void testNewUserSseStream() {
        webTestClient.get().uri("/func/notifications")
                .header("Authorization", AUTH_TOKEN)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseBody()
                .take(1) // take first event
                .subscribe(System.out::println);
    }

    @Test
    void testSseRequiresAuth() {
        webTestClient.get().uri("/func/notifications")
                .exchange()
                .expectStatus().isUnauthorized(); // No credentials, 401

        webTestClient.get().uri("/func/notifications")
                .headers(headers -> headers.setBasicAuth("admin", "password"))
                .exchange()
                .expectStatus().isOk(); // Authenticated
    }

}

