package aston.lab.loanrequest.demo.controller

import jakarta.persistence.EntityNotFoundException
import java.util.UUID
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.mockito.Mockito.doThrow
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.client.HttpServerErrorException.InternalServerError

class LoanDocumentControllerTest: AbstractMvcTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    companion object {
        private val REQUEST_ID = UUID.randomUUID()
        private val MOCK_PDF_CONTENT = "loan_request_$REQUEST_ID.pdf".toByteArray()
        private const val LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL = "/api/v1.0/loanrequest-service/documents/download"
        private const val QUERY_PARAMETER = "requestId"

    }

    @Nested
    @DisplayName("Тесты для метода getDocument")
    inner class GetDocument {
        private val requestId = UUID.randomUUID()
        private val url = "/api/v1.0/loanrequest-service/documents/{requestId}"
        val pdfByteArray: ByteArray = "PDF report content".toByteArray()

        @Test
        @DisplayName("Успешное получение документов - 200 Ok")
        fun testGetDocument_200_ok() {
            whenever(loanDocumentService.getDocument(requestId)).thenReturn(pdfByteArray)

            mvc.perform(
                get(url, requestId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andExpect(header().string("Content-Disposition", "inline; filename=request_documents.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdfByteArray))
        }

        @Test
        @DisplayName("Ошибка при отправке невалидного UUID - 400 BadRequest")
        fun testGetDocument_400_BadRequest() {
            mvc.perform(
                get(url, "invalid-UUID")
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isBadRequest)

            verify(loanDocumentService, never()).getDocument(any())
        }

        @Test
        @DisplayName("Данные не найдены - 404 NotFound")
        fun testGetDocument_404_NotFound() {
            doThrow(EntityNotFoundException::class.java).`when`(loanDocumentService).getDocument(any())

            mvc.perform(
                get(url, requestId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isNotFound)

            verify(loanDocumentService).getDocument(requestId)
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера - 500 InternalServerError")
        fun testGetDocument_500_InternalServerError() {
            doThrow(InternalServerError::class.java).`when`(loanDocumentService).getDocument(any())

            mvc.perform(
                get(url, requestId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isInternalServerError)

            verify(loanDocumentService, times(1)).getDocument(any())
        }
    }

    @Nested
    @DisplayName("Тесты для метода downloadDocument")
    inner class DownloadDocument {

        @Test
        @DisplayName("Отсутствует параметр requestId")
        fun returnsBadRequest_whenMissingRequestIdParam() {
            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL))
                .andExpect(status().isBadRequest)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Некорректный запрос. Проверьте параметры."))
        }

        @Test
        @DisplayName("Невалидный UUID")
        fun returnsBadRequest_whenInvalidUuidFormat() {
            mockMvc.perform(
                get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                    .param(QUERY_PARAMETER, "invalid")
            )
                .andExpect(status().isBadRequest)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        @DisplayName("Документ не найден")
        fun returnsNotFound_whenDocumentNotFound() {
            `when`(loanRequestService.downloadPdfFile(REQUEST_ID))
                .thenThrow(EntityNotFoundException("Документ не найден."))

            mockMvc.perform(
                get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                    .param(QUERY_PARAMETER, REQUEST_ID.toString())
            )
                .andExpect(status().isNotFound)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Сервер не может найти данные согласно запросу."))

            verify(loanRequestService).downloadPdfFile(REQUEST_ID)
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера MS LoanRequest Server")
        fun returnsInternalServerError_whenValidRequest() {
            `when`(loanRequestService.downloadPdfFile(REQUEST_ID))
                .thenThrow(RuntimeException("Ошибка сервера. Повторите попытку запроса позже."))

            mockMvc.perform(
                get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                    .param(QUERY_PARAMETER, REQUEST_ID.toString())
            )
                .andExpect(status().isInternalServerError)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Ошибка сервера. Повторите попытку запроса позже."))

            verify(loanRequestService, times(1))
                .downloadPdfFile(REQUEST_ID)
        }

        @Test
        @DisplayName("Успешное получение PDF")
        fun returnPdfDocument_whenValidRequest() {
            `when`(loanRequestService.downloadPdfFile(REQUEST_ID))
                .thenReturn(MOCK_PDF_CONTENT)

            mockMvc.perform(
                get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                    .param(QUERY_PARAMETER, REQUEST_ID.toString())
            )
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(
                    header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"document-$REQUEST_ID.pdf\""
                    )
                )
                .andExpect(content().bytes(MOCK_PDF_CONTENT))

            verify(loanRequestService, times(1)).downloadPdfFile(REQUEST_ID)
        }

    }

}
