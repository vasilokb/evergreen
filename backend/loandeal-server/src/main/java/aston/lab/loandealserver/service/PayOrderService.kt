package aston.lab.loandealserver.service

import aston.lab.loandealserver.dto.PayOrderResponseDto
import java.util.UUID

interface PayOrderService {

    fun getPayOrderByLoanDealId(dealId: UUID): PayOrderResponseDto
}
