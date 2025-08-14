package com.example.webflux.demo.service;

import com.example.webflux.demo.model.User;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class UserNotificationService {
    private final Sinks.Many<User> sink;

    public UserNotificationService() {
        this.sink = Sinks.many().multicast().onBackpressureBuffer();
    }

    // Emit a new user notification
    public void notifyNewUser(User user) {
        sink.tryEmitNext(user);
    }

    // Subscribe to notifications
    public Flux<User> getNotifications() {
        return sink.asFlux();
    }
}
