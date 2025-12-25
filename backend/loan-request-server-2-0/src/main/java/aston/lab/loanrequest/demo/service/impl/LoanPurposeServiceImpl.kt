package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.repository.LoanPurposeRepository
import aston.lab.loanrequest.demo.service.LoanPurposeService
import aston.lab.loanrequest.demo.service.mapper.LoanPurposeDtoMapper
import aston.lab.loanrequest.dto.PurposeDto
import org.springframework.stereotype.Service

@Service
class LoanPurposeServiceImpl(
    private val loanPurposeRepository: LoanPurposeRepository,
    private val loanPurposeDtoMapper: LoanPurposeDtoMapper,
) : LoanPurposeService {
    override fun getAllPurposes(): List<PurposeDto> {
        return loanPurposeRepository.findAll().stream().map(loanPurposeDtoMapper::toDto).toList()
    }

    override fun getPurposeById(id: Int): LoanPurpose {
        return loanPurposeRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Нет цели с id = $id") }
    }

    override fun getPurposeByName(name: String): LoanPurpose {
        return loanPurposeRepository.findByName(name)
            .orElseThrow { IllegalArgumentException("Нет цели с таким name - $name") }
    }

    override fun getPurposeByDescription(description: String): LoanPurpose {
        return loanPurposeRepository.findByDescription(description)
            .orElseThrow { IllegalArgumentException("Нет цели с таким description - $description") }
    }

}