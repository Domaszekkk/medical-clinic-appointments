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
        return visitService.getVisits(patientId, null, null, null, null, null, null, page, size);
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
        return visitService.getVisits(null, doctorId, null, null, null, true, null, page, size);
    }

    @Operation(summary = "Get visits",
            description = "Returns a paginated, filterable list of visits. All filters are optional: " +
                    "a time range, doctor specialization, and availability (only visits without a patient assigned).")
    @GetMapping("/patients/visits")
    public PagedResult<VisitInfo> getVisits(
            @Parameter(description = "Start of the time range (inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "End of the time range (exclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @Parameter(description = "Doctor specialization to filter by") @RequestParam(required = false) String specialization,
            @Parameter(description = "If true, return only visits without a patient assigned") @RequestParam(required = false) Boolean available,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getVisits(null, null, from, to, specialization, available, null, page, size);
    }

    @Operation(summary = "Get doctors", description = "Returns a paginated list of doctors, optionally filtered by specialization")
    @GetMapping("/patients/doctors")
    public PagedResult<DoctorInfo> getDoctors(
            @Parameter(description = "Doctor specialization to filter by") @RequestParam(required = false) String specialization,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return doctorService.getDoctors(specialization, page, size);
    }
}