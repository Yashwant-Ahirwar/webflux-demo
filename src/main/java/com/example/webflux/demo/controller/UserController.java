//package com.example.webflux.demo.controller;
//
//import com.example.webflux.demo.model.User;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
//@RestController
//public class UserController {
//    @GetMapping("/user/{id}")
//    public Mono<User> getUserById(@PathVariable String id) {
//        User user = new User(id, "user " + id);
//        return Mono.just(user);
//    }
//
//    @GetMapping("/users")
//    public Flux<User> getAllUsers() {
//        return Flux.just(
//          new User("1", "Alice"),
//          new User("2", "Bob"),
//          new User("3", "Charlie")
//        );
//    }
//}
