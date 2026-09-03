package com.domaszekkk.medicalclinicappointments.client;

import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.exception.ExternalServiceUnavailableException;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnableWireMock(@ConfigureWireMock(port = 8089))
class VisitClientTest {
    @Autowired
    private JsonMapper jsonMapper;
    @Autowired
    private VisitClient visitClient;

    private VisitDto buildVisitDto() {
        return new VisitDto(1L,
                LocalDateTime.of(2026, 9, 1, 10, 0),
                LocalDateTime.of(2026, 9, 1, 10, 30),
                10L, 20L, 30L);
    }

    private PageResponse<VisitDto> buildPageResponse() {
        return new PageResponse<>(List.of(buildVisitDto()), 0, 20, 1, 1);
    }

    private void assertVisitDtoFieldsMatch(VisitDto result) {
        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals(LocalDateTime.of(2026, 9, 1, 10, 0), result.getStartDateTime()),
                () -> assertEquals(LocalDateTime.of(2026, 9, 1, 10, 30), result.getEndDateTime()),
                () -> assertEquals(10L, result.getDoctorId()),
                () -> assertEquals(20L, result.getPatientId()),
                () -> assertEquals(30L, result.getFacilityId())
        );
    }

    private void assertPageMetadataMatches(PageResponse<VisitDto> result) {
        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(0, result.getPageNumber()),
                () -> assertEquals(20, result.getPageSize()),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(1, result.getTotalPages())
        );
    }

    @Test
    void getVisits_FilterByPatientId_ReturnsPageResponse() throws Exception {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildPageResponse()))));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(20L, null, null, null, null, null, null, 0, 20);

        // then
        assertPageMetadataMatches(result);
        assertVisitDtoFieldsMatch(result.getContent().get(0));
    }

    @Test
    void getVisits_FilterByDoctorIdAndAvailable_ReturnsPageResponse() throws Exception {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildPageResponse()))));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(null, 10L, null, null, null, true, null, 0, 20);

        // then
        assertPageMetadataMatches(result);
        assertVisitDtoFieldsMatch(result.getContent().get(0));
    }

    @Test
    void getVisits_FilterByDateRangeAndSpecialization_ReturnsPageResponse() throws Exception {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildPageResponse()))));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(null, null,
                LocalDateTime.of(2026, 9, 1, 0, 0),
                LocalDateTime.of(2026, 9, 2, 0, 0),
                "cardiology", null, null, 0, 20);

        // then
        assertPageMetadataMatches(result);
        assertVisitDtoFieldsMatch(result.getContent().get(0));
    }

    @Test
    void getVisits_FilterByDoctorIdAndScope_ReturnsPageResponse() throws Exception {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildPageResponse()))));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(null, 10L, null, null, null, null, VisitScope.UPCOMING, 0, 20);

        // then
        assertPageMetadataMatches(result);
        assertVisitDtoFieldsMatch(result.getContent().get(0));
    }

    @Test
    void getVisits_ServiceUnavailableThenSuccess_RetriesAndReturnsResponse() throws Exception {
        // given
        String jsonResponseBody = jsonMapper.writeValueAsString(buildPageResponse());

        stubFor(get(urlPathEqualTo("/visits"))
                .inScenario("visits-retry-scenario")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("SECOND_ATTEMPT"));

        stubFor(get(urlPathEqualTo("/visits"))
                .inScenario("visits-retry-scenario")
                .whenScenarioStateIs("SECOND_ATTEMPT")
                .willReturn(okJson(jsonResponseBody)));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(20L, null, null, null, null, null, null, 0, 20);

        // then
        assertPageMetadataMatches(result);
    }

    @Test
    void getVisits_ServiceUnavailablePersists_FallbackReturnsEmptyPage() {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(aResponse().withStatus(503)));

        // when
        PageResponse<VisitDto> result = visitClient.getVisits(20L, null, null, null, null, null, null, 0, 20);

        // then
        assertAll(
                () -> assertTrue(result.getContent().isEmpty()),
                () -> assertEquals(0, result.getTotalElements())
        );
    }

    @Test
    void getVisits_NotFound_ThrowsFeignNotFoundException() {
        // given
        stubFor(get(urlPathEqualTo("/visits"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        assertThrows(FeignException.NotFound.class,
                () -> visitClient.getVisits(20L, null, null, null, null, null, null, 0, 20));
    }

    @Test
    void registerPatientForVisit_DataCorrect_ReturnsVisitDto() throws Exception {
        // given
        stubFor(put(urlPathEqualTo("/visits/1"))
                .willReturn(okJson(jsonMapper.writeValueAsString(buildVisitDto()))));

        // when
        VisitDto result = visitClient.registerPatientForVisit(1L, 20L);

        // then
        assertVisitDtoFieldsMatch(result);
    }

    @Test
    void registerPatientForVisit_NotFound_ThrowsFeignNotFoundException() {
        // given
        stubFor(put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        assertThrows(FeignException.NotFound.class, () -> visitClient.registerPatientForVisit(1L, 20L));
    }

    @Test
    void registerPatientForVisit_Conflict_ThrowsFeignConflictException() {
        // given
        stubFor(put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(409)));

        // when + then
        assertThrows(FeignException.Conflict.class, () -> visitClient.registerPatientForVisit(1L, 20L));
    }

    @Test
    void registerPatientForVisit_ServiceUnavailablePersists_FallbackThrowsExternalServiceUnavailableException() {
        // given
        stubFor(put(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(503)));

        // when + then
        assertThrows(ExternalServiceUnavailableException.class,
                () -> visitClient.registerPatientForVisit(1L, 20L));
    }

    @Test
    void cancelVisit_DataCorrect_CompletesSuccessfully() {
        // given
        stubFor(delete(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(204)));

        // when + then
        assertDoesNotThrow(() -> visitClient.cancelVisit(1L, 10L));
    }

    @Test
    void cancelVisit_NotFound_ThrowsFeignNotFoundException() {
        // given
        stubFor(delete(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(404)));

        // when + then
        assertThrows(FeignException.NotFound.class, () -> visitClient.cancelVisit(1L, 10L));
    }

    @Test
    void cancelVisit_ServiceUnavailablePersists_FallbackThrowsExternalServiceUnavailableException() {
        // given
        stubFor(delete(urlPathEqualTo("/visits/1"))
                .willReturn(aResponse().withStatus(503)));

        // when + then
        assertThrows(ExternalServiceUnavailableException.class, () -> visitClient.cancelVisit(1L, 10L));
    }
}