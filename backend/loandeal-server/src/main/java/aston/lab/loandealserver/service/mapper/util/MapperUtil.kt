package aston.lab.loandealserver.service.mapper.util

import aston.lab.loandealserver.dto.LoanDealDto
import kotlin.random.Random

object MapperUtil {

    @JvmStatic
    fun generateCreditNumber(loanDealDto: LoanDealDto): String {
        return "EVG-" +
            loanDealDto.curAccId.substring(0, 4) +
            "-" +
            loanDealDto.curAccId.substring(4, 8) +
            "-" +
            Random.nextInt(100, 999)
    }
}
