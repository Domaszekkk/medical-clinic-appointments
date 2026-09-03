package com.domaszekkk.medicalclinicappointments.controller;

import com.domaszekkk.medicalclinicappointments.dto.internal.DoctorInfo;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.service.DoctorService;
import com.domaszekkk.medicalclinicappointments.service.VisitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private VisitService visitService;
    @MockitoBean
    private DoctorService doctorService;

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

    private DoctorInfo buildDoctorInfo() {
        return DoctorInfo.builder()
                .id(10L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization("cardiology")
                .build();
    }

    @Test
    void getPatientVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitService.getVisits(20L, null, null, null, null, null, null, 0, 20)).thenReturn(page);

        // when + then
        mockMvc.perform(get("/patients/{patientId}/visits", 20L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].startDateTime").value("2026-09-01T10:00:00"))
                .andExpect(jsonPath("$.content[0].endDateTime").value("2026-09-01T10:30:00"))
                .andExpect(jsonPath("$.content[0].doctorId").value(10))
                .andExpect(jsonPath("$.content[0].patientId").value(20))
                .andExpect(jsonPath("$.content[0].facilityId").value(30))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void registerPatientForVisit_DataCorrect_ReturnsVisit() throws Exception {
        // given
        when(visitService.registerPatientForVisit(1L, 20L)).thenReturn(buildVisitInfo());

        // when + then
        mockMvc.perform(patch("/patients/{patientId}/visits/{visitId}", 20L, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.startDateTime").value("2026-09-01T10:00:00"))
                .andExpect(jsonPath("$.endDateTime").value("2026-09-01T10:30:00"))
                .andExpect(jsonPath("$.doctorId").value(10))
                .andExpect(jsonPath("$.patientId").value(20))
                .andExpect(jsonPath("$.facilityId").value(30));

        verify(visitService).registerPatientForVisit(1L, 20L);
    }

    @Test
    void getDoctorAvailableVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitService.getVisits(null, 10L, null, null, null, true, null, 0, 20)).thenReturn(page);

        // when + then
        mockMvc.perform(get("/patients/doctors/{doctorId}/visits/available", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].doctorId").value(10));
    }

    @Test
    void getVisits_FilterByAvailable_ReturnsVisits() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitService.getVisits(null, null,
                LocalDateTime.of(2026, 9, 1, 0, 0),
                LocalDateTime.of(2026, 9, 2, 0, 0),
                "cardiology", true, null, 0, 20)).thenReturn(page);

        // when + then
        mockMvc.perform(get("/patients/visits")
                        .param("from", "2026-09-01T00:00:00")
                        .param("to", "2026-09-02T00:00:00")
                        .param("specialization", "cardiology")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void getDoctors_DataCorrect_ReturnsDoctors() throws Exception {
        // given
        PagedResult<DoctorInfo> page = new PagedResult<>(List.of(buildDoctorInfo()), 0, 20, 1, 1);
        when(doctorService.getDoctors("cardiology", 0, 20)).thenReturn(page);

        // when + then
        mockMvc.perform(get("/patients/doctors")
                        .param("specialization", "cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].firstName").value("Jan"))
                .andExpect(jsonPath("$.content[0].lastName").value("Kowalski"))
                .andExpect(jsonPath("$.content[0].specialization").value("cardiology"));
    }

    @Test
    void getVisits_FilterByDateRangeAndSpecialization_ReturnsVisits() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitService.getVisits(null, null,
                LocalDateTime.of(2026, 9, 1, 0, 0),
                LocalDateTime.of(2026, 9, 2, 0, 0),
                "cardiology", null, null, 0, 20)).thenReturn(page);

        // when + then
        mockMvc.perform(get("/patients/visits")
                        .param("from", "2026-09-01T00:00:00")
                        .param("to", "2026-09-02T00:00:00")
                        .param("specialization", "cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1));
    }
}