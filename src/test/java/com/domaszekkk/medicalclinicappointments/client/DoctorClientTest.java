package com.domaszekkk.medicalclinicappointments.client;

import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.exception.ExternalServiceUnavailableException;
import tools.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnableWireMock(@ConfigureWireMock(port = 8089))
class DoctorClientTest {
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private DoctorClient doctorClient;

    private DoctorDto buildDoctorDto() {
        return DoctorDto.builder()
                .id(1L)
                .firstName("Jan")
                .lastName("Kowalski")
                .specialization("cardiology")
                .userId(99L)
                .build();
    }

    private PageResponse<DoctorDto> buildPageResponse() {
        return new PageResponse<>(List.of(buildDoctorDto()), 0, 20, 1, 1);
    }

    @Test
    void getDoctors_DataCorrect_ReturnsPageResponse() throws Exception {
        // given
        String jsonResponseBody = objectMapper.writeValueAsString(buildPageResponse());
        stubFor(get(urlPathEqualTo("/doctors"))
                .willReturn(okJson(jsonResponseBody)));

        // when
        PageResponse<DoctorDto> result = doctorClient.getDoctors("cardiology", 0, 20);

        // then
        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(1L, result.getContent().get(0).getId()),
                () -> assertEquals("Jan", result.getContent().get(0).getFirstName()),
                () -> assertEquals("Kowalski", result.getContent().get(0).getLastName()),
                () -> assertEquals("cardiology", result.getContent().get(0).getSpecialization()),
                () -> assertEquals(99L, result.getContent().get(0).getUserId()),
                () -> assertEquals(0, result.getPageNumber()),
                () -> assertEquals(20, result.getPageSize()),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(1, result.getTotalPages())
        );
    }

    @Test
    void getDoctors_ServiceUnavailableThenSuccess_RetriesAndReturnsResponse() throws Exception {
        // given
        String jsonResponseBody = objectMapper.writeValueAsString(buildPageResponse());

        stubFor(get(urlPathEqualTo("/doctors"))
                .inScenario("doctor-retry-scenario")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("SECOND_ATTEMPT"));

        stubFor(get(urlPathEqualTo("/doctors"))
                .inScenario("doctor-retry-scenario")
                .whenScenarioStateIs("SECOND_ATTEMPT")
                .willReturn(okJson(jsonResponseBody)));

        // when
        PageResponse<DoctorDto> result = doctorClient.getDoctors("cardiology", 0, 20);

        // then
        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals("Jan", result.getContent().get(0).getFirstName())
        );
    }

    @Test
    void getDoctors_ServiceUnavailablePersists_FallbackReturnsEmptyPage() {
        // given
        stubFor(get(urlPathEqualTo("/doctors"))
                .willReturn(aResponse().withStatus(503)));

        // when
        PageResponse<DoctorDto> result = doctorClient.getDoctors("cardiology", 0, 20);

        // then
        assertAll(
                () -> assertTrue(result.getContent().isEmpty()),
                () -> assertEquals(0, result.getTotalElements()),
                () -> assertEquals(0, result.getTotalPages())
        );
    }
}