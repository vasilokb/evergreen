package aston.lab.bkiserver.data.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDate

@Document("credits")
data class Credit(

    @Id
    var id: ObjectId? = null,

    @Field("INN")
    var clientId: String? = null,

    @Field("is.closed")
    var isClosed: Boolean = false,

    @Field("amount.remaining")
    var amountRemaining: Long = 0,

    @Field("start.date")
    var startDate: LocalDate? = null,

    @Field("close.date")
    var closeDate: LocalDate? = null,

    @Field("total.amount")
    var totalAmount: Long = 0,

    @Field("paid.amount")
    var paidAmount: Long = 0,

    @Field("payments.paymentsMade")
    var paymentsMade: Int = 0,

    @Field("payments.paymentsPlanned")
    var paymentsPlanned: Int = 0,

    @Field("overdue.days")
    var overdueDays: Int = 0,

    @Field("overdue.status")
    var overdueStatus: OverdueStatus = OverdueStatus.NONE,

)