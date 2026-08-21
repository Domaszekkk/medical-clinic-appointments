package com.domaszekkk.medicalclinicappointments.integration;

import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EnableWireMock(@ConfigureWireMock(port = 8089))
class MedicalClinicAppointmentsIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JsonMapper jsonMapper;

    private DoctorDto buildDoctorDto() {
        return DoctorDto.builder()
                .id(10L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization("cardiology")
                .userId(99L)
                .build();
    }

    private VisitDto buildVisitDto() {
        return new VisitDto(1L,
                LocalDateTime.of(2026, 9, 1, 10, 0),
                LocalDateTime.of(2026, 9, 1, 10, 30),
                10L, 20L, 30L);
    }

    private String doctorsPageJson() throws Exception {
        PageResponse<DoctorDto> page = new PageResponse<>(List.of(buildDoctorDto()), 0, 20, 1, 1);
        return jsonMapper.writeValueAsString(page);
    }

    private String visitsPageJson() throws Exception {
        PageResponse<VisitDto> page = new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
        return jsonMapper.writeValueAsString(page);
    }

    @Test
    void getDoctors_DataCorrect_ReturnsDoctors() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/doctors"))
                .willReturn(okJson(doctorsPageJson())));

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
    void getDoctors_DataMasterUnavailable_ReturnsEmptyPage() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/doctors"))
                .willReturn(aResponse().withStatus(503)));

        // when + then
        mockMvc.perform(get("/patients/doctors")
                        .param("specialization", "cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void getPatientVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/patients/20/visits"))
                .willReturn(okJson(visitsPageJson())));

        // when + then
        mockMvc.perform(get("/patients/{patientId}/visits", 20L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].doctorId").value(10))
                .andExpect(jsonPath("$.content[0].patientId").value(20));
    }

    @Test
    void registerPatientForVisit_DataCorrect_ReturnsVisit() throws Exception {
        // given
        stubFor(WireMock.put(urlPathEqualTo("/visits/1"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildVisitDto()))));

        // when + then
        mockMvc.perform(patch("/patients/{patientId}/visits/{visitId}", 20L, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.doctorId").value(10))
                .andExpect(jsonPath("$.patientId").value(20));
    }

    @Test
    void registerPatientForVisit_VisitNotFound_ReturnsNotFound() throws Exception {
        // given
        stubFor(WireMock.put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        mockMvc.perform(patch("/patients/{patientId}/visits/{visitId}", 20L, 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Visit with id 1 not found"));
    }

    @Test
    void registerPatientForVisit_VisitAlreadyTaken_ReturnsConflict() throws Exception {
        // given
        stubFor(WireMock.put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(409)));

        // when + then
        mockMvc.perform(patch("/patients/{patientId}/visits/{visitId}", 20L, 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Visit with id 1 is no longer available"));
    }

    @Test
    void registerPatientForVisit_DataMasterUnavailable_ReturnsServiceUnavailable() throws Exception {
        // given
        stubFor(WireMock.put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(503)));

        // when + then
        mockMvc.perform(patch("/patients/{patientId}/visits/{visitId}", 20L, 1L))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("medical-clinic is currently unavailable"));
    }

    @Test
    void getDoctorAvailableVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/doctors/10/visits/available"))
                .willReturn(okJson(visitsPageJson())));

        // when + then
        mockMvc.perform(get("/patients/doctors/{doctorId}/visits/available", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].doctorId").value(10));
    }

    @Test
    void getDoctorAvailableVisits_DoctorNotFound_ReturnsNotFound() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/doctors/10/visits/available"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        mockMvc.perform(get("/patients/doctors/{doctorId}/visits/available", 10L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Doctor with id 10 not found"));
    }

    @Test
    void getDoctorVisits_DataCorrect_ReturnsVisits() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/doctors/10/visits"))
                .willReturn(okJson(visitsPageJson())));

        // when + then
        mockMvc.perform(get("/doctors/{doctorId}/visits", 10L)
                        .param("scope", "UPCOMING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void cancelVisit_DataCorrect_Returns204() throws Exception {
        // given
        stubFor(WireMock.delete(urlPathEqualTo("/doctors/10/visits/1"))
                .willReturn(aResponse().withStatus(204)));

        // when + then
        mockMvc.perform(delete("/doctors/{doctorId}/visits/{visitId}", 10L, 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void cancelVisit_VisitNotFound_ReturnsNotFound() throws Exception {
        // given
        stubFor(WireMock.delete(urlPathEqualTo("/doctors/10/visits/1"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        mockMvc.perform(delete("/doctors/{doctorId}/visits/{visitId}", 10L, 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Visit with id 1 not found"));
    }

    @Test
    void cancelVisit_DataMasterUnavailable_ReturnsServiceUnavailable() throws Exception {
        // given
        stubFor(WireMock.delete(urlPathEqualTo("/doctors/10/visits/1"))
                .willReturn(aResponse().withStatus(503)));

        // when + then
        mockMvc.perform(delete("/doctors/{doctorId}/visits/{visitId}", 10L, 1L))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("medical-clinic is currently unavailable"));
    }

    @Test
    void getVisitsInRange_DataCorrect_ReturnsVisits() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/visits"))
                .willReturn(okJson(visitsPageJson())));

        // when + then
        mockMvc.perform(get("/patients/visits")
                        .param("from", "2026-09-01T00:00:00")
                        .param("to", "2026-09-02T00:00:00")
                        .param("specialization", "cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    void getAvailableVisitsInRange_DataCorrect_ReturnsVisits() throws Exception {
        // given
        stubFor(WireMock.get(urlPathEqualTo("/visits/available/search"))
                .willReturn(okJson(visitsPageJson())));

        // when + then
        mockMvc.perform(get("/patients/visits/available")
                        .param("from", "2026-09-01T00:00:00")
                        .param("to", "2026-09-02T00:00:00")
                        .param("specialization", "cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
    }
}