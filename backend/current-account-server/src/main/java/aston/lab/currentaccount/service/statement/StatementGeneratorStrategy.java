package aston.lab.currentaccount.service.statement;

import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import org.springframework.http.MediaType;

import java.util.List;

public interface StatementGeneratorStrategy {
    boolean supports(String acceptHeader);

    byte[] generate(AccountDetailsForStatementProjection accountDetails,
                    List<TransactionStatementProjection> transactions);

    MediaType getContentType();

    String getFileExtension();
}
