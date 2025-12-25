package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.exception.PdfGenerationException
import aston.lab.loanrequest.demo.service.LoanDocumentService
import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Paragraph
import com.lowagie.text.pdf.PdfWriter
import jakarta.persistence.EntityNotFoundException
import org.apache.commons.text.StringSubstitutor
import org.springframework.context.MessageSource
import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.PropertySource
import org.springframework.core.io.ClassPathResource


@Service
@PropertySource("classpath:documents/documents.properties")
class LoanDocumentServiceImpl(
    @Value("\${pdf.label.client_id}") private val clientIdLabel: String,
    @Value("\${pdf.label.inn}") private val innLabel: String,
    @Value("\${pdf.label.okved}") private val okvedLabel: String,
    @Value("\${pdf.label.nameClient}") private val nameClientLabel: String,
    @Value("\${pdf.label.create_date}") private val createDateLabel: String,
    @Value("\${pdf.label.status}") private val statusLabel: String,

    @Value("\${pdf.font.name}") private val fontName: String,
    @Value("\${pdf.font.size}") private val fontSize: Int,

    @Value("\${pdf.layout.line_spacing}") private val lineSpacing: Float,
    @Value("\${pdf.layout.new_line_x_offset}") private val newLineXOffset: Float,
    @Value("\${pdf.layout.tab_replacement}") private val tabReplacement: String,
    @Value("\${pdf.layout.tab}") private val tab: String,
    @Value("\${pdf.layout.start_x}") private val startX: Float,
    @Value("\${pdf.layout.start_y}") private val startY: Float,
    private val loanRequestRepository: LoanRequestRepository,
    private val messageSource: MessageSource,
    private val locale: Locale = Locale.getDefault()
): LoanDocumentService {
    private val log = LoggerFactory.getLogger(LoanDocumentServiceImpl::class.java)

    override fun getDocument(requestId: UUID): ByteArray {
        val loanRequest: LoanRequest = loanRequestRepository.findById(requestId)
            .orElseThrow {
                EntityNotFoundException(messageSource.getMessage("loanRequest.not.found", arrayOf(requestId), locale))
            }
        return generateLimitRequestPdf(loanRequest)
    }

    private fun generateLimitRequestPdf(loanRequest: LoanRequest): ByteArray {
        val byteArrayOutputStream = ByteArrayOutputStream()

        Document().use { document ->
            PdfWriter.getInstance(document, byteArrayOutputStream)
            document.open()

            val title = Paragraph(messageSource.getMessage("limit.request.title", null, locale))
                .apply {
                alignment = Element.ALIGN_CENTER
                font.size = 16f
                spacingAfter = 25f
            }
            document.add(title)

            val template = messageSource.getMessage("limit.request.content", null, locale);

            val valuesMap = mapOf(
                "nameClient" to loanRequest.nameClient,
                "formOwnership" to loanRequest.formOwnership.description,
                "innClient" to loanRequest.innClient,
                "ogrnClient" to loanRequest.ogrnClient,
                "okvedClient" to loanRequest.okvedClient,
                "purpose" to loanRequest.purpose.description,
                "amount" to loanRequest.amount,
                "termMonths" to loanRequest.termMonths,
                "createDate" to loanRequest.createDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            )

            val content = Paragraph(StringSubstitutor(valuesMap).replace(template))
                .apply { font.size = 14f }
            document.add(content)
        }

        return byteArrayOutputStream.toByteArray()
    }

    override fun generateLoanRequestProfilePdf(loanRequest: LoanRequest): ByteArray {
        return try {
            val pdfFile = createPdfFile(loanRequest)
            log.debug("The PDF has been successfully generated.")
            pdfFile
        } catch (e: IOException) {
            throw PdfGenerationException(
                "I/O error during PDF generation for LoanRequest with ID: ${loanRequest.requestId}",
                e
            )
        }
    }

    @Throws(IOException::class)
    private fun createPdfFile(loanRequest: LoanRequest): ByteArray  {
        return ByteArrayOutputStream().use { outputStream ->
            PDDocument().use { document ->
                document.addPage(PDPage())
                addContentToPage(document, document.getPage(0), loanRequest)
                document.save(outputStream)
            }
            outputStream.toByteArray()
        }
    }

    @Throws(IOException::class)
    private fun addContentToPage(document: PDDocument, page: PDPage, loanRequest: LoanRequest) {
        PDPageContentStream(document, page).use { contentStream ->
            val font = loadFont(document)
            contentStream.setFont(font, fontSize.toFloat())
            contentStream.beginText()
            contentStream.newLineAtOffset(startX, startY)

            addText(contentStream, "$clientIdLabel ", loanRequest.clientId.toString())
            addText(contentStream, "$innLabel ", loanRequest.innClient)
            addText(contentStream, "$okvedLabel ", loanRequest.okvedClient)
            addText(contentStream, "$nameClientLabel ", loanRequest.nameClient)
            addText(contentStream, "$createDateLabel ", loanRequest.createDate.toLocalDate().toString())
            val statusDescription = loanRequest.status?.description ?: "Unknown status"
            addText(contentStream, "$statusLabel ", statusDescription)

            contentStream.endText()
        }
    }

    @Throws(IOException::class)
    private fun addText(contentStream: PDPageContentStream, label: String?, value: String) {
        val processedValue = value.replace(tab, tabReplacement)
        contentStream.showText("$label$processedValue")
        contentStream.newLineAtOffset(newLineXOffset, lineSpacing)
    }

    @Throws(IOException::class)
    private fun loadFont(document: PDDocument): PDType0Font {
        val resource = ClassPathResource(fontName)
        return resource.inputStream.use { inputStream ->
            PDType0Font.load(document, inputStream)
        }
    }

}
