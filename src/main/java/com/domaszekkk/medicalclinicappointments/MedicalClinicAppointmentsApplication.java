package com.domaszekkk.medicalclinicappointments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class MedicalClinicAppointmentsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalClinicAppointmentsApplication.class, args);
    }

}
