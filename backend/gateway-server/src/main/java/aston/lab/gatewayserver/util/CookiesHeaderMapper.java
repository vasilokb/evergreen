package aston.lab.gatewayserver.util;

import org.springframework.http.HttpHeaders;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CookiesHeaderMapper {

    public static Map<String, String> extractTokensFromCookies(HttpHeaders headers) {
        Map<String, String> tokens = new HashMap<>();

        if (headers.containsKey(HttpHeaders.SET_COOKIE)) {
            headers.get(HttpHeaders.SET_COOKIE).forEach(cookie -> {
                Arrays.stream(cookie.split(";"))
                        .map(String::trim)
                        .filter(part -> part.contains("="))
                        .map(part -> part.split("=", 2))
                        .forEach(parts -> {
                            String name = Arrays.stream(parts).findFirst().get();
                            if ("refresh_token".equals(name) || "access_token".equals(name)) {
                                tokens.put(name, Arrays.stream(parts).reduce((a, b) -> b).get());
                            }
                        });
            });
        }

        return tokens;
    }

}
