package aston.lab.loandealserver.data.repository

import aston.lab.loandealserver.data.model.DocumentTemplate
import java.util.Optional
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface DocumentTemplatesRepository :
    JpaRepository<DocumentTemplate, UUID>, JpaSpecificationExecutor<DocumentTemplate> {
    fun getDocumentTemplateById(documentId: UUID): Optional<DocumentTemplate>
}
