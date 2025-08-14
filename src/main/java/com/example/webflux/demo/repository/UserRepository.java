package com.example.webflux.demo.repository;

import com.example.webflux.demo.model.User;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCassandraRepository<User, String> {
    // Using ALLOW FILTERING is optional if index exists
    @Query("SELECT * FROM users WHERE username=?0 LIMIT 1")
    Mono<User> findByUsername(String username);

    default Mono<Boolean> existsByUsername(String username) {
        return findByUsername(username)
                .hasElement(); // returns true if a user exists
    }
}

