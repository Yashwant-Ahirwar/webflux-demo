package com.example.webflux.demo.graphql;

import com.example.webflux.demo.model.User;
import com.example.webflux.demo.repository.UserRepository;
import com.example.webflux.demo.service.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class UserMutationResolver {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @MutationMapping
    public Mono<User> createUser(@Argument UserInput input) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(input.getUsername());
        user.setPassword(input.getPassword());
        user.setName(input.getName());
        user.setEmail(input.getEmail());
        user.setDob(LocalDate.parse(input.getDob()));
        user.setRoles(input.getRoles());

        return userRepository.save(user);
    }

    @MutationMapping
    public Mono<User> updateUser(@Argument String id, @Argument UserInput input) {
        return userRepository.findById(id)
                .flatMap(user -> {
                    user.setName(input.getName());
                    user.setEmail(input.getEmail());
                    user.setDob(LocalDate.parse(input.getDob()));
                    return userRepository.save(user);
                });
    }

    @MutationMapping
    public Mono<Boolean> deleteUser(@Argument String id) {
        return userRepository.findById(id)
                .flatMap(user -> userRepository.delete(user).then(Mono.just(true)))
                .defaultIfEmpty(false);
    }

}
