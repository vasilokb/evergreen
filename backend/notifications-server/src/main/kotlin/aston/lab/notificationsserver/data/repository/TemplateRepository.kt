package aston.lab.notificationsserver.data.repository

import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.TemplateName
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface TemplateRepository : JpaRepository<Template, UUID> {

    fun findTemplateByTemplateName(templateName: TemplateName): Optional<Template>
}