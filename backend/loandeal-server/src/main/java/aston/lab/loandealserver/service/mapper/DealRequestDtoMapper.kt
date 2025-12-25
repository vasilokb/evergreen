package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.dto.LoanDealDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface DealRequestDtoMapper {

    @Mapping(
        target = "mainRequestId",
        expression = "java(java.lang.Long.parseLong(loanDealDto.getMainRequestId()))"
    )
    @Mapping(
        target = "formOwnership",
        expression =
            "java(aston.lab.loandealserver.data.constant.FormOwnership.fromValue(loanDealDto.getFormOwnership()))"
    )
    // без описания, поэтому заглушки
    @Mapping(target = "purpose", constant = "WORKING_CAPITAL")
    @Mapping(target = "loanDeal", ignore = true)
    fun toEntity(loanDealDto: LoanDealDto): DealRequest
}
