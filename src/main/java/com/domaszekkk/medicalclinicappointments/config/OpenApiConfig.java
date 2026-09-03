package com.domaszekkk.medicalclinicappointments.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI medicalClinicAppointmentsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Medical Clinic Appointments API")
                        .description("Appointments service for patients and doctors, consuming medical-clinic via Feign with fault tolerance")
                        .version("1.0"));
    }
}