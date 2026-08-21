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

    @GetMapping("/patients/{patientId}/visits")
    PageResponse<VisitDto> getPatientVisits(@PathVariable Long patientId, @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size);

    @PutMapping("/visits/{visitId}")
    VisitDto registerPatientForVisit(@PathVariable Long visitId, @RequestParam Long patientId);

    @GetMapping("/doctors/{doctorId}/visits/available")
    PageResponse<VisitDto> getDoctorAvailableVisits(@PathVariable Long doctorId, @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size);

    @GetMapping("/visits/available")
    PageResponse<VisitDto> getAvailableVisits(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size);

    @GetMapping("/visits/available/search")
    PageResponse<VisitDto> getAvailableVisitsInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) String specialization,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size);

    @GetMapping("/doctors/{doctorId}/visits")
    PageResponse<VisitDto> getDoctorVisits(@PathVariable Long doctorId, @RequestParam(defaultValue = "ALL") VisitScope scope,
                                           @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size);

    @DeleteMapping("/doctors/{doctorId}/visits/{visitId}")
    void cancelVisit(@PathVariable Long doctorId, @PathVariable Long visitId);

    @GetMapping("/visits")
    PageResponse<VisitDto> getVisitsInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam String specialization,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size);
}