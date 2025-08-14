package com.example.webflux.demo.handler;

import com.example.webflux.demo.exception.Conflict;
import com.example.webflux.demo.exception.UserNotFoundException;
import com.example.webflux.demo.exception.UserValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@Order(-2)
public class GlobalErrorHandler implements WebExceptionHandler {

    private final ObjectMapper objectMapper;

    public GlobalErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        Map<String, Object> errorBody = new HashMap<>();

        if (ex instanceof UserNotFoundException) {
            status = HttpStatus.NOT_FOUND;
            errorBody.put("message", ex.getMessage());
        } else if (ex instanceof UserValidationException ve) {
            status = HttpStatus.BAD_REQUEST;
            errorBody.put("message", "Validation failed");
            // Safely collect field errors
            errorBody.put("fieldErrors", ve.getErrors().getFieldErrors().stream()
                    .map(fe -> {
                        Map<String, Object> m = new HashMap<>();
                        m.put("field", fe.getField());
                        m.put("rejectedValue", fe.getRejectedValue()); // can be null
                        m.put("message", fe.getDefaultMessage());
                        return m;
                    })
                    .toList());
        } else if (ex instanceof Conflict) {
            status = HttpStatus.CONFLICT;
            errorBody.put("message", ex.getMessage());
        } else {
            errorBody.put("message", ex.getMessage());
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        errorBody.put("timestamp", LocalDateTime.now());
        errorBody.put("status", status.value());
        errorBody.put("error", status.getReasonPhrase());
        errorBody.put("path", exchange.getRequest().getPath().value());

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorBody);
            return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
        } catch (Exception e) {
            log.error("Error writing response", e);
            return Mono.error(e);
        }
    }
}
