package aston.lab.currentaccount.service.statement.generator;

import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import aston.lab.currentaccount.service.statement.StatementGeneratorStrategy;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class ExcelStatementGenerator implements StatementGeneratorStrategy {

    @Override
    public boolean supports(String acceptHeader) {
        return acceptHeader != null && acceptHeader.contains("excel");
    }

    @Override
    public byte[] generate(AccountDetailsForStatementProjection accountDetails,
                           List<TransactionStatementProjection> transactions) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Выписка");

            // Создаем стили
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle contentStyle = workbook.createCellStyle();
            contentStyle.setAlignment(HorizontalAlignment.CENTER);
            contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Банк: " + accountDetails.getBankName());
            headerRow.getCell(0).setCellStyle(headerStyle);

            Row infoRow = sheet.createRow(1);
            infoRow.createCell(0).setCellValue("Номер счета: " + accountDetails.getAccountNumber());
            infoRow.createCell(1).setCellValue("Тип счета: " + accountDetails.getTypeAccount());
            infoRow.createCell(2).setCellValue("Имя клиента: " + accountDetails.getNameClient());
            infoRow.createCell(3).setCellValue("ИНН: " + accountDetails.getInnClient());
            infoRow.createCell(4).setCellValue("Баланс: " + accountDetails.getBalance());

            for (int i = 0; i < 5; i++) {
                if (infoRow.getCell(i) != null) {
                    infoRow.getCell(i).setCellStyle(contentStyle);
                }
            }

            Row tableHeader = sheet.createRow(3);
            tableHeader.createCell(0).setCellValue("Дата");
            tableHeader.createCell(1).setCellValue("Тип операции");
            tableHeader.createCell(2).setCellValue("Сумма");
            tableHeader.createCell(3).setCellValue("Статус");
            tableHeader.createCell(4).setCellValue("Описание");

            for (int i = 0; i < 5; i++) {
                if (tableHeader.getCell(i) != null) {
                    tableHeader.getCell(i).setCellStyle(headerStyle);
                }
            }

            int rowNum = 3;
            for (TransactionStatementProjection tx : transactions) {
                Row row = sheet.createRow(++rowNum);
                row.createCell(0).setCellValue(tx.getDateTransactions().toString());
                row.createCell(1).setCellValue(tx.getTypeTransactions().toString());
                row.createCell(2).setCellValue(tx.getAmountTransactions().stripTrailingZeros().toPlainString());
                row.createCell(3).setCellValue(tx.getStatus().toString());
                row.createCell(4).setCellValue(tx.getDescription());

                for (int i = 0; i < 5; i++) {
                    if (row.getCell(i) != null) {
                        row.getCell(i).setCellStyle(contentStyle);
                    }
                }
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024); //делаем шире, тк autoSize часто обрезает содержимое
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка генерации Excel", e);
        }
    }

    @Override
    public MediaType getContentType() {
        return MediaType.parseMediaType("application/vnd.ms-excel");
    }

    @Override
    public String getFileExtension() {
        return "xlsx";
    }
}

