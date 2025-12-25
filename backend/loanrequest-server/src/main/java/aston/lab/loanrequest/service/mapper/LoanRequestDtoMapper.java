package aston.lab.loanrequest.service.mapper;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.dto.LimitStatusPreliminaryApprovedRequestDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.RequestStatusRejectedDto;
import aston.lab.loanrequest.dto.event.LimitStatusPreliminaryApprovedEvent;
import aston.lab.loanrequest.dto.event.RequestStatusRejectedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanRequestDtoMapper {

    @Mapping(
            target = "requestId",
            expression = "java(aston.lab.loanrequest.util.MapperUtil.generateRequestId())")
    @Mapping(
            target = "mainRequestId",
            expression = "java(aston.lab.loanrequest.util.MapperUtil.generateMainRequestId())")
    @Mapping(target = "createDate", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "status", constant = "DRAFT")
    @Mapping(
            target = "purpose",
            expression =
                    "java(aston.lab.loanrequest.data.constant.Purpose.fromValue(loanRequestDto.getPurpose()))")
    @Mapping(target = "closeDate", expression = "java(null)")
    @Mapping(
            target = "formOwnership",
            expression =
                    "java(aston.lab.loanrequest.data.constant.FormOwnership.fromNameToEnum(loanRequestDto.getFormOwnership()))")
    LoanRequest toEntity(LoanRequestDto loanRequestDto);

    @Mapping(target = "recipient", source = "requestDto.recipient")
    @Mapping(target = "channel", source = "requestDto.channel")
    @Mapping(target = "body.requestId", source = "requestDto.requestId")
    @Mapping(target = "body.mainRequestId", source = "loanRequest.mainRequestId")
    @Mapping(target = "body.nameClient", source = "loanRequest.nameClient")
    @Mapping(target = "body.status", source = "loanRequest.status")
    LimitStatusPreliminaryApprovedEvent toEvent(
            LimitStatusPreliminaryApprovedRequestDto requestDto, LoanRequest loanRequest);

    @Mapping(target = "recipient", source = "requestDto.recipient")
    @Mapping(target = "channel", source = "requestDto.channel")
    @Mapping(target = "body.requestId", source = "requestDto.requestId")
    @Mapping(target = "body.mainRequestId", source = "loanRequest.mainRequestId")
    @Mapping(target = "body.nameClient", source = "loanRequest.nameClient")
    @Mapping(target = "body.status", source = "loanRequest.status")
    RequestStatusRejectedEvent toEvent(
            RequestStatusRejectedDto requestDto, LoanRequest loanRequest);
}
