package ru.astondevs.evergreen.scoring_server.job;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.data.model.Client;
import ru.astondevs.evergreen.scoring_server.data.repository.ClientRepository;
import ru.astondevs.evergreen.scoring_server.service.OverdueDebtUpdateService;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OverdueDebtUpdateJob {

    private final ClientRepository clientRepository;
    private final OverdueDebtUpdateService overdueDebtUpdateService;

    @Scheduled(cron = "@monthly")
    public void updateOverdueDebts() {
        List<Client> clients = clientRepository.findByIsActiveTrue();
        clients.forEach(client -> overdueDebtUpdateService.updateOverdueDebtForClient(client.getInn()));
    }

}
