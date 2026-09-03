package com.domaszekkk.medicalclinicappointments.exception;

import org.springframework.http.HttpStatus;

public class PatientNotFoundException extends AppointmentsException {
    public PatientNotFoundException(Long patientId) {
        super("Patient with id " + patientId + " not found", HttpStatus.NOT_FOUND);
    }
}