package aston.lab.bkiserver.config

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor

@Component
class CreditHistoryValidatingInterceptor() : PayloadValidatingInterceptor() {

    init {
        setSchemas(
            ClassPathResource(GET_HISTORY_SCHEMA),
            ClassPathResource(GENERATE_HISTORY_SCHEMA),
            ClassPathResource(CALC_CREDIT_RATING_SCHEMA)
        )
        setValidateRequest(true)
        setValidateResponse(true)
    }

}