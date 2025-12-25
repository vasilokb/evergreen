package aston.lab.clientserver.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import static org.mockito.Mockito.*;

class JwtAuthEntryPointTest {

    @Test
    void commence_ShouldDelegateToHandlerExceptionResolver() {
        HandlerExceptionResolver resolver = mock(HandlerExceptionResolver.class);
        JwtAuthEntryPoint entryPoint = new JwtAuthEntryPoint(resolver);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AuthenticationException authException = mock(AuthenticationException.class);

        entryPoint.commence(request, response, authException);

        verify(resolver, times(1)).resolveException(request, response, null, authException);
    }

}
