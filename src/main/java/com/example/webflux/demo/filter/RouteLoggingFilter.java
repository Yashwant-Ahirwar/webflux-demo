package com.example.webflux.demo.filter;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFilterFunction;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class RouteLoggingFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

    @Override
    public Mono<ServerResponse> filter(ServerRequest request, HandlerFunction<ServerResponse> next) {
        long start = System.currentTimeMillis();
        String method = request.methodName();
        String path = request.path();

        System.out.printf("Incoming request: %s %s%n", method, path);

        return next.handle(request)
                .doOnSuccess(resp -> {
                    long duration = System.currentTimeMillis() - start;
                    System.out.printf("Processed request: %s %s in %d ms%n", method, path, duration);
                })
                .doOnError(err -> {
                    long duration = System.currentTimeMillis() - start;
                    System.err.printf("Error processing request: %s %s => %s in %d ms%n",
                            method, path, err.getMessage(), duration);
                });
    }
}
