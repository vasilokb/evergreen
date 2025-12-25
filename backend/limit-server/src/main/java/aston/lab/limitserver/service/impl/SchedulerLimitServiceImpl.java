package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.feign.UpdateStatusesDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.NotificationService;
import aston.lab.limitserver.service.SchedulerLimitService;
import feign.FeignException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerLimitServiceImpl implements SchedulerLimitService {

    private final LoanLimitRepository loanLimitRepository;
    private final OrchestratorFeignClient orchestratorFeignClient;
    private final NotificationService notificationService;

    @Override
    @Scheduled(cron = "${schedulerDate.interval-in-cron}")
    public void checkDecisionValidDate() {

        List<UUID> loanRequestIds = loanLimitRepository.findAllByDecisionValidUntilLessThan(
                OffsetDateTime.now().minusHours(24), OffsetDateTime.now());
        if (loanRequestIds.isEmpty()) {
            log.info("Лимиты с истекшим сроком отсутствуют");
        } else {
            UpdateStatusesDto updateStatusesDto =
                    new UpdateStatusesDto(loanRequestIds, "REJECTED_BY_BANK_INITIATIVE");

            try {
                ResponseEntity<Void> answer =
                        orchestratorFeignClient.setRejectedStatuses(updateStatusesDto);
                log.info(
                        "Ответ от OrchestratorFeignClient на изменение статусов: HTTP статус = {}.",
                        answer.getStatusCode());
            } catch (FeignException.FeignClientException e) {
                log.error("Ошибка OrchestratorFeignClient : {} - {}", e.status(), e.getMessage());
            }
        }
    }

    @Override
    @Scheduled(cron = "${schedulerDate.expiration-check}")
    public void checkExpirationOfApprovedDecisions() {
        List<LoanLimit> expiringDecisions =
                loanLimitRepository.findAllApprovedDecisionExpiringInSevenDays();

        if (!expiringDecisions.isEmpty()) {
            notificationService.sendNotification(expiringDecisions);
        } else {
            log.info("Заявки с окончанием срока действия через 7 дней отсутствуют.");
        }
    }
}
