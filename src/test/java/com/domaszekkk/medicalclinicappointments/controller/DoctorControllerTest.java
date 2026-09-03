package com.domaszekkk.medicalclinicappointments.controller;

import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DoctorControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private VisitService visitService;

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

    @Test
    void getDoctorVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(buildVisitInfo()), 0, 20, 1, 1);
        when(visitService.getVisits(null, 10L, null, null, null, null, VisitScope.UPCOMING, 0, 20))
                .thenReturn(page);

        // when + then
        mockMvc.perform(get("/doctors/{doctorId}/visits", 10L)
                        .param("scope", "UPCOMING"))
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
    void getDoctorVisits_NoScopeParam_DefaultsToAll() throws Exception {
        // given
        PagedResult<VisitInfo> page = new PagedResult<>(List.of(), 0, 20, 0, 0);
        when(visitService.getVisits(null, 10L, null, null, null, null, VisitScope.ALL, 0, 20))
                .thenReturn(page);

        // when + then
        mockMvc.perform(get("/doctors/{doctorId}/visits", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));

        verify(visitService).getVisits(null, 10L, null, null, null, null, VisitScope.ALL, 0, 20);
    }

    @Test
    void cancelVisit_DataCorrect_Returns204() throws Exception {
        // when + then
        mockMvc.perform(delete("/doctors/{doctorId}/visits/{visitId}", 10L, 1L))
                .andExpect(status().isNoContent());

        verify(visitService).cancelVisit(1L, 10L);
    }
}