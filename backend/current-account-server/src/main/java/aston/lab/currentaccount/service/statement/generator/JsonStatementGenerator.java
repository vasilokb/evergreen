package aston.lab.currentaccount.service.statement.generator;

import aston.lab.currentaccount.service.statement.StatementGeneratorStrategy;
import com.fasterxml.jackson.core.JsonProcessingException;

import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JsonStatementGenerator implements StatementGeneratorStrategy {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(String acceptHeader) {
        return acceptHeader == null || acceptHeader.contains("application/json");
    }

    @Override
    public byte[] generate(AccountDetailsForStatementProjection accountDetails,
                           List<TransactionStatementProjection> transactions) {
        try {
            Map<String, Object> jsonResponse = new HashMap<>();
            jsonResponse.put("bankName", accountDetails.getBankName());
            jsonResponse.put("accountNumber", accountDetails.getAccountNumber());
            jsonResponse.put("typeAccount", accountDetails.getTypeAccount());
            jsonResponse.put("nameClient", accountDetails.getNameClient());
            jsonResponse.put("innClient", accountDetails.getInnClient());
            jsonResponse.put("balance", accountDetails.getBalance());

            List<Map<String, Object>> transactionList = transactions.stream()
                    .map(transaction -> {
                        Map<String, Object> txMap = new HashMap<>();
                        txMap.put("date", transaction.getDateTransactions());
                        txMap.put("type", transaction.getTypeTransactions());
                        txMap.put("amount", transaction.getAmountTransactions());
                        txMap.put("status", transaction.getStatus());
                        txMap.put("description", transaction.getDescription());
                        return txMap;
                    })
                    .toList();

            jsonResponse.put("transactions", transactionList);

            return objectMapper.writeValueAsBytes(jsonResponse);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка генерации JSON", e);
        }
    }

    @Override
    public MediaType getContentType() {
        return MediaType.APPLICATION_JSON;
    }

    @Override
    public String getFileExtension() {
        return "json";
    }
}

