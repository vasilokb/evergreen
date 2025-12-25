package aston.lab.notificationsserver.data.model

import jakarta.persistence.*
import java.util.*
import org.hibernate.annotations.UuidGenerator

@Entity
@Table(name = "log")
data class Log(

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id")
    val id: UUID,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id")
    var notification: Notification,

    @Column(name = "log_title", nullable = false)
    var title: String,

    @Column(name = "log_message", nullable = false)
    var message: String,

    @Column(name = "error_message")
    var errorMessage: String? = null,

    @Column(name = "attempt_count", nullable = false)
    var attempts: Int,
)
