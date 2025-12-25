package aston.lab.gatewayserver.security.data.model

import java.time.LocalDateTime
import java.util.UUID
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table

@Table(RevokedToken.TABLE_NAME)
data class RevokedToken(

    @Id
    @Column(ID_COLUMN_NAME)
    val id: UUID? = null,

    @Column(JTI_COLUMN_NAME)
    val jti: UUID,

    @Column(EXPIRED_AT_COLUMN_NAME)
    val expiredAt: LocalDateTime
) {

    companion object {
        const val TABLE_NAME = "revoked_token"
        const val ID_COLUMN_NAME = "id"
        const val JTI_COLUMN_NAME = "jti"
        const val EXPIRED_AT_COLUMN_NAME = "expired_at"
    }
}
