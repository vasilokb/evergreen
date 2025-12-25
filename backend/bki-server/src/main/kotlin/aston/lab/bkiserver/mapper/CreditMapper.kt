package aston.lab.bkiserver.mapper

import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse.ActiveCredits
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse.ClosedCredits
import aston.lab.bkiserver.util.Converter
import org.springframework.stereotype.Component

@Component
class CreditMapper(private val converter: Converter) {

    fun toGenerateResponseClosedCredit(credit: Credit): ClosedCredits.Credit {
        return ClosedCredits.Credit().apply {
            amountRemaining = credit.amountRemaining.toBigInteger()
            startDate = converter.toXmlDate(credit.startDate!!)
            closeDate = converter.toXmlDate(credit.closeDate!!)
            totalAmount = credit.totalAmount.toBigInteger()
            paidAmount = credit.paidAmount.toBigInteger()
            overdue = ClosedCredits.Credit.Overdue().apply {
                overdueDays = credit.overdueDays.toBigInteger()
                overdueStatus = credit.overdueStatus.value
            }
        }
    }

    fun toGenerateResponseActiveCredit(credit: Credit): ActiveCredits.Credit {
        return ActiveCredits.Credit().apply {
            amountRemaining = credit.amountRemaining.toBigInteger()
            startDate = converter.toXmlDate(credit.startDate!!)
            totalAmount = credit.totalAmount.toBigInteger()
            paidAmount = credit.paidAmount.toBigInteger()
            overdue = ActiveCredits.Credit.Overdue()
            overdue.overdueDays = credit.overdueDays.toBigInteger()
            overdue.overdueStatus = credit.overdueStatus.value
            payments = ActiveCredits.Credit.Payments().apply {
                plannedPayments = credit.paymentsPlanned.toBigInteger()
                paymentCount = credit.paymentsMade.toBigInteger()
            }
        }
    }

}