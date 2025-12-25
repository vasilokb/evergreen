package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.dto.PledgeDto

interface LoanPledgeService {

    fun getAllPledges(): List<PledgeDto>

    fun getPledgeById(id: Int): LoanPledge

    fun getPledgeByName(name: String): LoanPledge

    fun getPledgeByDescription(description: String): LoanPledge

}