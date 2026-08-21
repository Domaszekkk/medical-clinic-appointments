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
            public PageResponse<VisitDto> getPatientVisits(Long patientId, int page, int size) {
                log.warn("[Fallback] VisitClient#getPatientVisits - returning empty page for patientId={}",
                        patientId, cause);
                return emptyPage(page, size);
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
            public PageResponse<VisitDto> getDoctorAvailableVisits(Long doctorId, int page, int size) {
                if (cause instanceof FeignException.NotFound notFound) {
                    log.warn("[Fallback] VisitClient#getDoctorAvailableVisits - propagating 404 for doctorId={}", doctorId);
                    throw notFound;
                }
                log.warn("[Fallback] VisitClient#getDoctorAvailableVisits - returning empty page for doctorId={}",
                        doctorId, cause);
                return emptyPage(page, size);
            }

            @Override
            public PageResponse<VisitDto> getAvailableVisits(int page, int size) {
                log.warn("[Fallback] VisitClient#getAvailableVisits - returning empty page", cause);
                return emptyPage(page, size);
            }

            @Override
            public PageResponse<VisitDto> getAvailableVisitsInRange(LocalDateTime from, LocalDateTime to,
                                                                    String specialization, int page, int size) {
                log.warn("[Fallback] VisitClient#getAvailableVisitsInRange - returning empty page", cause);
                return emptyPage(page, size);
            }

            @Override
            public PageResponse<VisitDto> getDoctorVisits(Long doctorId, VisitScope scope, int page, int size) {
                if (cause instanceof FeignException.NotFound notFound) {
                    log.warn("[Fallback] VisitClient#getDoctorVisits - propagating 404 for doctorId={}", doctorId);
                    throw notFound;
                }
                log.warn("[Fallback] VisitClient#getDoctorVisits - returning empty page for doctorId={}",
                        doctorId, cause);
                return emptyPage(page, size);
            }

            @Override
            public void cancelVisit(Long doctorId, Long visitId) {
                if (cause instanceof FeignException.NotFound notFound) {
                    log.warn("[Fallback] VisitClient#cancelVisit - propagating 404 for visitId={}", visitId);
                    throw notFound;
                }
                log.error("[Fallback] VisitClient#cancelVisit - doctorId={}, visitId={}", doctorId, visitId, cause);
                throw new ExternalServiceUnavailableException(SERVICE_NAME);
            }

            @Override
            public PageResponse<VisitDto> getVisitsInRange(LocalDateTime from, LocalDateTime to,
                                                           String specialization, int page, int size) {
                log.warn("[Fallback] VisitClient#getVisitsInRange - returning empty page", cause);
                return emptyPage(page, size);
            }

            private PageResponse<VisitDto> emptyPage(int page, int size) {
                return new PageResponse<>(List.of(), page, size, 0, 0);
            }
        };
    }
}