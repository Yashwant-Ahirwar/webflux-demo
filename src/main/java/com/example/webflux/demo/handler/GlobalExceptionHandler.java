//package com.example.webflux.demo.handler;
//
//import com.example.webflux.demo.exception.UserNotFoundException;
//
//import com.example.webflux.demo.exception.ValidationException;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
//import org.springframework.core.io.buffer.DataBuffer;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.validation.FieldError;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.ResponseStatus;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//import org.springframework.web.bind.support.WebExchangeBindException;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import java.time.Instant;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler implements ErrorWebExceptionHandler {
//
//    @ExceptionHandler(UserNotFoundException.class)
//    @ResponseStatus(HttpStatus.NOT_FOUND)
//    public Mono<Map<String, String>> handleUserNotFound(UserNotFoundException ex) {
//        return Mono.just(Map.of(
//                "error", "User Not Found",
//                "message", ex.getMessage(),
//                "timestamp", Instant.now().toString()
//        ));
//    }
//
//    @ExceptionHandler(Exception.class)
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    public Mono<Map<String, String>> handleGeneralError(Exception ex) {
//        return Mono.just(Map.of(
//                "error", "Internal Server Error",
//                "message", ex.getMessage()
//        ));
//    }
//
//    @ExceptionHandler(ValidationException.class)
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    public Mono<Map<String, Object>> handleValidation(ValidationException ex) {
//        // Map each field to its error message
//        Map<String, String> fieldErrors = ex.getErrors()
//                .getFieldErrors()
//                .stream()
//                .collect(Collectors.toMap(
//                        FieldError::getField,
//                        FieldError::getDefaultMessage
//                ));
//
//        return Mono.just(Map.of(
//                "error", "Validation failed",
//                "fields", fieldErrors
//        ));
//    }
//
//    @Override
//    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
//        if (ex instanceof WebExchangeBindException) {
//            WebExchangeBindException validationEx = (WebExchangeBindException) ex;
//
//            Map<String, String> errors = validationEx.getFieldErrors().stream()
//                    .collect(Collectors.toMap(
//                            FieldError::getField,
//                            FieldError::getDefaultMessage
//                    ));
//
//            Map<String, Object> body = Map.of(
//                    "error", "Validation failed",
//                    "fields", errors
//            );
//
//            exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
//            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
//
//            DataBuffer buffer = null;
//            try {
//                buffer = exchange.getResponse().bufferFactory()
//                        .wrap(new ObjectMapper().writeValueAsBytes(body));
//            } catch (JsonProcessingException e) {
//                throw new RuntimeException(e);
//            }
//
//            return exchange.getResponse().writeWith(Mono.just(buffer));
//        }
//
//        // fallback for other errors
//        exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
//        return exchange.getResponse().setComplete();
//    }
//}
