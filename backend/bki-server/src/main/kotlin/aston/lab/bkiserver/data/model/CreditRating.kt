package aston.lab.bkiserver.data.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDate

@Document("creditRating")
data class CreditRating(

    @Id
    var id: ObjectId? = null,

    @Field("clientId")
    var clientId: Client? = null,

    @Field("requestDate")
    var requestDate: LocalDate? = null,

    @Field("score.letter")
    var scoreLetter: String? = null,

    @Field("score.description")
    var scoreDescription: String? = null,

    @Field("score.reason")
    var scoreReason: String? = null,

    )