//package com.example.webflux.demo.router;
//
//import com.example.webflux.demo.handler.UserHandler;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.reactive.function.server.RouterFunction;
//import org.springframework.web.reactive.function.server.RouterFunctions;
//import org.springframework.web.reactive.function.server.ServerResponse;
//
//import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
//
//@Configuration
//public class UserRouter {
//
//    @Bean
//    public RouterFunction<ServerResponse> userRegistrationRoutes(UserHandler userHandler) {
//        return RouterFunctions
//                .route(POST("/auth/register"), userHandler::registerUser);
//    }
//}
