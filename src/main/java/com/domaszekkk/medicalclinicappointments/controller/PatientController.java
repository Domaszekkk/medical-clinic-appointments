package com.domaszekkk.medicalclinicappointments.controller;

import com.domaszekkk.medicalclinicappointments.dto.internal.DoctorInfo;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.service.DoctorService;
import com.domaszekkk.medicalclinicappointments.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@Tag(name = "Patient Appointments", description = "Endpoints for patients browsing doctors and managing their own visits")
public class PatientController {
    private final VisitService visitService;
    private final DoctorService doctorService;

    @Operation(summary = "Get patient visits", description = "Returns a paginated list of visits for a given patient")
    @GetMapping("/patients/{patientId}/visits")
    public PagedResult<VisitInfo> getPatientVisits(
            @Parameter(description = "Id of the patient") @PathVariable Long patientId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getPatientVisits(patientId, page, size);
    }

    @Operation(summary = "Register patient for visit", description = "Assigns the patient to an existing available visit slot")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Patient registered for visit successfully"),
            @ApiResponse(responseCode = "404", description = "Visit not found"),
            @ApiResponse(responseCode = "409", description = "Visit is already taken"),
            @ApiResponse(responseCode = "503", description = "medical-clinic is currently unavailable")
    })
    @PatchMapping("/patients/{patientId}/visits/{visitId}")
    public VisitInfo registerPatientForVisit(
            @Parameter(description = "Id of the patient") @PathVariable Long patientId,
            @Parameter(description = "Id of the visit") @PathVariable Long visitId) {
        return visitService.registerPatientForVisit(visitId, patientId);
    }

    @Operation(summary = "Get available visits for a doctor",
            description = "Returns a paginated list of visit slots for a given doctor that do not have a patient assigned yet")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    @GetMapping("/patients/doctors/{doctorId}/visits/available")
    public PagedResult<VisitInfo> getDoctorAvailableVisits(
            @Parameter(description = "Id of the doctor") @PathVariable Long doctorId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getDoctorAvailableVisits(doctorId, page, size);
    }

    @Operation(summary = "Get available visits in a time range",
            description = "Returns a paginated list of available visit slots within a given time range, optionally filtered by doctor specialization")
    @GetMapping("/patients/visits/available")
    public PagedResult<VisitInfo> getAvailableVisitsInRange(
            @Parameter(description = "Start of the time range (inclusive)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "End of the time range (exclusive)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @Parameter(description = "Doctor specialization to filter by")
            @RequestParam(required = false) String specialization,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getAvailableVisitsInRange(from, to, specialization, page, size);
    }

    @Operation(summary = "Get doctors", description = "Returns a paginated list of doctors, optionally filtered by specialization")
    @GetMapping("/patients/doctors")
    public PagedResult<DoctorInfo> getDoctors(
            @Parameter(description = "Doctor specialization to filter by") @RequestParam(required = false) String specialization,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return doctorService.getDoctors(specialization, page, size);
    }

    @Operation(summary = "Get visits in a time range",
            description = "Returns all visits (taken and available) within a given time range for a given doctor specialization")
    @GetMapping("/patients/visits")
    public PagedResult<VisitInfo> getVisitsInRange(
            @Parameter(description = "Start of the time range (inclusive)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "End of the time range (exclusive)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @Parameter(description = "Doctor specialization to filter by")
            @RequestParam String specialization,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getVisitsInRange(from, to, specialization, page, size);
    }
}