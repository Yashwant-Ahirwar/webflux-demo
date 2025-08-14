package com.example.webflux.demo.service;

import com.example.webflux.demo.dto.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PostService {

    private final WebClient jsonPlaceholderWebClient;

    public Flux<Post> getAllPosts() {
        return jsonPlaceholderWebClient.get()
                .uri("/posts")
                .retrieve()
                .bodyToFlux(Post.class)
                .onErrorResume(e -> Flux.empty()); // fallback if API fails
    }

    public Mono<Post> getPostById(Long id) {
        return jsonPlaceholderWebClient.get()
                .uri("/posts/{id}", id)
                .retrieve()
                .bodyToMono(Post.class)
                .onErrorResume(e -> Mono.empty());
    }
}
