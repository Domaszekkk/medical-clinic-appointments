package com.domaszekkk.medicalclinicappointments.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppointmentsException.class)
    public ResponseEntity<ErrorMessage> handleAppointmentsException(AppointmentsException exception) {
        log.error("Request failed: {}", exception.getMessage());
        return ResponseEntity
                .status(exception.getStatus())
                .body(new ErrorMessage(exception.getMessage()));
    }
}