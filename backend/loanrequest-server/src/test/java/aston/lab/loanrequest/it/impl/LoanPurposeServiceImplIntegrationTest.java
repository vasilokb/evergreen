package aston.lab.loanrequest.it.impl;

import static org.assertj.core.api.Assertions.assertThat;

import aston.lab.loanrequest.data.model.LoanPurpose;
import aston.lab.loanrequest.data.repository.LoanPurposeRepository;
import aston.lab.loanrequest.dto.PurposeDto;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.LoanPurposeService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
public class LoanPurposeServiceImplIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LoanPurposeService service;

    @Autowired
    private LoanPurposeRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.flush();
    }

    @Test
    @DisplayName("Сервис должен возвращать все цели из БД")
    void shouldReturnAllPurposesFromDatabase() {

        repository.saveAll(List.of(
                new LoanPurpose(null, "CONTRACT_44_FZ", "Исполнение контракта 44-ФЗ"),
                new LoanPurpose(null, "CONTRACT_223_FZ", "Исполнение контракта 223-ФЗ")));

        List<PurposeDto> result = service.getAllPurposes();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isIn("CONTRACT_44_FZ", "CONTRACT_223_FZ");
    }
}
