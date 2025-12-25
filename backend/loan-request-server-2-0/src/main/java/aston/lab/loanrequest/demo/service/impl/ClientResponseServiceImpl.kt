package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.service.ClientService
import aston.lab.loanrequest.demo.service.mapper.ClientResponseDtoMapper
import aston.lab.loanrequest.dto.ClientResponseDto
import org.springframework.stereotype.Service
import java.util.*

@Service
class ClientResponseServiceImpl(
    private val loanRequestRepository: LoanRequestRepository,
    private val clientResponseDtoMapper: ClientResponseDtoMapper
) : ClientService {

    override fun getClientById(clientId: UUID): ClientResponseDto {
        return loanRequestRepository.findByClientId(clientId)
            .firstOrNull()
            ?.let(clientResponseDtoMapper::toDto)
            ?: throw IllegalArgumentException()
    }

}
