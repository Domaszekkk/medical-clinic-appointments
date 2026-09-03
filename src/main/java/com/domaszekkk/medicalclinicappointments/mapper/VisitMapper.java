package com.domaszekkk.medicalclinicappointments.mapper;

import com.domaszekkk.medicalclinicappointments.dto.external.PageResponse;
import com.domaszekkk.medicalclinicappointments.dto.external.VisitDto;
import com.domaszekkk.medicalclinicappointments.dto.internal.PagedResult;
import com.domaszekkk.medicalclinicappointments.dto.internal.VisitInfo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VisitMapper {

    VisitInfo toVisitInfo(VisitDto dto);

    List<VisitInfo> toVisitInfoList(List<VisitDto> dtos);

    default PagedResult<VisitInfo> toPagedResult(PageResponse<VisitDto> pageResponse) {
        return new PagedResult<>(
                toVisitInfoList(pageResponse.getContent()),
                pageResponse.getPageNumber(),
                pageResponse.getPageSize(),
                pageResponse.getTotalElements(),
                pageResponse.getTotalPages()
        );
    }
}