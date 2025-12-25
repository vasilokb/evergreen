package aston.lab.bkiserver.util

import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.*
import javax.xml.datatype.DatatypeConstants
import javax.xml.datatype.DatatypeFactory
import javax.xml.datatype.XMLGregorianCalendar

@Component
class Converter(private val datatypeFactory: DatatypeFactory) {

    fun toXmlDate(date: LocalDate): XMLGregorianCalendar {
        return datatypeFactory.newXMLGregorianCalendarDate(
            date.year,
            date.monthValue,
            date.dayOfMonth,
            DatatypeConstants.FIELD_UNDEFINED
        )
    }

    fun toXmlDateTime(dateTime: LocalDateTime): XMLGregorianCalendar {
        val calendar = GregorianCalendar.from(dateTime.atOffset(ZoneOffset.UTC).toZonedDateTime())

        val datatypeFactory = DatatypeFactory.newInstance()
        return datatypeFactory.newXMLGregorianCalendar(calendar)
    }

}