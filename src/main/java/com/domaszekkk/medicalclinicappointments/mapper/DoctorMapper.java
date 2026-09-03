package com.domaszekkk.medicalclinicappointments.mapper;

import com.domaszekkk.medicalclinicappointments.dto.external.DoctorDto;
import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.internal.DoctorInfo;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DoctorMapper {

    DoctorInfo toDoctorInfo(DoctorDto dto);

    List<DoctorInfo> toDoctorInfoList(List<DoctorDto> dtos);

    default PagedResult<DoctorInfo> toPagedResult(PageResponse<DoctorDto> pageResponse) {
        return new PagedResult<>(
                toDoctorInfoList(pageResponse.getContent()),
                pageResponse.getPageNumber(),
                pageResponse.getPageSize(),
                pageResponse.getTotalElements(),
                pageResponse.getTotalPages()
        );
    }
}