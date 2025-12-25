package aston.lab.gatewayserver.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class SoapTemplateUtil {

    public static String loadTemplate(String path, String bodyContent) throws IOException {
        InputStream resource = Objects.requireNonNull(
                SoapTemplateUtil.class.getClassLoader().getResourceAsStream(path),
                "SOAP шаблон не найден: " + path
        );

        return new String(resource.readAllBytes())
                .replace("{{body}}", bodyContent);
    }

}
