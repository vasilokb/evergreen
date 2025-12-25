package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.dto.LoanStatusDto
import org.mapstruct.Mapper

@Mapper
interface LoanStatusDtoMapper {

    fun toDto(loanStatus: LoanStatus): LoanStatusDto

    fun toLoanStatus(loanStatus: LoanStatusDto): LoanStatus

}