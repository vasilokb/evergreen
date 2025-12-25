package aston.lab.loanrequest.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.exception.PdfGenerationException;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoanRequestPdfServiceImplTest {

    @InjectMocks
    private LoanRequestPdfServiceImpl loanRequestPdfService;

    private final LoanRequest loanRequest =
            LoanRequest.builder().requestId(UUID.randomUUID()).build();

    @Test
    @DisplayName("Тест на выброс PdfGenerationException")
    void generatePdfShouldThrowPdfGenerationException_WhenIOExceptionOccurs() {
        try (MockedStatic<File> fileMock = mockStatic(File.class)) {

            fileMock.when(() -> File.createTempFile(anyString(), anyString()))
                    .thenThrow(new IOException("Test IOException"));

            PdfGenerationException exception = assertThrows(
                    PdfGenerationException.class,
                    () -> loanRequestPdfService.generatePdf(loanRequest));

            assertThat(exception.getMessage())
                    .contains("I/O error during PDF generation for LoanRequest with ID: ")
                    .contains(loanRequest.getRequestId().toString());

            assertThat(exception.getCause())
                    .isInstanceOf(IOException.class)
                    .hasMessageContaining("Test IOException");
        }
    }
}
