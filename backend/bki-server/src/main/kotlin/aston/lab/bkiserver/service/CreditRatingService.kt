package aston.lab.bkiserver.service

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.CreditRating
import aston.lab.bkiserver.data.model.ScoreRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRatingResponse
import aston.lab.bkiserver.mapper.CreditRatingMapper
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.findOne
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class CreditRatingService(
    val mongoTemplate: MongoTemplate,
    val creditRatingMapper: CreditRatingMapper
) {

    fun calcCreditRating(request: CalcCreditRating): CalcCreditRatingResponse {
        val randomScoreRating: ScoreRating = ScoreRating.entries.random()
        val client = mongoTemplate.findOne<Client>(
            Query.query(
                Criteria.where("INN")
                    .`is`(request.inn).and("OGRN").`is`(request.ogrn).and("organization")
                    .`is`(request.organizationName)
            )
        )

        if (client == null) {
            return createClientResponse()
        }

        val creditRating: CreditRating = CreditRating().apply {
            requestDate = LocalDate.now()
            clientId = client
            scoreReason = randomScoreRating.reason
            scoreDescription = randomScoreRating.description
            scoreLetter = randomScoreRating.letter
        }

        mongoTemplate.save<CreditRating>(creditRating)

        return creditRatingMapper.toCalcCreditRatingResponse(creditRating)
    }

    fun createClientResponse(): CalcCreditRatingResponse {
        return CalcCreditRatingResponse().apply {
            clientID = "Клиента с такими параметрами не найден"
        }
    }

}