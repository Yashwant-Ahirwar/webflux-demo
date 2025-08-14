package com.example.webflux.demo.handler;

import com.example.webflux.demo.exception.Conflict;
import com.example.webflux.demo.exception.UserNotFoundException;
import com.example.webflux.demo.exception.UserValidationException;
import com.example.webflux.demo.model.User;
import com.example.webflux.demo.repository.UserRepository;
import com.example.webflux.demo.service.UserNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import org.springframework.validation.Validator;


import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserHandler {

    private final UserRepository userRepository;
    private final UserNotificationService notificationService;
    private final Validator validator;
    private final PasswordEncoder passwordEncoder;

    /** Centralized user creation logic */
    private Mono<User> prepareAndSaveUser(User user) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(user, User.class.getName());
        validator.validate(user, errors);

        if (errors.hasErrors()) {
            return Mono.error(new UserValidationException(errors)); // Pass the full BindingResult
        }

        return userRepository.existsByUsername(user.getUsername())
                .flatMap(exists -> {
                    if (exists) return Mono.error(new Conflict("Username already in use"));

                    user.setId(UUID.randomUUID().toString());
                    user.setPassword(passwordEncoder.encode(user.getPassword()));

                    if (user.getRoles() == null || user.getRoles().isEmpty()) {
                        user.setRoles(Set.of("ROLE_USER"));
                    }

                    return userRepository.save(user)
                            .doOnNext(notificationService::notifyNewUser);
                });
    }

    /** Registration endpoint */
    public Mono<ServerResponse> registerUser(ServerRequest request) {
        return request.bodyToMono(User.class)
                .flatMap(this::prepareAndSaveUser)
                .flatMap(savedUser -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(savedUser));
    }

    /** optional admin creation */
    public Mono<ServerResponse> createUser(ServerRequest request) {
        return request.bodyToMono(User.class)
                .flatMap(this::prepareAndSaveUser)
                .flatMap(savedUser -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(savedUser));
    }

    /** Read user by ID */
    public Mono<ServerResponse> getUserById(ServerRequest request) {
        String id = request.pathVariable("id");
        return userRepository.findById(id)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user))
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)));
    }

    /** Update user */
    public Mono<ServerResponse> updateUser(ServerRequest request) {
        String id = request.pathVariable("id");
        return userRepository.findById(id)
                .zipWith(request.bodyToMono(User.class), (existingUser, newUser) -> {
                    existingUser.setName(newUser.getName());
                    existingUser.setEmail(newUser.getEmail());
                    existingUser.setDob(newUser.getDob());
                    existingUser.setRoles(newUser.getRoles()); // allow role updates
                    return existingUser;
                })
                .flatMap(userRepository::save)
                .flatMap(updatedUser -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(updatedUser))
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)));
    }

    /** Delete user */
    public Mono<ServerResponse> deleteUser(ServerRequest request) {
        String id = request.pathVariable("id");
        return userRepository.findById(id)
                .flatMap(existingUser -> userRepository.delete(existingUser)
                        .then(ServerResponse.noContent().build()))
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id: " + id)));
    }

    /** List all users */
    public Mono<ServerResponse> getAllUsers(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(userRepository.findAll(), User.class);
    }

//    @Bean
//    public Validator validator() {
//        return new LocalValidatorFactoryBean(); // Spring adapter for JSR-380
//    }
}
