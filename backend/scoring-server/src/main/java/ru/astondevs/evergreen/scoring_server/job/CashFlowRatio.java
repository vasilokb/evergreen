package ru.astondevs.evergreen.scoring_server.job;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.service.CashFlowRatioService;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CashFlowRatio {

    private final ClientRepository clientRepository;
    private final CashFlowRatioService cashFlowRatioService;

    @Scheduled(cron = "${monthly.update}")
    public void updateCashFlowRatio() {
        List<Client> clients = clientRepository.findByIsActiveTrue();
        clients.forEach(client -> cashFlowRatioService.getCashFlowRatio(client.getId()));
    }

}
