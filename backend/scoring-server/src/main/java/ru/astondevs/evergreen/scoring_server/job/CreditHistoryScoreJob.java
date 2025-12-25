package ru.astondevs.evergreen.scoring_server.job;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryScoreService;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CreditHistoryScoreJob {

    private final ClientRepository clientRepository;
    private final CreditHistoryScoreService creditHistoryScoreService;

    @Scheduled(cron = "${monthly.update}")
    public void updateCreditHistoryScore() {
        List<Client> clients = clientRepository.findByIsActiveTrue();
        clients.forEach(client -> creditHistoryScoreService.calculateCreditHistoryScore(client.getId()));
    }

}
