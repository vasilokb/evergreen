package aston.lab.bkiserver.mapper

import aston.lab.bkiserver.data.model.CreditRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRatingResponse
import aston.lab.bkiserver.generated.calccreditrating.CreditRatingType
import aston.lab.bkiserver.util.Converter
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class CreditRatingMapper(
    val converter: Converter
) {

    fun toCalcCreditRatingResponse(entity: CreditRating): CalcCreditRatingResponse {
        return CalcCreditRatingResponse().apply {
            score = toCalcCreditRating(entity)
            requestDate = converter.toXmlDateTime(LocalDateTime.now())
            clientID = entity.clientId?.id.toString()
        }
    }

    fun toCalcCreditRating(entity: CreditRating): CalcCreditRatingResponse.Score {
        return CalcCreditRatingResponse.Score().apply {
            letter = CreditRatingType.valueOf(entity.scoreLetter.toString())
            reason = entity.scoreReason
            description = entity.scoreDescription
        }
    }

}