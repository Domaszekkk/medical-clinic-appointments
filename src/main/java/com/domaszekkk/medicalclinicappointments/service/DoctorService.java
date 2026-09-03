package com.domaszekkk.medicalclinicappointments.service;

import com.domaszekkk.medicalclinicappointments.client.DoctorClient;
import com.domaszekkk.medicalclinicappointments.dto.internal.DoctorInfo;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.mapper.DoctorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorClient doctorClient;
    private final DoctorMapper doctorMapper;

    public PagedResult<DoctorInfo> getDoctors(String specialization, int page, int size) {
        return doctorMapper.toPagedResult(doctorClient.getDoctors(specialization, page, size));
    }
}