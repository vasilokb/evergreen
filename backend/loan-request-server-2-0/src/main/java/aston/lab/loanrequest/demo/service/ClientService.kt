package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.dto.ClientResponseDto
import java.util.UUID

interface ClientService {

    fun getClientById(clientId: UUID): ClientResponseDto

}