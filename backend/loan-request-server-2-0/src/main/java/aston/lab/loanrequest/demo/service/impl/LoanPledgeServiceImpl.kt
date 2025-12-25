package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.repository.LoanPledgeRepository
import aston.lab.loanrequest.demo.service.LoanPledgeService
import aston.lab.loanrequest.demo.service.mapper.LoanPledgeDtoMapper
import aston.lab.loanrequest.dto.PledgeDto
import org.springframework.stereotype.Service

@Service
class LoanPledgeServiceImpl(
    private val loanPledgeRepository: LoanPledgeRepository,
    private val loanPledgeDtoMapper: LoanPledgeDtoMapper,
) : LoanPledgeService {

    override fun getAllPledges(): List<PledgeDto> {
        return loanPledgeRepository.findAll().stream().map(loanPledgeDtoMapper::toDto).toList()
    }

    override fun getPledgeById(id: Int): LoanPledge {
        return loanPledgeRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Нет обеспечения с id = $id") }
    }

    override fun getPledgeByName(name: String): LoanPledge {
        return loanPledgeRepository.findByName(name)
            .orElseThrow { IllegalArgumentException("Нет обязательств с таким name - $name") }
    }

    override fun getPledgeByDescription(description: String): LoanPledge {
        return loanPledgeRepository.findByDescription(description)
            .orElseThrow { IllegalArgumentException("Нет обязательств с таким description - $description") }
    }

}