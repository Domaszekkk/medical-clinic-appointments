package com.domaszekkk.medicalclinicappointments.controller;

import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Doctor Appointments", description = "Endpoints for doctors managing their own visits")
public class DoctorController {
    private final VisitService visitService;

    @Operation(summary = "Get doctor visits",
            description = "Returns a paginated list of visits for the logged-in doctor, filtered by scope: PAST, UPCOMING or ALL")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    @GetMapping("/doctors/{doctorId}/visits")
    public PagedResult<VisitInfo> getDoctorVisits(
            @Parameter(description = "Id of the doctor") @PathVariable Long doctorId,
            @Parameter(description = "Scope of visits to return") @RequestParam(defaultValue = "ALL") VisitScope scope,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return visitService.getVisits(null, doctorId, null, null, null, null, scope, page, size);
    }

    @Operation(summary = "Cancel a visit",
            description = "Cancels (deletes) a visit slot belonging to the doctor, regardless of whether a patient was assigned")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Visit cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Visit not found for this doctor"),
            @ApiResponse(responseCode = "503", description = "medical-clinic is currently unavailable")
    })
    @DeleteMapping("/doctors/{doctorId}/visits/{visitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelVisit(
            @Parameter(description = "Id of the doctor") @PathVariable Long doctorId,
            @Parameter(description = "Id of the visit to cancel") @PathVariable Long visitId) {
        visitService.cancelVisit(visitId, doctorId);
    }
}