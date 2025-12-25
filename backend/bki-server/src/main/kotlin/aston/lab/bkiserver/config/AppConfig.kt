package aston.lab.bkiserver.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.xml.datatype.DatatypeFactory

@Configuration
class AppConfig {

    @Bean
    fun datatypeFactory(): DatatypeFactory {
        return DatatypeFactory.newInstance()
    }

}