package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.repository.TemplateRepository
import aston.lab.notificationsserver.exception.TemplateNotFoundException
import aston.lab.notificationsserver.service.TemplateService
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

@Service
class TemplateServiceImpl(private val templateRepository: TemplateRepository) : TemplateService {

    @Cacheable("templateByName")
    override fun getTemplateByTemplateName(templateName: TemplateName): Template {
        return templateRepository.findTemplateByTemplateName(templateName)
            .orElseThrow { TemplateNotFoundException("Не удалось найти шаблон с названием - ${templateName.name}") }
    }
}