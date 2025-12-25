package aston.lab.authorizationserver.mapper;

import aston.lab.authorizationserver.dto.response.EmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.PagedResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring")
public interface PaginationMapper {

    @Mapping(target = "totalPages", source = "totalPages")
    @Mapping(target = "currentPage", expression = "java(page.getNumber() + 1)")
    @Mapping(target = "content", source = "content")
    PagedResponseDto<EmployeeResponseDto> toPagedResponse(Page<EmployeeResponseDto> page);

}