package com.example.webflux.demo.handler;

import com.example.webflux.demo.model.User;
import com.example.webflux.demo.service.UserNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class NotificationHandler {

    @Autowired
    private UserNotificationService notificationService;

    public Mono<ServerResponse> streamNotifications(ServerRequest request) {
        Flux<User> eventStream = notificationService.getNotifications();
        return ServerResponse.ok()
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(eventStream, String.class);
    }
}
