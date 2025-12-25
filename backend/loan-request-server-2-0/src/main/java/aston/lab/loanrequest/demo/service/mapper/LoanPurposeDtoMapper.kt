package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.dto.PurposeDto
import org.mapstruct.Mapper

@Mapper
interface LoanPurposeDtoMapper {

    fun toDto(loanPurpose: LoanPurpose): PurposeDto

    fun toLoanPurpose(purposeDto: PurposeDto): LoanPurpose

}