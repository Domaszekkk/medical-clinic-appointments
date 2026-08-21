package com.domaszekkk.medicalclinicappointments.service;

import com.domaszekkk.medicalclinicappointments.client.VisitClient;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitScope;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import com.domaszekkk.medicalclinicappointments.exception.DoctorNotFoundException;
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

    public PagedResult<VisitInfo> getPatientVisits(Long patientId, int page, int size) {
        return visitMapper.toPagedResult(visitClient.getPatientVisits(patientId, page, size));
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

    public PagedResult<VisitInfo> getDoctorAvailableVisits(Long doctorId, int page, int size) {
        try {
            return visitMapper.toPagedResult(visitClient.getDoctorAvailableVisits(doctorId, page, size));
        } catch (FeignException.NotFound e) {
            throw new DoctorNotFoundException(doctorId);
        }
    }

    public PagedResult<VisitInfo> getAvailableVisits(int page, int size) {
        return visitMapper.toPagedResult(visitClient.getAvailableVisits(page, size));
    }

    public PagedResult<VisitInfo> getAvailableVisitsInRange(LocalDateTime from, LocalDateTime to,
                                                            String specialization, int page, int size) {
        return visitMapper.toPagedResult(visitClient.getAvailableVisitsInRange(from, to, specialization, page, size));
    }

    public PagedResult<VisitInfo> getDoctorVisits(Long doctorId, VisitScope scope, int page, int size) {
        try {
            return visitMapper.toPagedResult(visitClient.getDoctorVisits(doctorId, scope, page, size));
        } catch (FeignException.NotFound e) {
            throw new DoctorNotFoundException(doctorId);
        }
    }

    public void cancelVisit(Long doctorId, Long visitId) {
        try {
            visitClient.cancelVisit(doctorId, visitId);
        } catch (FeignException.NotFound e) {
            throw new VisitNotFoundException(visitId);
        }
    }

    public PagedResult<VisitInfo> getVisitsInRange(LocalDateTime from, LocalDateTime to,
                                                   String specialization, int page, int size) {
        return visitMapper.toPagedResult(visitClient.getVisitsInRange(from, to, specialization, page, size));
    }
}