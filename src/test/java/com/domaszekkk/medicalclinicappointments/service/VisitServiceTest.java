package com.domaszekkk.medicalclinicappointments.service;

import com.domaszekkk.medicalclinicappointments.client.VisitClient;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.exception.DoctorNotFoundException;
import com.domaszekkk.medicalclinicappointments.exception.VisitConflictException;
import com.domaszekkk.medicalclinicappointments.exception.VisitNotFoundException;
import com.domaszekkk.medicalclinicappointments.mapper.VisitMapper;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VisitServiceTest {
    private VisitClient visitClient;
    private VisitMapper visitMapper;
    private VisitService visitService;

    @BeforeEach
    void setup() {
        this.visitClient = Mockito.mock(VisitClient.class);
        this.visitMapper = Mockito.mock(VisitMapper.class);
        this.visitService = new VisitService(visitClient, visitMapper);
    }

    private VisitDto buildVisitDto() {
        return new VisitDto(1L,
                LocalDateTime.of(2026, 9, 1, 10, 0),
                LocalDateTime.of(2026, 9, 1, 10, 30),
                10L, 20L, 30L);
    }

    private VisitInfo buildVisitInfo() {
        return VisitInfo.builder()
                .id(1L)
                .startDateTime(LocalDateTime.of(2026, 9, 1, 10, 0))
                .endDateTime(LocalDateTime.of(2026, 9, 1, 10, 30))
                .doctorId(10L)
                .patientId(20L)
                .facilityId(30L)
                .build();
    }

    private void assertVisitInfoFieldsMatch(VisitInfo result) {
        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals(LocalDateTime.of(2026, 9, 1, 10, 0), result.getStartDateTime()),
                () -> assertEquals(LocalDateTime.of(2026, 9, 1, 10, 30), result.getEndDateTime()),
                () -> assertEquals(10L, result.getDoctorId()),
                () -> assertEquals(20L, result.getPatientId()),
                () -> assertEquals(30L, result.getFacilityId())
        );
    }

    private FeignException.NotFound notFoundException() {
        return new FeignException.NotFound("not found", mock(Request.class), null, Map.of());
    }

    private FeignException.Conflict conflictException() {
        return new FeignException.Conflict("conflict", mock(Request.class), null, Map.of());
    }

    @Test
    void getPatientVisits_DataCorrect_ReturnsMappedPagedResult() {
        // given
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getPatientVisits(20L, 0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getPatientVisits(20L, 0, 20);

        // then
        assertAll(
                () -> assertSame(mappedResult, result),
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(0, result.getPageNumber()),
                () -> assertEquals(20, result.getPageSize()),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(1, result.getTotalPages())
        );
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getPatientVisits(20L, 0, 20);
    }

    @Test
    void registerPatientForVisit_DataCorrect_ReturnsMappedVisitInfo() {
        // given
        VisitDto visitDto = buildVisitDto();
        when(visitClient.registerPatientForVisit(1L, 20L)).thenReturn(visitDto);

        VisitInfo visitInfo = buildVisitInfo();
        when(visitMapper.toVisitInfo(visitDto)).thenReturn(visitInfo);

        // when
        VisitInfo result = visitService.registerPatientForVisit(1L, 20L);

        // then
        assertSame(visitInfo, result);
        assertVisitInfoFieldsMatch(result);
        verify(visitClient).registerPatientForVisit(1L, 20L);
    }

    @Test
    void registerPatientForVisit_FeignNotFound_ThrowsVisitNotFoundException() {
        // given
        when(visitClient.registerPatientForVisit(1L, 20L)).thenThrow(notFoundException());

        // when
        VisitNotFoundException exception = assertThrows(
                VisitNotFoundException.class, () -> visitService.registerPatientForVisit(1L, 20L));

        // then
        assertEquals("Visit with id 1 not found", exception.getMessage());
    }

    @Test
    void registerPatientForVisit_FeignConflict_ThrowsVisitConflictException() {
        // given
        when(visitClient.registerPatientForVisit(1L, 20L)).thenThrow(conflictException());

        // when
        VisitConflictException exception = assertThrows(
                VisitConflictException.class, () -> visitService.registerPatientForVisit(1L, 20L));

        // then
        assertEquals("Visit with id 1 is no longer available", exception.getMessage());
    }

    @Test
    void getDoctorAvailableVisits_DataCorrect_ReturnsMappedPagedResult() {
        // given
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getDoctorAvailableVisits(10L, 0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getDoctorAvailableVisits(10L, 0, 20);

        // then
        assertSame(mappedResult, result);
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getDoctorAvailableVisits(10L, 0, 20);
    }

    @Test
    void getDoctorAvailableVisits_FeignNotFound_ThrowsDoctorNotFoundException() {
        // given
        when(visitClient.getDoctorAvailableVisits(10L, 0, 20)).thenThrow(notFoundException());

        // when
        DoctorNotFoundException exception = assertThrows(
                DoctorNotFoundException.class, () -> visitService.getDoctorAvailableVisits(10L, 0, 20));

        // then
        assertEquals("Doctor with id 10 not found", exception.getMessage());
    }

    @Test
    void getAvailableVisits_DataCorrect_ReturnsMappedPagedResult() {
        // given
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getAvailableVisits(0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getAvailableVisits(0, 20);

        // then
        assertSame(mappedResult, result);
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getAvailableVisits(0, 20);
    }

    @Test
    void getAvailableVisitsInRange_DataCorrect_ReturnsMappedPagedResult() {
        // given
        LocalDateTime from = LocalDateTime.of(2026, 9, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 9, 2, 0, 0);
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getAvailableVisitsInRange(from, to, "cardiology", 0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getAvailableVisitsInRange(from, to, "cardiology", 0, 20);

        // then
        assertSame(mappedResult, result);
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getAvailableVisitsInRange(from, to, "cardiology", 0, 20);
    }

    @Test
    void getDoctorVisits_DataCorrect_ReturnsMappedPagedResult() {
        // given
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getDoctorVisits(10L, VisitScope.UPCOMING, 0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getDoctorVisits(10L, VisitScope.UPCOMING, 0, 20);

        // then
        assertSame(mappedResult, result);
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getDoctorVisits(10L, VisitScope.UPCOMING, 0, 20);
    }

    @Test
    void getDoctorVisits_FeignNotFound_ThrowsDoctorNotFoundException() {
        // given
        when(visitClient.getDoctorVisits(10L, VisitScope.UPCOMING, 0, 20)).thenThrow(notFoundException());

        // when
        DoctorNotFoundException exception = assertThrows(
                DoctorNotFoundException.class,
                () -> visitService.getDoctorVisits(10L, VisitScope.UPCOMING, 0, 20));

        // then
        assertEquals("Doctor with id 10 not found", exception.getMessage());
    }

    @Test
    void cancelVisit_DataCorrect_CallsClient() {
        // when
        visitService.cancelVisit(10L, 1L);

        // then
        verify(visitClient).cancelVisit(10L, 1L);
    }

    @Test
    void cancelVisit_FeignNotFound_ThrowsVisitNotFoundException() {
        // given
        doThrow(notFoundException()).when(visitClient).cancelVisit(10L, 1L);

        // when
        VisitNotFoundException exception = assertThrows(
                VisitNotFoundException.class, () -> visitService.cancelVisit(10L, 1L));

        // then
        assertEquals("Visit with id 1 not found", exception.getMessage());
    }

    @Test
    void getVisitsInRange_DataCorrect_ReturnsMappedPagedResult() {
        // given
        LocalDateTime from = LocalDateTime.of(2026, 9, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 9, 2, 0, 0);
        PageResponse<VisitDto> clientResponse = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        when(visitClient.getVisitsInRange(from, to, "cardiology", 0, 20)).thenReturn(clientResponse);

        PagedResult<VisitInfo> mappedResult = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<VisitInfo> result = visitService.getVisitsInRange(from, to, "cardiology", 0, 20);

        // then
        assertSame(mappedResult, result);
        assertVisitInfoFieldsMatch(result.getContent().get(0));
        verify(visitClient).getVisitsInRange(from, to, "cardiology", 0, 20);
    }
}