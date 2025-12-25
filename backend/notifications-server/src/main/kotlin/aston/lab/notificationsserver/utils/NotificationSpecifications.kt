package aston.lab.notificationsserver.utils

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.dto.request.NotificationFilterParams
import java.time.LocalDate
import org.springframework.data.jpa.domain.Specification
import java.time.LocalDateTime
import java.time.LocalTime

class NotificationSpecifications {

    companion object {

        fun getSpecifications(filters: NotificationFilterParams): Specification<Notification> {

            return Specification.where<Notification>(null)
                .and(filters.dataCreate?.let { hasDateCreate(it) })
                .and(filters.email?.let { hasEmail(it) })
                .and(filters.templateName?.let { hasTemplateName(it) })
                .and(filters.status?.let { hasStatus(it) })
                .and(filters.dataSent?.let { hasDateSent(it) })

        }

        private fun hasTemplateName(templateName: String?): Specification<Notification> {
            return Specification { root, _, cb ->
                val template = root.get<String>("template")
                cb.equal(template.get<String>("templateName"), templateName)
            }

        }

        private fun hasStatus(status: String?): Specification<Notification> {
            return Specification { root, _, cb ->
                cb.equal(root.get<String>("status"), status)
            }

        }

        private fun hasDateSent(dateSent: LocalDate): Specification<Notification> {
            return Specification { root, _, cb ->
                val startOfDay = dateSent.atStartOfDay()
                val endOfDay = dateSent.atTime(LocalTime.MAX)
                cb.between(root.get<LocalDateTime>("sentTime"), startOfDay, endOfDay)
            }

        }

        private fun hasDateCreate(dateCreated: LocalDate): Specification<Notification> {
            return Specification { root, _, cb ->
                val startOfDay = dateCreated.atStartOfDay()
                val endOfDay = dateCreated.atTime(LocalTime.MAX)
                cb.between(root.get<LocalDateTime>("createTime"), startOfDay, endOfDay)
            }

        }

        private fun hasEmail(email: String?): Specification<Notification> {
            return Specification { root, _, cb ->
                cb.equal(root.get<String>("recipient"), email)
            }

        }
    }
}
