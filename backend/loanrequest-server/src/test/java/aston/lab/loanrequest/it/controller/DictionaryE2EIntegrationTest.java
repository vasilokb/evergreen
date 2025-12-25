package aston.lab.loanrequest.it.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.data.model.LoanPledge;
import aston.lab.loanrequest.data.model.LoanPurpose;
import aston.lab.loanrequest.data.repository.LoanPledgeRepository;
import aston.lab.loanrequest.data.repository.LoanPurposeRepository;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.it.annotation.IT;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IT
public class DictionaryE2EIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanPledgeRepository loanPledgeRepository;

    @Autowired
    private LoanPurposeRepository loanPurposeRepository;

    @BeforeEach
    void cleanDatabase() {
        loanPledgeRepository.deleteAll();
        loanPledgeRepository.flush();
        loanPurposeRepository.deleteAll();
        loanPurposeRepository.flush();
    }

    @Nested
    @DisplayName("Тесты для метода getPurposes")
    class GetPurposeController {

        static final String LOAN_REQUEST_DICTIONARY_PURPOSE_URL =
                "/api/v1.0/loanrequest-service/purposes";

        @Test
        @DisplayName("Успешное получение списка целей финансирования")
        void getPurposes_shouldReturnAllPurposes() throws Exception {

            List<LoanPurpose> purposes = List.of(
                    new LoanPurpose(null, "WORKING_CAPITAL", "Пополнение оборотных средств"),
                    new LoanPurpose(null, "BUSINESS_EXPANSION", "Расширение бизнеса"));
            loanPurposeRepository.saveAll(purposes);

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PURPOSE_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].name").value("WORKING_CAPITAL"))
                    .andExpect(jsonPath("$[0].description").value("Пополнение оборотных средств"))
                    .andExpect(jsonPath("$[1].name").value("BUSINESS_EXPANSION"))
                    .andExpect(jsonPath("$[1].description").value("Расширение бизнеса"));
        }

        @Test
        @DisplayName("Пустой список")
        void getPurposes_shouldReturnEmptyList() throws Exception {

            mockMvc.perform(get("/api/v1.0/loanrequest-service/purposes")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getPledge")
    class GetPledgeController {

        static final String LOAN_REQUEST_DICTIONARY_PLEDGES_URL =
                "/api/v1.0/loanrequest-service/dictionary/pledge";

        @Test
        @DisplayName("Успешное получение данных обеспечения обязательств")
        void getPledges_shouldReturnAllPledgesFromLiquibase() throws Exception {
            List<LoanPledge> pledges = List.of(
                    new LoanPledge(null, "guarantee_of_founders", "Поручительство учредителей"),
                    new LoanPledge(
                            null, "guarantee_of_third_parties", "Поручительство третьих лиц"),
                    new LoanPledge(null, "real_estate_collateral", "Залог недвижимости"));

            loanPledgeRepository.saveAll(pledges);

            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PLEDGES_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].name").value("guarantee_of_founders"))
                    .andExpect(jsonPath("$[0].description").value("Поручительство учредителей"))
                    .andExpect(jsonPath("$[1].name").value("guarantee_of_third_parties"))
                    .andExpect(jsonPath("$[1].description").value("Поручительство третьих лиц"))
                    .andExpect(jsonPath("$[2].name").value("real_estate_collateral"))
                    .andExpect(jsonPath("$[2].description").value("Залог недвижимости"));
        }

        @Test
        @DisplayName("Пустой список")
        void getPledges_shouldReturnEmptyList() throws Exception {
            mockMvc.perform(get(LOAN_REQUEST_DICTIONARY_PLEDGES_URL)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }
}
