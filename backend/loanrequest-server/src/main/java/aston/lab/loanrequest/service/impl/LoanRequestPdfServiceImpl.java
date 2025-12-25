package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.exception.PdfGenerationException;
import aston.lab.loanrequest.service.PdfGeneratorService;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoanRequestPdfServiceImpl implements PdfGeneratorService<LoanRequest> {

    private static final String CLIENT_ID_LABEL = "ИД клиента: ";
    private static final String INN_LABEL = "ИНН: ";
    private static final String OKVED_LABEL = "ОКВЭД: ";
    private static final String CLIENT_NAME_LABEL = "Имя клиента: ";
    private static final String CREATE_DATE_LABEL = "Дата подачи заявки: ";
    private static final String STATUS_LABEL = "Статус заявки: ";

    private static final String FONT_NAME = "times.ttf";
    private static final int FONT_SIZE = 12;

    private static final float LINE_SPACING = -15;
    private static final float NEW_LINE_X_OFFSET = 0;
    private static final String TAB_REPLACEMENT = " ";
    private static final String TAB = "\t";

    private static final float START_X = 100;
    private static final float START_Y = 750;

    private static final String FILE_PREFIX = "loanrequest";
    private static final String FILE_SUFFIX = ".pdf";

    @Override
    public byte[] generatePdf(LoanRequest loanRequest) {
        try {
            File pdfFile = createPdfFile(loanRequest);
            byte[] pdfBytes = Files.readAllBytes(pdfFile.toPath());
            Files.delete(pdfFile.toPath());
            log.debug("The PDF has been successfully generated.");
            return pdfBytes;
        } catch (IOException e) {
            log.error(
                    "I/O error during PDF generation for LoanRequest with ID: {}",
                    loanRequest.getRequestId(),
                    e);
            throw new PdfGenerationException(
                    "I/O error during PDF generation for LoanRequest with ID: "
                            + loanRequest.getRequestId(),
                    e);
        }
    }

    private File createPdfFile(LoanRequest loanRequest) throws IOException {
        File tempFile = File.createTempFile(FILE_PREFIX, FILE_SUFFIX);
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            addContentToPage(document, page, loanRequest);
            document.save(tempFile);
            log.debug("PDF saved to a temporary file: {}", tempFile.getAbsolutePath());
        }
        return tempFile;
    }

    private void addContentToPage(PDDocument document, PDPage page, LoanRequest loanRequest)
            throws IOException {
        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            PDType0Font font = loadFont(document);
            contentStream.setFont(font, FONT_SIZE);
            contentStream.beginText();
            contentStream.newLineAtOffset(START_X, START_Y);
            addText(contentStream, CLIENT_ID_LABEL, loanRequest.getClientId().toString());
            addText(contentStream, INN_LABEL, String.valueOf(loanRequest.getInnClient()));
            addText(contentStream, OKVED_LABEL, loanRequest.getOkvedClient());
            addText(contentStream, CLIENT_NAME_LABEL, loanRequest.getNameClient());
            addText(
                    contentStream,
                    CREATE_DATE_LABEL,
                    loanRequest.getCreateDate().toLocalDate().toString());
            addText(contentStream, STATUS_LABEL, loanRequest.getStatus().getValue());
            contentStream.endText();
        }
    }

    private void addText(PDPageContentStream contentStream, String label, String value)
            throws IOException {
        String processedValue = value.replace(TAB, TAB_REPLACEMENT);
        contentStream.showText(label + processedValue);
        contentStream.newLineAtOffset(NEW_LINE_X_OFFSET, LINE_SPACING);
    }

    private PDType0Font loadFont(PDDocument document) {
        ClassPathResource resource = new ClassPathResource(FONT_NAME);
        try (InputStream inputStream = resource.getInputStream()) {
            return PDType0Font.load(document, inputStream);
        } catch (IOException e) {
            throw new PdfGenerationException("Error loading font from classpath: " + FONT_NAME, e);
        }
    }
}
