package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.dto.LoanStatusDto

interface LoanStatusService {

    fun getAllStatusDtos(): List<LoanStatusDto>

    fun getStatusDtoById(statusId: Int): LoanStatusDto

    fun getStatusByName(name: String): LoanStatus

    fun getStatusByName(status: Status): LoanStatus

}