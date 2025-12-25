package aston.lab.clientserver.api;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
        @ApiResponse(responseCode = "429", description = "Слишком много запросов за короткий промежуток времени. " +
                "Попробуйте ещё раз"),
        @ApiResponse(responseCode = "504", description = "Время ожидания истекло. Попробуйте позже")
})
public @interface RateLimitApiResponses {
}