package aston.lab.currentaccount.service.statement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StatementGeneratorContext {

    private final List<StatementGeneratorStrategy> strategies;

    public StatementGeneratorStrategy getStrategy(String acceptHeader) {
        return strategies.stream()
                .filter(s -> s.supports(acceptHeader))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported format: " + acceptHeader));
    }
}

