package com.domaszekkk.medicalclinicappointments.exception;

import org.springframework.http.HttpStatus;

public class VisitNotFoundException extends AppointmentsException {
    public VisitNotFoundException(Long visitId) {
        super("Visit with id " + visitId + " not found", HttpStatus.NOT_FOUND);
    }
}