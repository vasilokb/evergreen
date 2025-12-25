package aston.lab.notificationsserver.service

import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.TemplateName

interface TemplateService {

    fun getTemplateByTemplateName(templateName: TemplateName): Template
}