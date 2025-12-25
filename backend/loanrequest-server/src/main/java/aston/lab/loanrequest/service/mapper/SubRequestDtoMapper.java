package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.dto.SubRequestDto;
import aston.lab.loanrequest.dto.SubRequestItemResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubRequestDtoMapper {

    @Mapping(target = "requestId", ignore = true)
    @Mapping(target = "subRequestId", ignore = true)
    @Mapping(target = "mainRequest", expression = "java(loanRequest)")
    @Mapping(target = "closeDate", ignore = true)
    @Mapping(target = "subRequestStatus", ignore = true)
    @Mapping(target = "statusUpdateDate", ignore = true)
    SubRequest toEntity(SubRequestDto subRequestDto, LoanRequest loanRequest);

    @Mapping(target = "nameClient", source = "subRequest.mainRequest.nameClient")
    @Mapping(target = "innClient", source = "subRequest.mainRequest.innClient")
    SubRequestItemResponseDto toSubRequestItemResponseDto(SubRequest subRequest);
}
