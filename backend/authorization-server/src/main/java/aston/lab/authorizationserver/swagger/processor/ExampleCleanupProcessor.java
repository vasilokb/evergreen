package aston.lab.authorizationserver.swagger.processor;

import aston.lab.authorizationserver.swagger.OperationProcessor;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import java.util.Objects;
import java.util.Optional;

@Component
public class ExampleCleanupProcessor implements OperationProcessor {

    @Override
    public void process(Operation operation, HandlerMethod handlerMethod) {
        Optional.ofNullable(operation.getResponses())
                .ifPresent(apiResponses -> apiResponses.values().stream()
                        .map(ApiResponse::getContent)
                        .filter(Objects::nonNull)
                        .map(content -> content.get(org.springframework.http.MediaType.APPLICATION_JSON_VALUE))
                        .filter(Objects::nonNull)
                        .forEach(this::cleanExampleDescriptions));
    }

    private void cleanExampleDescriptions(MediaType mediaType) {
        Optional.ofNullable(mediaType.getExamples())
                .ifPresent(examples -> examples.forEach((name, example) -> {
                    if (name.equals(example.getDescription())) {
                        example.setDescription(null);
                    }
                }));
    }

}