package com.domaszekkk.medicalclinicappointments.service;

import com.domaszekkk.medicalclinicappointments.client.VisitClient;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.exception.DoctorNotFoundException;
import com.domaszekkk.medicalclinicappointments.exception.PatientNotFoundException;
import com.domaszekkk.medicalclinicappointments.exception.VisitConflictException;
import com.domaszekkk.medicalclinicappointments.exception.VisitNotFoundException;
import com.domaszekkk.medicalclinicappointments.mapper.VisitMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VisitService {
    private final VisitClient visitClient;
    private final VisitMapper visitMapper;

    public PagedResult<VisitInfo> getVisits(Long patientId, Long doctorId, LocalDateTime from, LocalDateTime to,
                                            String specialization, Boolean available, VisitScope scope, int page, int size) {
        try {
            return visitMapper.toPagedResult(
                    visitClient.getVisits(patientId, doctorId, from, to, specialization, available, scope, page, size));
        } catch (FeignException.NotFound e) {
            if (patientId != null) {
                throw new PatientNotFoundException(patientId);
            }
            if (doctorId != null) {
                throw new DoctorNotFoundException(doctorId);
            }
            throw e;
        }
    }

    public VisitInfo registerPatientForVisit(Long visitId, Long patientId) {
        try {
            return visitMapper.toVisitInfo(visitClient.registerPatientForVisit(visitId, patientId));
        } catch (FeignException.NotFound e) {
            throw new VisitNotFoundException(visitId);
        } catch (FeignException.Conflict e) {
            throw new VisitConflictException(visitId);
        }
    }

    public void cancelVisit(Long visitId, Long doctorId) {
        try {
            visitClient.cancelVisit(visitId, doctorId);
        } catch (FeignException.NotFound e) {
            throw new VisitNotFoundException(visitId);
        }
    }
}