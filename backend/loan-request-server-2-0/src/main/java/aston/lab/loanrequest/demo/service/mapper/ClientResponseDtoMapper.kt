package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.dto.ClientResponseDto
import org.springframework.stereotype.Component

@Component
class ClientResponseDtoMapper {

    fun toDto(loanRequest: LoanRequest): ClientResponseDto {
        return ClientResponseDto(
            clientName = loanRequest.nameClient,
            inn = loanRequest.innClient,
            ogrn = loanRequest.ogrnClient,
            formOwnership = loanRequest.formOwnership.name,
            okved = loanRequest.okvedClient
        )
    }

}
