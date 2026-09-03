package com.domaszekkk.medicalclinicappointments.client;

import com.domaszekkk.medicalclinicappointments.config.FeignConfig;
import com.domaszekkk.medicalclinicappointments.config.VisitClientFallbackFactory;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@FeignClient(name = "visit-client", configuration = FeignConfig.class, fallbackFactory = VisitClientFallbackFactory.class)
public interface VisitClient {

    @GetMapping("/visits")
    PageResponse<VisitDto> getVisits(@RequestParam(required = false) Long patientId,
                                     @RequestParam(required = false) Long doctorId,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                     @RequestParam(required = false) String specialization,
                                     @RequestParam(required = false) Boolean available,
                                     @RequestParam(required = false) VisitScope scope,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size);

    @PutMapping("/visits/{visitId}")
    VisitDto registerPatientForVisit(@PathVariable Long visitId, @RequestParam Long patientId);

    @DeleteMapping("/visits/{visitId}")
    void cancelVisit(@PathVariable Long visitId, @RequestParam(required = false) Long doctorId);
}