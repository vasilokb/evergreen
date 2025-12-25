package aston.lab.loandealserver.service

import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.dto.PayOrderResponseDto
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.service.impl.PayOrderServiceImpl
import aston.lab.loandealserver.service.mapper.LoanDealDtoMapper
import aston.lab.loandealserver.service.mapper.PayOrderDtoMapper
import java.time.OffsetDateTime
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class PayOrderServiceImplTest {

    @Mock private lateinit var loanDealRepositoryMock: LoanDealRepository

    @Mock private lateinit var loanDealDtoMapperMock: LoanDealDtoMapper

    @Mock private lateinit var payOrderDtoMapperMock: PayOrderDtoMapper

    @InjectMocks private lateinit var payOrderService: PayOrderServiceImpl

    private val REQUEST_ID = UUID.randomUUID()

    private val LOAN_DEAL_REQUEST =
        LoanDeal(
            dealId = REQUEST_ID,
            creditNumber = "LOAN-12345",
            createDate = OffsetDateTime.now(),
            closeDate = OffsetDateTime.now().plusDays(30),
            termTranche = 6,
            repayTranche = "Аннуитетный платеж",
            status = Status.UNDER_APPROVAL,
            managerId = UUID.randomUUID(),
            agreement = true,
            agreementStatus = AgreementStatus.NOT_AGREED,
            comment = "Кредит на развитие бизнеса",
            curAccountId = UUID.randomUUID()
        )

    @Nested
    @DisplayName("Тестирование автозаполнения полей платежного ордера")
    inner class GetPayOrderByLoanDealId {

        val payOrderResponseDto =
            PayOrderResponseDto()
                .bankName("ПАО EverGreen")
                .bik("044525225")
                .kpp("773601001")
                .purpose("Пополнение оборотных средств")
                .takenAmount(5000000.0)
                .curAccId("12345678901234567890")
                .nameClient("ООО Ромашка")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .formOwnership("Общество с ограниченной ответственностью")
                .okvedClient("62.01")

        @Test
        @DisplayName("Успешное заполнение полей")
        fun autofillRequest_should_return_PayOrderDto_when_deal_exist() {

            whenever(loanDealRepositoryMock.findWithCurAccAndDealRequestByDealId(REQUEST_ID))
                .thenReturn(Optional.of(LOAN_DEAL_REQUEST))
            whenever(payOrderDtoMapperMock.toDto(LOAN_DEAL_REQUEST)).thenReturn(payOrderResponseDto)

            val result = payOrderService.getPayOrderByLoanDealId(REQUEST_ID)

            assertEquals(payOrderResponseDto, result)
            verify(loanDealRepositoryMock).findWithCurAccAndDealRequestByDealId(any<UUID>())
            verify(payOrderDtoMapperMock).toDto(any<LoanDeal>())
        }

        @Test
        @DisplayName("Несуществующая сделка должна выбрасывать исключение")
        fun autofillRequest_should_throw_LoanDealNotFoundException_when_deal_not_found() {

            whenever(loanDealRepositoryMock.findWithCurAccAndDealRequestByDealId(REQUEST_ID))
                .thenReturn(Optional.empty())

            assertThrows<LoanDealNotFoundException> {
                payOrderService.getPayOrderByLoanDealId(REQUEST_ID)
            }
            verify(loanDealRepositoryMock).findWithCurAccAndDealRequestByDealId(any<UUID>())
            verifyNoMoreInteractions(loanDealDtoMapperMock)
        }
    }
}
