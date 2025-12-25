package aston.lab.loanrequest.it.impl;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.PdfGeneratorService;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class LoanRequestPdfServiceImplIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PdfGeneratorService<LoanRequest> pdfService;

    @Test
    void generatePdf_ShouldCreateValidPdfContent() throws Exception {

        LoanRequest request = LoanRequest.builder()
                .requestId(UUID.randomUUID())
                .mainRequestId(111000001000L)
                .createDate(OffsetDateTime.now())
                .amount(BigDecimal.valueOf(5000000))
                .termMonths((short) 24)
                .purpose(Purpose.fromValue("Пополнение оборотных средств"))
                .closeDate(OffsetDateTime.now().plusMonths(24))
                .status(Status.APPROVED)
                .pledge("поручительство учредителей с общей долей 100% УК")
                .comment("готовность предоставления залогового обеспечения")
                .clientId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d3"))
                .nameClient("ООО 'ИТехнологии'")
                .formOwnership(FormOwnership.OOO)
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .okvedClient("62.01")
                .managerId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d9"))
                .build();

        byte[] pdfBytes = pdfService.generatePdf(request);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);

        try (InputStream is = new ByteArrayInputStream(pdfBytes);
                PDDocument document = Loader.loadPDF(pdfBytes)) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            assertTrue(text.contains("ИД клиента: 84f3ee04-96f1-4c9c-993c-3ca3bf0907d3"));
            assertTrue(text.contains("ИНН: 1234567890"));
            assertTrue(text.contains("ОКВЭД: 62.01"));
            assertTrue(text.contains("Имя клиента: ООО 'ИТехнологии'"));
            assertTrue(text.contains("Статус заявки: Approved"));
        }
    }
}
