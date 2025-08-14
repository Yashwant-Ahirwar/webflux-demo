package com.example.webflux.demo.handler;

import com.example.webflux.demo.dto.Post;
import com.example.webflux.demo.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PostHandler {
    private final PostService postService;

    public Mono<ServerResponse> getAllPosts(ServerRequest request) {
        Flux<Post> posts = postService.getAllPosts();
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(posts, Post.class);
    }

    public Mono<ServerResponse> getPostById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        Mono<Post> post = postService.getPostById(id);
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(post, Post.class);
    }
}
