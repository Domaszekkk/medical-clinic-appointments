package com.domaszekkk.medicalclinicappointments.config;

import com.domaszekkk.medicalclinicappointments.client.VisitClient;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.exception.ExternalServiceUnavailableException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class VisitClientFallbackFactory implements FallbackFactory<VisitClient> {

    private static final String SERVICE_NAME = "medical-clinic";

    @Override
    public VisitClient create(Throwable cause) {
        return new VisitClient() {

            @Override
            public PageResponse<VisitDto> getVisits(Long patientId, Long doctorId, LocalDateTime from, LocalDateTime to,
                                                    String specialization, Boolean available, VisitScope scope,
                                                    int page, int size) {
                if (cause instanceof FeignException.NotFound notFound) {
                    log.warn("[Fallback] VisitClient#getVisits - propagating 404 for patientId={}, doctorId={}",
                            patientId, doctorId);
                    throw notFound;
                }
                log.warn("[Fallback] VisitClient#getVisits - returning empty page", cause);
                return new PageResponse<>(List.of(), page, size, 0, 0);
            }

            @Override
            public VisitDto registerPatientForVisit(Long visitId, Long patientId) {
                if (cause instanceof FeignException.NotFound || cause instanceof FeignException.Conflict) {
                    log.warn("[Fallback] VisitClient#registerPatientForVisit - propagating {} for visitId={}",
                            cause.getClass().getSimpleName(), visitId);
                    throw (FeignException) cause;
                }
                log.error("[Fallback] VisitClient#registerPatientForVisit - visitId={}, patientId={}",
                        visitId, patientId, cause);
                throw new ExternalServiceUnavailableException(SERVICE_NAME);
            }

            @Override
            public void cancelVisit(Long visitId, Long doctorId) {
                if (cause instanceof FeignException.NotFound notFound) {
                    log.warn("[Fallback] VisitClient#cancelVisit - propagating 404 for visitId={}", visitId);
                    throw notFound;
                }
                log.error("[Fallback] VisitClient#cancelVisit - visitId={}, doctorId={}", visitId, doctorId, cause);
                throw new ExternalServiceUnavailableException(SERVICE_NAME);
            }
        };
    }
}