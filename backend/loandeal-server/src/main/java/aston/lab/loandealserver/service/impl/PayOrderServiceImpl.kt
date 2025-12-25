package aston.lab.loandealserver.service.impl

import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.dto.PayOrderResponseDto
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.service.PayOrderService
import aston.lab.loandealserver.service.mapper.PayOrderDtoMapper
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class PayOrderServiceImpl(
    private val loanDealRepository: LoanDealRepository,
    private val payOrderDtoMapper: PayOrderDtoMapper
) : PayOrderService {

    override fun getPayOrderByLoanDealId(dealId: UUID): PayOrderResponseDto {
        return loanDealRepository
            .findWithCurAccAndDealRequestByDealId(dealId)
            .orElseThrow {
                throw LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
            }
            .let { loanDeal -> payOrderDtoMapper.toDto(loanDeal) }
    }
}
