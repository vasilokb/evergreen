package aston.lab.bkiserver.controller

import aston.lab.bkiserver.config.GET_HISTORY_NAMESPACE
import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.generated.getcredithistory.GetCreditHistory
import aston.lab.bkiserver.generated.getcredithistory.GetCreditHistoryResponse
import aston.lab.bkiserver.util.Converter
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Component
import org.springframework.ws.server.endpoint.annotation.Endpoint
import org.springframework.ws.server.endpoint.annotation.PayloadRoot
import org.springframework.ws.server.endpoint.annotation.RequestPayload
import org.springframework.ws.server.endpoint.annotation.ResponsePayload
import java.math.BigInteger
import java.time.LocalDate

@Endpoint
@Component
class CreditHistoryEndpoint(
    val mongoTemplate: MongoTemplate,
    val converter: Converter
) {

    companion object {
        private const val CLIENT_NOT_FOUND_MESSAGE = "Клиент с указанным ИНН не найден в базе данных"
    }

    @PayloadRoot(namespace = GET_HISTORY_NAMESPACE, localPart = "GetCreditHistory")
    @ResponsePayload
    fun getCreditHistory(@RequestPayload request: GetCreditHistory): GetCreditHistoryResponse {
        val inn = request.client.inn
        val client = mongoTemplate.findOne(
            Query(Criteria.where("INN").`is`(inn)),
            Client::class.java
        ) ?: return createClientNotFoundResponse(inn)

        return GetCreditHistoryResponse().apply {
            this.client = createClientResponse(client)
            activeCredits = getActiveCredits(client.INN)
            closedCredits = getClosedCredits(client.INN)
        }
    }

    private fun createClientNotFoundResponse(inn: String): GetCreditHistoryResponse {
        return GetCreditHistoryResponse().apply {
            client = GetCreditHistoryResponse.Client().apply {
                companyName = CLIENT_NOT_FOUND_MESSAGE
                this.inn = inn
                requestDate = converter.toXmlDate(LocalDate.now())
            }
            activeCredits = null
            closedCredits = null
        }
    }

    private fun createClientResponse(client: Client): GetCreditHistoryResponse.Client {
        return GetCreditHistoryResponse.Client().apply {
            companyName = client.organization
            inn = client.INN
            requestDate = converter.toXmlDate(LocalDate.now())
        }
    }

    private fun getActiveCredits(clientId: String): GetCreditHistoryResponse.ActiveCredits? {
        val credits = mongoTemplate.find(
            Query(Criteria.where("clientId").`is`(clientId).and("isClosed").`is`(false)),
            Credit::class.java
        )

        return if (credits.isEmpty()) {
            null
        } else {
            GetCreditHistoryResponse.ActiveCredits().apply {
                credits.forEach { credit ->
                    this.credit.add(GetCreditHistoryResponse.ActiveCredits.Credit().apply {
                        amountRemaining = BigInteger.valueOf(credit.amountRemaining)
                        startDate = converter.toXmlDate(credit.startDate!!)
                        totalAmount = BigInteger.valueOf(credit.totalAmount)
                        paidAmount = BigInteger.valueOf(credit.paidAmount)

                        payments = GetCreditHistoryResponse.ActiveCredits.Credit.Payments().apply {
                            paymentCount = BigInteger.valueOf(credit.paymentsMade.toLong())
                            plannedPayments = BigInteger.valueOf(credit.paymentsPlanned.toLong())
                        }

                        overdue = GetCreditHistoryResponse.ActiveCredits.Credit.Overdue().apply {
                            overdueDays = BigInteger.valueOf(credit.overdueDays.toLong())
                            overdueStatus = credit.overdueStatus.value
                        }
                    })
                }
            }
        }
    }

    private fun getClosedCredits(clientId: String): GetCreditHistoryResponse.ClosedCredits? {
        val credits = mongoTemplate.find(
            Query(Criteria.where("INN").`is`(clientId).and("isClosed").`is`(true)),
            Credit::class.java
        ).filter { it.closeDate != null }

        return if (credits.isEmpty()) {
            null
        } else {
            GetCreditHistoryResponse.ClosedCredits().apply {
                credits.forEach { credit ->
                    this.credit.add(GetCreditHistoryResponse.ClosedCredits.Credit().apply {
                        amountRemaining = BigInteger.valueOf(credit.amountRemaining)
                        startDate = converter.toXmlDate(credit.startDate!!)
                        totalAmount = BigInteger.valueOf(credit.totalAmount)
                        paidAmount = BigInteger.valueOf(credit.paidAmount)

                        overdue = GetCreditHistoryResponse.ClosedCredits.Credit.Overdue().apply {
                            overdueDays = BigInteger.valueOf(credit.overdueDays.toLong())
                            overdueStatus = credit.overdueStatus.value
                        }

                        closeDate = converter.toXmlDate(credit.closeDate!!)
                    })
                }
            }
        }
    }

}