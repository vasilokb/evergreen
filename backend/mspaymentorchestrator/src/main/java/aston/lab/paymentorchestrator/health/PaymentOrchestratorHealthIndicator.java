package aston.lab.paymentorchestrator.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import java.util.HashMap;
import java.util.Map;

public class PaymentOrchestratorHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            Map<String, Object> details = new HashMap<>();

            boolean externalServicesHealthy = checkExternalServices();

            details.put("externalServices", externalServicesHealthy ? "available" : "unavailable");
            details.put("timestamp", java.time.Instant.now());

            // overallStatus -> специально для значений n сервисов с помощью &&
            boolean overallStatus = externalServicesHealthy;

            if (overallStatus) {
                return Health.up()
                        .withDetails(details)
                        .build();
            } else {
                return Health.down()
                        .withDetails(details)
                        .build();
            }

        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }

    private boolean checkExternalServices() {
        //todo Реализация проверки внешних сервисов
        return true;
    }

}
