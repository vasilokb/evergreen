package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.RequestHeaders;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RequestHeadersArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterAnnotation(RequestHeaders.class) != null &&
                Map.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  @NotNull NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        RequestHeaders annotation = parameter.getParameterAnnotation(RequestHeaders.class);

        if (annotation == null) {
            return null;
        }

        return Arrays.stream(annotation.value())
                .collect(Collectors.toMap(
                        RequestHeader::name,
                        header -> resolveHeader(webRequest, header)
                ));
    }

    private String resolveHeader(NativeWebRequest request, RequestHeader header) {
        String headerValue = request.getHeader(header.name());

        if (headerValue == null || headerValue.isBlank()) {
            if (header.required()) {
                throw new IllegalArgumentException(
                        String.format("Заголовок '%s' пропущен или пуст", header.name())
                );
            }

            return header.defaultValue();
        }

        return headerValue.trim();
    }

}

