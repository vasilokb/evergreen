package aston.lab.limitserver.integration.service.impl;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.integration.AbstractIntegrationTest;
import aston.lab.limitserver.service.NotificationService;
import aston.lab.limitserver.service.impl.SchedulerLimitServiceImpl;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class SchedulerLimitServiceImplIT extends AbstractIntegrationTest {

    @MockitoBean
    private LoanLimitRepository loanLimitRepository;

    @MockitoBean
    private NotificationService notificationService;

    @Autowired
    private SchedulerLimitServiceImpl schedulerLimitServiceImpl;

    @Nested
    @DisplayName("Проверка метода checkExpirationOfApprovedDecisions() ")
    class CheckExpirationOfApprovedDecisions {

        @Test
        void whenExpiringDecisionsExist_thenNotificationsSent() {
            LoanLimit expiringLimit = new LoanLimit();
            when(loanLimitRepository.findAllApprovedDecisionExpiringInSevenDays())
                    .thenReturn(List.of(expiringLimit));

            await().atMost(2, TimeUnit.SECONDS).untilAsserted(() -> {
                verify(loanLimitRepository, atLeastOnce())
                        .findAllApprovedDecisionExpiringInSevenDays();
                verify(notificationService, atLeastOnce()).sendNotification(List.of(expiringLimit));
            });
        }

        @Test
        void whenNoExpiringDecisions_thenNoNotificationsSent() {
            when(loanLimitRepository.findAllApprovedDecisionExpiringInSevenDays())
                    .thenReturn(List.of());

            await().atMost(2, TimeUnit.SECONDS).untilAsserted(() -> {
                verify(loanLimitRepository, atLeastOnce())
                        .findAllApprovedDecisionExpiringInSevenDays();
                verify(notificationService, never()).sendNotification(anyList());
            });
        }
    }
}
