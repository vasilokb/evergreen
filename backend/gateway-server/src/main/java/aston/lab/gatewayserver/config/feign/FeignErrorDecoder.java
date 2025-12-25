package aston.lab.gatewayserver.config.feign;

import aston.lab.gatewayserver.exception.ResourceNotFoundException;
import aston.lab.gatewayserver.exception.TokenRevokedException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.coyote.BadRequestException;
import org.springframework.context.annotation.Configuration;
import javax.naming.ServiceUnavailableException;

@Configuration
@RequiredArgsConstructor
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @SneakyThrows
    @Override
    public Exception decode(String methodKey, Response response) {

        return switch (response.status()) {
            case 400 -> new BadRequestException(Util.toString(response.body().asReader()));
            case 401 -> new TokenRevokedException();
            case 403 -> new TokenRevokedException();
            case 404 -> new ResourceNotFoundException(Util.toString(response.body().asReader()));
            case 500 -> new ServiceUnavailableException("Внутренняя ошибка сервера");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }

}

