package aston.lab.loandealserver.controller

import aston.lab.loandealserver.controller.feign.LoanRequestFeignClient
import aston.lab.loandealserver.service.LoanDealService
import aston.lab.loandealserver.service.PayOrderService
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.MessageSource
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc

@WebMvcTest(
    controllers =
        [
            LoanDealController::class,
            HelloController::class,
            HealthCheckController::class,
            PayOrderController::class
        ]
)
@ActiveProfiles("test")
abstract class AbstractMvcTest {

    @Autowired protected lateinit var mockMvc: MockMvc

    protected val objectMapper =
        ObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

    @MockitoBean protected lateinit var loanDealService: LoanDealService

    @MockitoBean protected lateinit var loanRequestFeignClient: LoanRequestFeignClient

    @MockitoBean
    protected lateinit var payOrderService: PayOrderService

    @Autowired
    protected lateinit var messageSource: MessageSource
}