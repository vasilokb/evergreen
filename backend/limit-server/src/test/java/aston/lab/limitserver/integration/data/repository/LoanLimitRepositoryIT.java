package aston.lab.limitserver.integration.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.integration.AbstractIntegrationTest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
public class LoanLimitRepositoryIT extends AbstractIntegrationTest {

    private final LoanLimitRepository loanLimitRepository;

    @Nested
    @DisplayName("IT. Поиск лимитов по UUID заявок")
    class findByLoanRequest {

        private final UUID LOAN_REQUEST_ID1 =
                UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d1");
        private final UUID LOAN_REQUEST_ID2 =
                UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d2");
        private final UUID LIMIT_ID1 = UUID.fromString("19f3ee06-96f1-4c9c-993c-3ca3bf0907d5");

        @Test
        @DisplayName("Получение лимита по UUID одной заявки")
        void findByLoanRequestId() {

            Optional<LoanLimit> loanLimit =
                    loanLimitRepository.findByLoanRequestId(LOAN_REQUEST_ID1);
            assertTrue(loanLimit.isPresent());
            assertNotNull(loanLimit.get().getLimitId());
            assertEquals(LIMIT_ID1, loanLimit.get().getLimitId());
        }

        @Test
        @DisplayName("Получение списка лимитов по списку UUID заявок")
        void findAllByLoanRequestIdIn() {

            List<UUID> loanRequestIdList = List.of(LOAN_REQUEST_ID1, LOAN_REQUEST_ID2);
            List<LoanLimit> loanLimits =
                    loanLimitRepository.findAllByLoanRequestIdIn(loanRequestIdList);
            assertEquals(loanRequestIdList.size(), loanLimits.size());
            assertEquals(LIMIT_ID1, loanLimits.get(0).getLimitId());
        }
    }
}
