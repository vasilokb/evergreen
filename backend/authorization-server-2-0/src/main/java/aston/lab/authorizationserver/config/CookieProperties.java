package aston.lab.authorizationserver.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cookie")
@Getter
@Setter
public class CookieProperties {

    private String path = "/evergreen.ru"; //путь изменен в CookieUtil

    private int accessTokenMaxAge = 300;

    private int refreshTokenMaxAge = 432000;

    private boolean secure = true;

    private boolean httpOnly = true;

    private String sameSite = "Lax";

}

