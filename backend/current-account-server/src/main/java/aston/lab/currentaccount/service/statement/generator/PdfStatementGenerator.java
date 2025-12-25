package aston.lab.currentaccount.service.statement.generator;

import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import aston.lab.currentaccount.service.statement.StatementGeneratorStrategy;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPCell;
import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class PdfStatementGenerator implements StatementGeneratorStrategy {

    @Override
    public boolean supports(String acceptHeader) {
        return acceptHeader != null && acceptHeader.contains("application/pdf");
    }

    @Override
    public byte[] generate(AccountDetailsForStatementProjection accountDetails,
                           List<TransactionStatementProjection> transactions) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            BaseFont bf = BaseFont.createFont("fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font font = new Font(bf, 10);

            document.add(new Paragraph("Банк: " + accountDetails.getBankName(), font));
            document.add(new Paragraph("Номер счета: " + accountDetails.getAccountNumber(), font));
            document.add(new Paragraph("Тип счета: " + accountDetails.getTypeAccount(), font));
            document.add(new Paragraph("Имя клиента: " + accountDetails.getNameClient(), font));
            document.add(new Paragraph("ИНН: " + accountDetails.getInnClient(), font));
            document.add(new Paragraph("Баланс: " + accountDetails.getBalance(), font));

            PdfPTable table = new PdfPTable(5);
            table.setSpacingBefore(20f);
            BaseColor headerBgColor = new BaseColor(242, 242, 242);
            String[] headers = {"Дата", "Тип операции", "Сумма", "Статус", "Описание"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(header, font));
                cell.setBackgroundColor(headerBgColor);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            for (TransactionStatementProjection transaction : transactions) {
                String[] cellValues = {
                        transaction.getDateTransactions().toString(),
                        transaction.getTypeTransactions().toString(),
                        transaction.getAmountTransactions().stripTrailingZeros().toPlainString(),
                        transaction.getStatus().toString(),
                        transaction.getDescription()
                };

                for (String value : cellValues) {
                    PdfPCell cell = new PdfPCell(new Paragraph(value, font));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    table.addCell(cell);
                }
            }

            document.add(table);
            document.close();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка генерации PDF", e);
        }
    }

    @Override
    public MediaType getContentType() {
        return MediaType.APPLICATION_PDF;
    }

    @Override
    public String getFileExtension() {
        return "pdf";
    }
}

