package com.domaszekkk.medicalclinicappointments.exception;

import org.springframework.http.HttpStatus;

public class VisitConflictException extends AppointmentsException {
    public VisitConflictException(Long visitId) {
        super("Visit with id " + visitId + " is no longer available", HttpStatus.CONFLICT);
    }
}