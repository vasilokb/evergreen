package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.api.DocumentApi;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.exception.DocumentBadRequestException;
import aston.lab.loanrequest.exception.InternalServerErrorException;
import aston.lab.loanrequest.service.LoanRequestService;
import aston.lab.loanrequest.service.PdfGeneratorService;
import feign.FeignException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/loanrequest-service")
public class LoanDocumentController implements DocumentApi {

    private final LoanRequestService loanRequestService;
    private final PdfGeneratorService<LoanRequest> pdfGeneratorService;

    private static final String FILE_NAME_PREFIX = "loan_request_";
    private static final String FILE_EXTENSION = ".pdf";

    @Override
    public ResponseEntity<Resource> downloadDocument(@NotNull @Valid UUID requestId) {
        LoanRequest loanRequest = loanRequestService.findLoanRequest(requestId);
        byte[] pdfContent = pdfGeneratorService.generatePdf(loanRequest);

        String fileName = String.format("%s%s%s", FILE_NAME_PREFIX, requestId, FILE_EXTENSION);

        ByteArrayResource resource = new ByteArrayResource(pdfContent);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentLength(pdfContent.length)
                .body(resource);
    }

    @Override
    public ResponseEntity<Resource> getDocument(@PathVariable("requestId") UUID requestId) {
        try {
            byte[] pdfBytes = loanRequestService.getDocument(requestId);
            ByteArrayResource resource = new ByteArrayResource(pdfBytes);
            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=request_documents.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(resource);
        } catch (FeignException.BadRequest e) {
            throw new DocumentBadRequestException(
                    "Некорректный запрос. Убедитесь, что адрес указан верно и попробуйте еще раз",
                    e);
        } catch (IOException e) {
            throw new InternalServerErrorException("Внутренняя ошибка сервера");
        }
    }
}
