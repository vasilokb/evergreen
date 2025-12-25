package aston.lab.employeeserver.config;

import aston.lab.employeeserver.validator.RequestHeadersArgumentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

/*    @Value("${api.prefix}")
    private String prefix;*/

    private final RequestHeadersArgumentResolver requestHeadersArgumentResolver;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(requestHeadersArgumentResolver);
    }

/*    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(prefix, it -> it.isAnnotationPresent(RestController.class));
    }*/

}