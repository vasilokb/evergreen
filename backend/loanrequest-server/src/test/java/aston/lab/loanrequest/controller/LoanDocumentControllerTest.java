package aston.lab.loanrequest.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.exception.DocumentNotFoundException;
import aston.lab.loanrequest.exception.FeignServerException;
import aston.lab.loanrequest.service.LoanRequestService;
import aston.lab.loanrequest.service.PdfGeneratorService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = LoanDocumentController.class)
public class LoanDocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanRequestService loanRequestService;

    @MockitoBean
    private PdfGeneratorService<LoanRequest> pdfGeneratorService;

    private static final UUID REQUEST_ID = UUID.randomUUID();

    @Nested
    @DisplayName("Тесты для метода downloadDocument")
    class DownloadDocument {

        static final byte[] MOCK_PDF_CONTENT =
                String.format("loan_request_%s.pdf", REQUEST_ID).getBytes();
        static final String LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL =
                "/api/v1.0/loanrequest-service/documents/download";
        static final String QUERY_PARAMETER = "requestId";

        @Test
        @DisplayName("Отсутствует параметр requestId")
        void returnsBadRequest_whenMissingRequestIdParam() throws Exception {
            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Невалидный UUID")
        void returnsBadRequest_whenInvalidUuidFormat() throws Exception {
            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                            .param(QUERY_PARAMETER, "invalid"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Документ не найден")
        void returnsNotFound_whenDocumentNotFound() throws Exception {
            doThrow(new NoSuchElementException("Документ не найден."))
                    .when(loanRequestService)
                    .findLoanRequest(any(UUID.class));

            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                            .param(QUERY_PARAMETER, REQUEST_ID.toString()))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу."));

            verify(loanRequestService, times(1)).findLoanRequest(any(UUID.class));
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера MS LoanRequest Server")
        void returnsInternalServerError_whenValidRequest() throws Exception {
            doThrow(new FeignServerException("Внутренняя ошибка сервера"))
                    .when(loanRequestService)
                    .findLoanRequest(any(UUID.class));

            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                            .param(QUERY_PARAMETER, REQUEST_ID.toString()))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Внутренняя ошибка сервера"));

            verify(loanRequestService, times(1)).findLoanRequest(any(UUID.class));
        }

        @Test
        @DisplayName("Успешное получение PDF")
        void returnPdfDocument_whenValidRequest() throws Exception {
            LoanRequest loanRequest = new LoanRequest();

            doReturn(loanRequest).when(loanRequestService).findLoanRequest(REQUEST_ID);
            doReturn(MOCK_PDF_CONTENT).when(pdfGeneratorService).generatePdf(loanRequest);

            mockMvc.perform(get(LOAN_REQUEST_DOCUMENTS_DOWNLOAD_URL)
                            .param(QUERY_PARAMETER, REQUEST_ID.toString()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andExpect(header().string(
                                    HttpHeaders.CONTENT_DISPOSITION,
                                    containsString("loan_request_" + REQUEST_ID + ".pdf")))
                    .andExpect(content().bytes(MOCK_PDF_CONTENT));

            verify(loanRequestService, times(1)).findLoanRequest(any(UUID.class));
            verify(pdfGeneratorService, times(1)).generatePdf(loanRequest);
        }
    }

    @Nested
    @DisplayName("Тесты для метода getDocument")
    class GetDocument {

        @Test
        @DisplayName("Получение документов")
        void viewingDocumentsOk() throws Exception {
            byte[] pdfContent = ("Очень важный документ из базы для заявки " + REQUEST_ID)
                    .getBytes(StandardCharsets.UTF_8);
            when(loanRequestService.getDocument(REQUEST_ID)).thenReturn(pdfContent);
            mockMvc.perform(get("/api/v1.0/loanrequest-service/documents/{requestId}", REQUEST_ID))
                    .andExpect(status().isOk())
                    .andExpect(header().string(
                                    HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE))
                    .andExpect(header().string(
                                    HttpHeaders.CONTENT_DISPOSITION,
                                    "inline; filename=request_documents.pdf"))
                    .andExpect(content().bytes(pdfContent));
        }

        @Test
        @DisplayName("Получение документов с не uuid")
        void viewingDocumentsBadRequest() throws Exception {
            mockMvc.perform(get("/api/v1.0/loanrequest-service/documents/{requestId}", "!"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType("application/json"))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Не найден документ")
        void viewingDocumentsNotFound() throws Exception {
            when(loanRequestService.getDocument(Mockito.any()))
                    .thenThrow(new DocumentNotFoundException(
                            "Сервер не может найти данные согласно запросу"));

            mockMvc.perform(get("/api/v1.0/loanrequest-service/documents/{requestId}", REQUEST_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType("application/json"))
                    .andExpect(jsonPath("$.message")
                            .value("Сервер не может найти данные согласно запросу"));
        }

        @Test
        @DisplayName("Ошибка сервера при получение документов")
        void viewingDocumentsInternalServerError() throws Exception {
            when(loanRequestService.getDocument(Mockito.any())).thenThrow(new IOException());

            mockMvc.perform(get("/api/v1.0/loanrequest-service/documents/{requestId}", REQUEST_ID))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType("application/json"))
                    .andExpect(jsonPath("$.message").value("Внутренняя ошибка сервера"));
        }
    }
}
