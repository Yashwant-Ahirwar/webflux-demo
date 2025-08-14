package com.example.webflux.demo.router;

import com.example.webflux.demo.handler.UserStreamHandler;
import com.example.webflux.demo.model.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class UserStreamRouter {

    @Bean
    public RouterFunction<?> streamRoutes(UserStreamHandler handler) {
        return route(GET("/func/stream/users"),
                req -> ServerResponse
                        .ok()
                        .contentType(MediaType.TEXT_EVENT_STREAM)
                        .body(handler.streamAllUsers(), User.class));
    }
}
