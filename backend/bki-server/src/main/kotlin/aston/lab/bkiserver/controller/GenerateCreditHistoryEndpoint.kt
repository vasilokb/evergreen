package aston.lab.bkiserver.controller

import aston.lab.bkiserver.config.GENERATE_HISTORY_NAMESPACE
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistory
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse
import aston.lab.bkiserver.service.GenerateCreditHistoryService
import org.springframework.ws.server.endpoint.annotation.Endpoint
import org.springframework.ws.server.endpoint.annotation.PayloadRoot
import org.springframework.ws.server.endpoint.annotation.RequestPayload
import org.springframework.ws.server.endpoint.annotation.ResponsePayload

@Endpoint
class GenerateCreditHistoryEndpoint(private val service: GenerateCreditHistoryService) {

    @PayloadRoot(namespace = GENERATE_HISTORY_NAMESPACE, localPart = "GenerateCreditHistory")
    @ResponsePayload
    fun generateCreditHistory(@RequestPayload request: GenerateCreditHistory): GenerateCreditHistoryResponse {
        return service.generateCreditHistory(request)
    }

}