package aston.lab.limitserver.metric;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class BusinessMetricsService {

    private Counter entityCreatedCounter;

    public BusinessMetricsService(MeterRegistry registry) {
        this.entityCreatedCounter = registry.counter("business.operations.entity_created");
    }

    public void incrementEntityCreated() {
        entityCreatedCounter.increment();
    }
}
