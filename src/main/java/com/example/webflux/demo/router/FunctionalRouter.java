package com.example.webflux.demo.router;

import com.example.webflux.demo.filter.RouteLoggingFilter;
import com.example.webflux.demo.handler.UserHandler;
import com.example.webflux.demo.handler.PostHandler;
import com.example.webflux.demo.handler.NotificationHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
@RequiredArgsConstructor
public class FunctionalRouter {

    private final UserHandler userHandler;
    private final PostHandler postHandler;
    private final NotificationHandler notificationHandler;
    private final RouteLoggingFilter routeLoggingFilter;

    @Bean
    public RouterFunction<ServerResponse> routes() {

        return route(POST("/auth/register"), userHandler::registerUser) // public registration
                .andRoute(POST("/func/user"), userHandler::createUser) // optional admin creation
                .andRoute(GET("/func/user/{id}"), userHandler::getUserById) // authenticated
                .andRoute(PUT("/func/user/{id}"), userHandler::updateUser) // authenticated
                .andRoute(DELETE("/func/user/{id}"), userHandler::deleteUser) // authenticated
                .andRoute(GET("/func/users"), userHandler::getAllUsers) // authenticated
                .andRoute(GET("/func/posts"), postHandler::getAllPosts) // authenticated
                .andRoute(GET("/func/posts/{id}"), postHandler::getPostById) // authenticated
                .andRoute(GET("/func/notifications"), notificationHandler::streamNotifications) // ROLE_USER required
                .filter(routeLoggingFilter); // route-level logging
    }
}
