package aston.lab.bkiserver.data.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDate

@Document("clients")
data class Client(

    @Id val id: ObjectId? = null,

    var organization: String,

    val legalAddress: String? = null,

    var OGRN: String? = null,

    var INN: String,

    var director: String? = null,

    var contact: String? = null,

    var requestDate: LocalDate = LocalDate.now()

)
