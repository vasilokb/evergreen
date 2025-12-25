package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.api.ClientApi
import aston.lab.loanrequest.demo.service.ClientService
import aston.lab.loanrequest.dto.ClientResponseDto
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*

@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class ClientController(private val clientService: ClientService) : ClientApi {

    override fun getClient(clientId: UUID): ResponseEntity<ClientResponseDto> {
        return ResponseEntity.ok(clientService.getClientById(clientId))
    }

}