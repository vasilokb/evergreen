package aston.lab.bkiserver.controller

import aston.lab.bkiserver.config.GET_CREDIT_RATING_NAMESPACE
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRatingResponse
import aston.lab.bkiserver.service.CreditRatingService
import org.springframework.stereotype.Component
import org.springframework.ws.server.endpoint.annotation.Endpoint
import org.springframework.ws.server.endpoint.annotation.PayloadRoot
import org.springframework.ws.server.endpoint.annotation.RequestPayload
import org.springframework.ws.server.endpoint.annotation.ResponsePayload

@Endpoint
@Component
class CreditRatingEndpoint(
    val creditRatingService: CreditRatingService,
) {

    @PayloadRoot(namespace = GET_CREDIT_RATING_NAMESPACE, localPart = "CalcCreditRating")
    @ResponsePayload
    fun getCreditRating(@RequestPayload request: CalcCreditRating): CalcCreditRatingResponse {
        return creditRatingService.calcCreditRating(request)
    }

}