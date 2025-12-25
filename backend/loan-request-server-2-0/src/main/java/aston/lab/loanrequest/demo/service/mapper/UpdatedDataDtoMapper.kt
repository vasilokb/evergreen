package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface UpdatedDataDtoMapper {

    @Mapping(target = "termMonths", source = "termMonths")
    @Mapping(target = "purpose", source = "loanRequest.purpose.description")
    @Mapping(target = "pledge", source = "loanRequest.pledge.description")
    fun toDto(loanRequest: LoanRequest): UpdatedLoanRequestResponseDto

}