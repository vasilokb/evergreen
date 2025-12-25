package aston.lab.authorizationserver.swagger.processor;

import aston.lab.authorizationserver.exception.response.ErrorResponse;
import aston.lab.authorizationserver.swagger.OperationProcessor;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.method.HandlerMethod;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class AuthResponseProcessor implements OperationProcessor {

    private static final String DEFAULT_EXAMPLE_NAME = "default";

    private static final List<ErrorResponse> ERROR_RESPONSES = List.of(
            new ErrorResponse(HttpStatus.BAD_REQUEST, "Некорректный токен"),
            new ErrorResponse(HttpStatus.UNAUTHORIZED, "Срок действия токена истек"),
            new ErrorResponse(HttpStatus.FORBIDDEN, "Доступ запрещен")
    );

    @Override
    public void process(Operation operation, HandlerMethod handlerMethod) {
        if (handlerMethod.getMethodAnnotation(PreAuthorize.class) == null) {
            return;
        }

        ApiResponses apiResponses = operation.getResponses();

        ERROR_RESPONSES.forEach((errorResponse) -> addErrorResponse(apiResponses, errorResponse));
    }

    private void addErrorResponse(ApiResponses apiResponses, ErrorResponse errorResponse) {
        String responseCode = String.valueOf(errorResponse.getStatus());
        HttpStatus status = HttpStatus.valueOf(errorResponse.getStatus());

        ApiResponse apiResponse = apiResponses.computeIfAbsent(responseCode, code ->
                new ApiResponse().description(status.getReasonPhrase()).content(new Content().addMediaType(
                        org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType().schema(new Schema<>().$ref(ErrorResponse.class.getSimpleName()))
                ))
        );

        MediaType mediaType = Optional.ofNullable(apiResponse.getContent())
                .map(content -> content.get(org.springframework.http.MediaType.APPLICATION_JSON_VALUE))
                .orElse(null);

        if (mediaType == null) {
            return;
        }

        Optional.ofNullable(mediaType.getExample())
                .ifPresent(example -> mediaType.addExamples(DEFAULT_EXAMPLE_NAME, new Example().value(example)));

        mediaType.addExamples(errorResponse.getMessage(), new Example().value(errorResponse));
    }

}