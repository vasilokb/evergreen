package aston.lab.notificationsserver.data.model

import aston.lab.notificationsserver.data.model.converter.ChannelConverter
import aston.lab.notificationsserver.data.model.converter.ServiceSourceConverter
import aston.lab.notificationsserver.data.model.converter.StatusConverter
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.data.model.enums.Status
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Convert
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.NamedAttributeNode
import jakarta.persistence.NamedEntityGraph
import jakarta.persistence.NamedSubgraph
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.validation.constraints.Size
import java.time.LocalDateTime
import java.util.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "notification")
@NamedEntityGraph(
    name = "Notification.template",
    attributeNodes = [NamedAttributeNode(value = "template", subgraph = "template.templateName")],
    subgraphs = [NamedSubgraph(
        name = "template.templateName",
        attributeNodes = [NamedAttributeNode(value = "templateName")]
    )]
)
data class Notification(

    @Id
    @Column(name = "id")
    val id: UUID,

    @Convert(converter = StatusConverter::class)
    @Column(name = "status", nullable = false)
    var status: Status,

    @Convert(converter = ChannelConverter::class)
    @Column(name = "channel", nullable = false)
    var channel: Channel,

    @Column(name = "data_time_sent")
    var sentTime: LocalDateTime? = null,

    @Column(name = "data_time_create", nullable = false)
    var createTime: LocalDateTime,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    var template: Template,

    @Column(name = "recipient", nullable = false)
    var recipient: @Size(max = 50) String,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Convert(converter = ServiceSourceConverter::class)
    @Column(name = "service_source", nullable = false)
    var serviceSource: ServiceSource,

    @Column(name = "kafka_body", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    var kafkaBody: String,

    @OneToMany(
        mappedBy = "notification",
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    var logs: MutableList<Log>? = mutableListOf(),
)
