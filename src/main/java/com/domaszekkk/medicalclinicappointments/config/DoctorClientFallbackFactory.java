package com.domaszekkk.medicalclinicappointments.config;

import com.domaszekkk.medicalclinicappointments.client.DoctorClient;
import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.exception.ExternalServiceUnavailableException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class DoctorClientFallbackFactory implements FallbackFactory<DoctorClient> {

    @Override
    public DoctorClient create(Throwable cause) {
        return new DoctorClient() {
            @Override
            public PageResponse<DoctorDto> getDoctors(String specialization, int page, int size) {
                log.warn("[Fallback] DoctorClient#getDoctors - returning empty page for specialization={}",
                        specialization, cause);
                return new PageResponse<>(List.of(), page, size, 0, 0);
            }
        };
    }
}