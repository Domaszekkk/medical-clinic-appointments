package com.domaszekkk.medicalclinicappointments.exception;

import org.springframework.http.HttpStatus;

public class DoctorNotFoundException extends AppointmentsException {
    public DoctorNotFoundException(Long doctorId) {
        super("Doctor with id " + doctorId + " not found", HttpStatus.NOT_FOUND);
    }
}