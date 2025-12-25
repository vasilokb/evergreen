package aston.lab.loanrequest.demo.util

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*

class TestFixtures {

    companion object {

        fun loanRequest(
            requestId: UUID? = UUID.randomUUID(),
            mainRequestId: Long = 10001L,
            createDate: OffsetDateTime = OffsetDateTime.parse("2025-01-01T10:00:00+03:00"),
            amount: BigDecimal = BigDecimal("10000000"),
            termMonths: Short = 36,
            purpose: LoanPurpose = LoanPurpose(1, "WORKING_CAPITAL", "Пополнение оборотных средств"),
            managerId: UUID = UUID.randomUUID(),
            closeDate: OffsetDateTime? = OffsetDateTime.parse("2025-12-31T23:59:59+03:00"),
            status: LoanStatus = LoanStatus(1, Status.APPROVED.name, Status.APPROVED.description),
            pledge: LoanPledge = LoanPledge(2, "GUARANTEE_OF_THIRD_PARTIES", "Поручительство третьих лиц"),
            comment: String? = "Кредит для расширения бизнеса",
            clientId: UUID = UUID.randomUUID(),
            nameClient: String = "ООО Ромашка",
            formOwnership: FormOwnership = FormOwnership.OOO,
            innClient: String = "7701234567",
            ogrnClient: String = "1027700132195",
            okvedClient: String = "62.01"
        ): LoanRequest {
            return LoanRequest(
                requestId = requestId,
                mainRequestId = mainRequestId,
                createDate = createDate,
                amount = amount,
                termMonths = termMonths,
                purpose = purpose,
                managerId = managerId,
                closeDate = closeDate,
                status = status,
                pledge = pledge,
                comment = comment,
                clientId = clientId,
                nameClient = nameClient,
                formOwnership = formOwnership,
                innClient = innClient,
                ogrnClient = ogrnClient,
                okvedClient = okvedClient
            )
        }
    }
}