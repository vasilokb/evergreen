package aston.lab.loandealserver.controller

import aston.lab.loandealserver.api.PayOrderApi
import aston.lab.loandealserver.dto.PayOrderResponseDto
import aston.lab.loandealserver.service.PayOrderService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class PayOrderController(private val payOrderService: PayOrderService) : PayOrderApi {

    override fun getPayOrderByLoanId(
        dealId: @NotNull @Valid UUID
    ): ResponseEntity<PayOrderResponseDto> {
        return payOrderService.getPayOrderByLoanDealId(dealId).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }
}
