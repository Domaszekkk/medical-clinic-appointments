package com.domaszekkk.medicalclinicappointments.service;

import com.domaszekkk.medicalclinicappointments.client.DoctorClient;
import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.internal.DoctorInfo;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.mapper.DoctorMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DoctorServiceTest {
    private DoctorClient doctorClient;
    private DoctorMapper doctorMapper;
    private DoctorService doctorService;

    @BeforeEach
    void setup() {
        this.doctorClient = Mockito.mock(DoctorClient.class);
        this.doctorMapper = Mockito.mock(DoctorMapper.class);
        this.doctorService = new DoctorService(doctorClient, doctorMapper);
    }

    @Test
    void getDoctors_DataCorrect_ReturnsMappedPagedResult() {
        // given
        DoctorDto doctorDto = new DoctorDto(1L, "Jan", "Kowalski", "cardiology", 99L);
        PageResponse<DoctorDto> clientResponse = new PageResponse<>(List.of(doctorDto), 0, 20, 1, 1);
        when(doctorClient.getDoctors("cardiology", 0, 20)).thenReturn(clientResponse);

        DoctorInfo doctorInfo = DoctorInfo.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization("cardiology")
                .build();
        PagedResult<DoctorInfo> mappedResult = new PagedResult<>(List.of(doctorInfo), 0, 20, 1, 1);
        when(doctorMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<DoctorInfo> result = doctorService.getDoctors("cardiology", 0, 20);

        // then
        assertAll(
                () -> assertSame(mappedResult, result),
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(1L, result.getContent().get(0).getId()),
                () -> assertEquals("Jan", result.getContent().get(0).getFirstName()),
                () -> assertEquals("Kowalski", result.getContent().get(0).getLastName()),
                () -> assertEquals("cardiology", result.getContent().get(0).getSpecialization()),
                () -> assertEquals(0, result.getPageNumber()),
                () -> assertEquals(20, result.getPageSize()),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(1, result.getTotalPages())
        );
        verify(doctorClient).getDoctors("cardiology", 0, 20);
        verify(doctorMapper).toPagedResult(clientResponse);
    }

    @Test
    void getDoctors_NoSpecializationFilter_CallsClientWithNullSpecialization() {
        // given
        PageResponse<DoctorDto> clientResponse = new PageResponse<>(List.of(), 0, 20, 0, 0);
        when(doctorClient.getDoctors(null, 0, 20)).thenReturn(clientResponse);

        PagedResult<DoctorInfo> mappedResult = new PagedResult<>(List.of(), 0, 20, 0, 0);
        when(doctorMapper.toPagedResult(clientResponse)).thenReturn(mappedResult);

        // when
        PagedResult<DoctorInfo> result = doctorService.getDoctors(null, 0, 20);

        // then
        assertAll(
                () -> assertSame(mappedResult, result),
                () -> assertEquals(0, result.getContent().size()),
                () -> assertEquals(0, result.getTotalElements()),
                () -> assertEquals(0, result.getTotalPages())
        );
        verify(doctorClient).getDoctors(null, 0, 20);
    }
}