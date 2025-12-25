package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.repository.TemplateRepository
import aston.lab.notificationsserver.exception.TemplateNotFoundException
import io.mockk.every
import io.mockk.mockk
import java.util.*
import kotlin.test.assertSame
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class TemplateServiceImplTest {

    private val templateRepository = mockk<TemplateRepository>()

    private val template = Template(
        templateName = TemplateName.LOAN_REQUEST_STATUS_CHANGED,
        templateDescription = "Test Template",
        title = "Test title",
        content = "Test content",
    )

    @Nested
    @DisplayName("Тесты метода получения шаблона по имени getTemplateByTemplateName")
    inner class GetTemplateByTemplateName {

        @Test
        @DisplayName("Успешное получение шаблона")
        fun getTemplateByTemplateName_success() {
            every { templateRepository.findTemplateByTemplateName(TemplateName.LOAN_REQUEST_STATUS_CHANGED) } returns Optional.of(
                template
            )
            val service = TemplateServiceImpl(templateRepository)
            val result = service.getTemplateByTemplateName(TemplateName.LOAN_REQUEST_STATUS_CHANGED)
            assertSame(template, result)
        }

        @Test
        @DisplayName("Шаблон не найден - TemplateNotFoundException")
        fun getTemplateByTemplateName_notFound() {
            every { templateRepository.findTemplateByTemplateName(TemplateName.LOAN_REQUEST_STATUS_CHANGED) } returns Optional.empty()
            val service = TemplateServiceImpl(templateRepository)
            assertThrows<TemplateNotFoundException> { service.getTemplateByTemplateName(TemplateName.LOAN_REQUEST_STATUS_CHANGED) }
        }
    }
}