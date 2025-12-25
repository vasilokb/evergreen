package aston.lab.notificationsserver.data.repository

import aston.lab.notificationsserver.data.model.Notification
import java.time.LocalDateTime
import java.util.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface NotificationsRepository : JpaRepository<Notification, UUID>, JpaSpecificationExecutor<Notification> {

    @EntityGraph(
        value = "Notification.template",
        type = EntityGraph.EntityGraphType.FETCH
    )
    override fun findAll(spec: Specification<Notification>?, pageable: Pageable): Page<Notification>

    @Modifying
    @Query(
        """
        INSERT INTO notification 
        (id, channel, data_time_create, kafka_body, phone_number, recipient, 
        service_source, status, template_id) 
        VALUES (:id, :channel, :createTime, CAST(:kafkaBody AS jsonb), :phoneNumber, :recipient, 
                :serviceSource, :status, :templateId)
        ON CONFLICT (id) DO NOTHING
    """, nativeQuery = true
    )
    fun insertNotification(
        @Param("id") id: UUID,
        @Param("channel") channel: String,
        @Param("createTime") createTime: LocalDateTime,
        @Param("kafkaBody") kafkaBody: String,
        @Param("phoneNumber") phoneNumber: String,
        @Param("recipient") recipient: String,
        @Param("serviceSource") serviceSource: String,
        @Param("status") status: String,
        @Param("templateId") templateId: UUID
    )

}

