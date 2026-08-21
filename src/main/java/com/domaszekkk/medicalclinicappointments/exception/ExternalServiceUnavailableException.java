package com.domaszekkk.medicalclinicappointments.exception;

import org.springframework.http.HttpStatus;

public class ExternalServiceUnavailableException extends AppointmentsException {
    public ExternalServiceUnavailableException(String serviceName) {
        super(serviceName + " is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE);
    }
}