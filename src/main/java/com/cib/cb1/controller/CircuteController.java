package com.cib.cb1.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;


@RestController
public class CircuteController {

    private static final String BASE_URL = "http://localhost:8014";

    @Autowired
    private RestTemplate restTemplate;

    int count=0;

    @GetMapping("/cbTest")
    @CircuitBreaker(name = "myCircuitBreakerServiceA",  fallbackMethod = "serviceFallback")
    public String cbTest() {
        System.out.println("service one.........."+count++);
        return restTemplate.getForObject(
                BASE_URL + "/two",
                String.class
        );
    }

    @GetMapping("/retryTest")
    @Retry(name = "myCircuitBreakerServiceA",  fallbackMethod = "serviceFallback")
    public String retryTest() {
        System.out.println("service one.........."+count++);
        return restTemplate.getForObject(
                BASE_URL + "/two",
                String.class
        );
    }


    @GetMapping("/rateLimitTest")
    @RateLimiter(name = "myCircuitBreakerServiceA", fallbackMethod = "timeoutFallback")
    public String rateLimit() {
        System.out.println("service one.........."+count++);
        return restTemplate.getForObject(
                BASE_URL + "/two",
                String.class
        );
    }

    public String serviceFallback(Exception ex) {
        System.out.println("fallback called..........");
        return "this is fallback method for service A";
    }

        @TimeLimiter(name = "myTimeLimiter", fallbackMethod = "timeoutFallback")
        public CompletableFuture<String> getData() {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                } catch (Exception e) {
                }
                return restTemplate.getForObject(
                        "http://localhost:8014/two",
                        String.class
                );
            });
        }

    public CompletableFuture<String> timeoutFallback(Throwable t) {

        return CompletableFuture.completedFuture(
                "Request timed out"
        );
    }

}