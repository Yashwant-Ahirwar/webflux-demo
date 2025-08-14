package com.example.webflux.demo.graphql;

import com.example.webflux.demo.model.User;
import com.example.webflux.demo.repository.UserRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
public class UserQueryResolver {
    private final UserRepository userRepository;

    public UserQueryResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @QueryMapping
    public Mono<User> userById(@Argument  String id) {
        return userRepository.findById(id);
    }

    @QueryMapping
    public Flux<User> allUsers() {
        return userRepository.findAll();
    }
}
