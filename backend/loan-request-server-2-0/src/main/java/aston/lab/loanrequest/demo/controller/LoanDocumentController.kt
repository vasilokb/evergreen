package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.api.DocumentApi
import aston.lab.loanrequest.demo.service.LoanDocumentService
import aston.lab.loanrequest.demo.service.LoanRequestService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.util.UUID
import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class LoanDocumentController(private val loanDocumentService: LoanDocumentService,
                             private val loanRequestService: LoanRequestService) : DocumentApi {

    override fun downloadDocument(requestId: @NotNull @Valid UUID): ResponseEntity<Resource> {

        return loanRequestService.downloadPdfFile(requestId).let { response ->
            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"document-$requestId.pdf\""
                )
                .contentLength(response.size.toLong())
                .body(ByteArrayResource(response))
        }
    }

    override fun getDocument(requestId: UUID): ResponseEntity<Resource> =
        loanDocumentService.getDocument(requestId).let { pdfByteArray ->
            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=request_documents.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfByteArray.size.toLong())
                .body(ByteArrayResource(pdfByteArray))
        }

}
