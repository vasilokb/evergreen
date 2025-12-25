package aston.lab.loandealserver.data.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "document_templates")
data class DocumentTemplate(
    @Id @GeneratedValue @Column(name = "id", nullable = false) val id: UUID,
    @Column(name = "code", nullable = false, unique = true) var code: String,
    @Column(name = "name", nullable = false) var name: String,
    @Column(name = "content", nullable = false) var content: String,
    @Column(name = "created_at", nullable = false) var createdAt: OffsetDateTime,
    @Column(name = "updated_at", nullable = false) var updatedAt: OffsetDateTime
)
