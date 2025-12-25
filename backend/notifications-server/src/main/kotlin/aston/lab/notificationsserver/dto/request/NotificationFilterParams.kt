package aston.lab.notificationsserver.dto.request

import java.time.LocalDate
import org.springframework.format.annotation.DateTimeFormat

data class NotificationFilterParams(

    val templateName: String? = null,

    val status: String? = null,

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val dataSent: LocalDate? = null,

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    val dataCreate: LocalDate? = null,

    val email: String? = null
)
