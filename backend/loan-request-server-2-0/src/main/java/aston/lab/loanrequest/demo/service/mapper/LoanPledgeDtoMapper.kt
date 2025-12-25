package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.dto.PledgeDto
import org.mapstruct.Mapper


@Mapper
interface LoanPledgeDtoMapper {

    fun toDto(pledge: LoanPledge) : PledgeDto

    fun toLoanPledge(pledgeDto: PledgeDto) : LoanPledge

}