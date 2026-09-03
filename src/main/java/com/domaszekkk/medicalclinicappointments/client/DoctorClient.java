package com.domaszekkk.medicalclinicappointments.client;

import com.domaszekkk.medicalclinicappointments.config.DoctorClientFallbackFactory;
import com.domaszekkk.medicalclinicappointments.config.FeignConfig;
import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "doctor-client", configuration = FeignConfig.class, fallbackFactory = DoctorClientFallbackFactory.class)
public interface DoctorClient {

    @GetMapping("/doctors")
    PageResponse<DoctorDto> getDoctors(@RequestParam(required = false) String specialization, @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size);
}