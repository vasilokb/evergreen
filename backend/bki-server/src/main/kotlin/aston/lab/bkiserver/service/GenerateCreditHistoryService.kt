package aston.lab.bkiserver.service

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.data.model.OverdueStatus
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistory
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse.ActiveCredits
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse.ClosedCredits
import aston.lab.bkiserver.mapper.ClientMapper
import aston.lab.bkiserver.mapper.CreditMapper
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.stream.IntStream
import kotlin.random.Random

@Service
class GenerateCreditHistoryService(
    private val mongoTemplate: MongoTemplate,
    private val creditMapper: CreditMapper,
    private val clientMapper: ClientMapper
) {

    companion object {
        const val TEN_YEARS = 365L * 10
        val termList = listOf<Int>(6, 12, 24, 36, 48, 60)
        val businessTypeToRange = mapOf<String, Pair<Long, Long>>(
            "Малый бизнес" to Pair(10_000, 5_000_000),
            "Средний бизнес" to Pair(10_000, 5_000_000),
            "Крупный бизнес" to Pair(100_000, 50_000_000)
        )
    }

    val random = Random.Default

    fun generateCreditHistory(request: GenerateCreditHistory): GenerateCreditHistoryResponse {
        val inn = request.inn

        if (clientExists(inn)) return existingDataResponse(inn)

        val activeCredits = ActiveCredits()
        val closedCredits = ClosedCredits()

        val client = saveNewClient(request)
        val responseClient = clientMapper.toGenerateResponseClient(client)

        val amountRange = businessTypeToRange[request.businessType]!!

        IntStream.range(0, 3).forEach { slot ->
            val credit = generateCredit(slot, amountRange)
            credit.clientId = inn
            mongoTemplate.save(credit)

            if (credit.isClosed) {
                closedCredits.credit.add(creditMapper.toGenerateResponseClosedCredit(credit))
            } else {
                activeCredits.credit.add(creditMapper.toGenerateResponseActiveCredit(credit))
            }
        }

        return GenerateCreditHistoryResponse().apply {
            this.client = responseClient
            this.activeCredits = activeCredits
            this.closedCredits = closedCredits
        }
    }

    private fun generateCredit(slot: Int, amountRange: Pair<Long, Long>): Credit {
        val daysFromStart = random.nextLong(TEN_YEARS)
        val startDate = LocalDate.now().minusDays(daysFromStart)

        val totalAmount = random.nextLong(amountRange.first, amountRange.second)
        val paymentsPlanned = termList[random.nextInt(termList.size)]

        var closed = false
        val chanceOfClosed = if (slot == 0) 0.7 else if (slot == 1) 0.35 else 0.185
        if (random.nextDouble() < chanceOfClosed) closed = true

        val credit = Credit(
            totalAmount = totalAmount,
            startDate = startDate,
            paymentsPlanned = paymentsPlanned,
            isClosed = closed
        )
        applyCreditAttributes(credit)

        return credit
    }

    private fun saveNewClient(request: GenerateCreditHistory): Client {
        val client = Client(
            organization = request.organizationName,
            INN = request.inn
        )
        return mongoTemplate.save(client)
    }

    private fun applyCreditAttributes(credit: Credit) {
        if (credit.isClosed) {
            credit.apply {
                paymentsMade = paymentsPlanned
                paidAmount = totalAmount
                closeDate = startDate?.plusMonths(paymentsPlanned.toLong())
            }
        } else {
            credit.apply {
                paymentsMade = random.nextInt(paymentsPlanned)
                paidAmount = totalAmount / paymentsPlanned * paymentsMade
                amountRemaining = totalAmount - paidAmount
            }
        }

        if (random.nextDouble() < 0.12) {
            if (random.nextDouble() < 0.7) {
                val level = random.nextInt(1, 4)
                credit.apply {
                    overdueStatus = OverdueStatus.entries.toTypedArray()[level]
                    overdueDays = level * 2 - random.nextInt(1)
                }
            } else {
                credit.apply {
                    overdueStatus = OverdueStatus.BLOCKING
                    overdueDays = random.nextInt(7, 20)
                }
            }
        }
    }

    private fun clientExists(inn: String): Boolean {
        val query = Query().addCriteria(Criteria.where("INN").`is`(inn))
        return mongoTemplate.exists(query, Client::class.java)
    }

    private fun existingDataResponse(inn: String): GenerateCreditHistoryResponse {
        val clientQuery = Query().addCriteria(Criteria.where("INN").`is`(inn))
        val existingClient = mongoTemplate.findOne<Client>(clientQuery, Client::class.java)!!

        val activeCredits = ActiveCredits()
        val closedCredits = ClosedCredits()

        val creditQuery = Query().addCriteria(Criteria.where("INN").`is`(existingClient.INN))
        val credits = mongoTemplate.find(creditQuery, Credit::class.java)
        credits.forEach { credit ->
            if (credit.isClosed) closedCredits.credit.add(creditMapper.toGenerateResponseClosedCredit(credit))
            else activeCredits.credit.add(creditMapper.toGenerateResponseActiveCredit(credit))
        }

        return GenerateCreditHistoryResponse().apply {
            this.client = clientMapper.toGenerateResponseClient(existingClient)
            this.activeCredits = activeCredits
            this.closedCredits = closedCredits
        }
    }

}