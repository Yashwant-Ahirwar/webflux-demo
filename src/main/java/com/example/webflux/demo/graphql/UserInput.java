package com.example.webflux.demo.graphql;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UserInput {
    private String username;
    private String password;
    private String name;
    private String email;
    private String dob;
    private Set<String> roles;

}
