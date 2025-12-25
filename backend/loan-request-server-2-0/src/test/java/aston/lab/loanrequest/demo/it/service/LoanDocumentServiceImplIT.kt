package aston.lab.loanrequest.demo.it.service

import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.service.LoanDocumentService
import aston.lab.loanrequest.demo.util.TestFixtures
import jakarta.persistence.EntityNotFoundException
import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.springframework.transaction.annotation.Transactional
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.test.Test

class LoanDocumentServiceImplIT(
    private var loanDocumentService: LoanDocumentService,
    private var loanRequestRepository: LoanRequestRepository,
) : AbstractIntegrationTest() {

    @Nested
    @DisplayName("Интеграционные тесты сервиса для EP 4.5 Просмотр документов по заявке на кредит ЮЛ")
    inner class GetDocument {
        private val loanRequest = TestFixtures.loanRequest().apply { requestId = null }
        private lateinit var requestId: UUID

        @BeforeEach
        fun init() {
            loanRequestRepository.deleteAll()
            val savedRequest = loanRequestRepository.save(loanRequest)
            requestId = savedRequest.requestId!!
        }

        @Test
        @Transactional
        @DisplayName("Успешное получение документа")
        fun getDocument_Success() {
            val response = loanDocumentService.getDocument(requestId)

            assertThat(response)
                .isNotNull
                .isNotEmpty

            val document = Loader.loadPDF(response)
            val pdfText = PDFTextStripper().getText(document)
            document.close()

            assertThat(pdfText)
                .contains("Заявка на рассмотрение лимита финансирования")
                .contains(loanRequest.nameClient)
                .contains(loanRequest.formOwnership.description)
                .contains(loanRequest.innClient)
                .contains(loanRequest.ogrnClient)
                .contains(loanRequest.okvedClient)
                .contains(loanRequest.purpose.description)
                .contains("${loanRequest.amount} рублей")
                .contains("${loanRequest.termMonths} месяцев")
                .contains(loanRequest.createDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))

            val pdfHeader = String(response.copyOfRange(0, 4))
            assertThat(pdfHeader).isEqualTo("%PDF")
        }

        @Test
        @DisplayName("Попытка получения документа для несуществующей заявки")
        fun getDocument_NotFound() {
            val nonExistentId = UUID.randomUUID()

            assertThatThrownBy {
                loanDocumentService.getDocument(nonExistentId)
            }
                .isInstanceOf(EntityNotFoundException::class.java)
        }

    }

}
