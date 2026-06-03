package com.cib.cb1.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.concurrent.TimeoutException;

@ControllerAdvice
public class GlobalException {

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<String> handleJavaTimeout(
            TimeoutException ex) {

        return ResponseEntity
                .status(HttpStatus.REQUEST_TIMEOUT)
                .body("Operation timeout occurred");
    }
}
