package com.domaszekkk.medicalclinicappointments.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class AppointmentsException extends RuntimeException {
    private final HttpStatus status;

    protected AppointmentsException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}