package aston.lab.loanrequest.service;

public interface PdfGeneratorService<T> {

    byte[] generatePdf(T loanRequest);
}
