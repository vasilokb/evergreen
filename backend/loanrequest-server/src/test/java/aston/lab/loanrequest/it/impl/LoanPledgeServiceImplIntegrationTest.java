package aston.lab.loanrequest.it.impl;

import static org.assertj.core.api.Assertions.assertThat;

import aston.lab.loanrequest.data.model.LoanPledge;
import aston.lab.loanrequest.data.repository.LoanPledgeRepository;
import aston.lab.loanrequest.dto.PledgeDto;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.LoanPledgeService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class LoanPledgeServiceImplIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LoanPledgeService pledgeService;

    @Autowired
    private LoanPledgeRepository pledgeRepository;

    @BeforeEach
    void setUp() {
        pledgeRepository.deleteAll();
        pledgeRepository.flush();
    }

    @Test
    @DisplayName("Сервис должен возвращать все виды обеспечения из БД")
    void shouldReturnAllPledgesFromDatabase() {
        List<LoanPledge> testPledges = List.of(
                new LoanPledge(null, "guarantee_of_founders", "Поручительство учредителей"),
                new LoanPledge(null, "guarantee_of_third_parties", "Поручительство третьих лиц"),
                new LoanPledge(null, "real_estate_collateral", "Залог недвижимости"));

        pledgeRepository.saveAll(testPledges);

        List<PledgeDto> result = pledgeService.getAllPledges();

        assertThat(result)
                .hasSize(3)
                .extracting(PledgeDto::getName)
                .containsExactlyInAnyOrder(
                        "guarantee_of_founders",
                        "guarantee_of_third_parties",
                        "real_estate_collateral");
    }
}
