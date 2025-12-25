package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.service.LoanStatusService
import aston.lab.loanrequest.demo.service.mapper.LoanStatusDtoMapper
import aston.lab.loanrequest.dto.LoanStatusDto
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

@Service
class LoanStatusServiceImpl(
    private val loanStatusRepository: LoanStatusRepository,
    private val loanStatusDtoMapper: LoanStatusDtoMapper,
) : LoanStatusService {
    override fun getAllStatusDtos(): List<LoanStatusDto> {
        return loanStatusRepository.findAll().stream()
            .map(loanStatusDtoMapper::toDto).toList()
    }

    override fun getStatusDtoById(statusId: Int): LoanStatusDto {
        val loanStatus = loanStatusRepository.findById(statusId)
            .orElseThrow { NoSuchElementException("Нет статуса с таким id - $statusId") }
        return loanStatusDtoMapper.toDto(loanStatus)
    }

    override fun getStatusByName(name: String): LoanStatus {
        return loanStatusRepository.findByName(name)
            .orElseThrow { IllegalArgumentException("Нет статуса с таким name - $name") }
    }

    @Cacheable("statusByName")
    override fun getStatusByName(status: Status): LoanStatus {
        return loanStatusRepository.findByName(status.name)
            .orElseThrow { IllegalArgumentException("Нет статуса с таким name - ${status.name}") }
    }
}