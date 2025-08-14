package com.example.webflux.demo.handler;

import com.example.webflux.demo.model.User;
import com.example.webflux.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class UserStreamHandler {

    private final UserRepository userRepository;

    public Flux<User> streamAllUsers() {
        return userRepository.findAll()
                .repeat() // keep emitting
                .delayElements(Duration.ofSeconds(2));
    }
}
