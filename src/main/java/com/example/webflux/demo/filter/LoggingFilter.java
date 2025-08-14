package com.example.webflux.demo.filter;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long start = System.currentTimeMillis();
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getPath().toString();

        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    HttpStatus status = exchange.getResponse().getStatusCode() instanceof HttpStatus hs
                            ? hs
                            : HttpStatus.resolve(exchange.getResponse().getStatusCode().value());
                    long duration = System.currentTimeMillis() - start;
                    System.out.printf("%s %s => %s processed in %d ms%n",
                            method, path, status != null ? status.value() : "UNKNOWN", duration);
                })
                .doOnError(err -> {
                    long duration = System.currentTimeMillis() - start;
                    System.err.printf("%s %s => ERROR: %s in %d ms%n", method, path, err.getMessage(), duration);
                });
    }
}
