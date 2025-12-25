package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.dto.PurposeDto

interface LoanPurposeService {

    fun getAllPurposes(): List<PurposeDto>

     fun getPurposeById(id: Int): LoanPurpose

    fun getPurposeByName(name: String): LoanPurpose

    fun getPurposeByDescription(description: String): LoanPurpose

}