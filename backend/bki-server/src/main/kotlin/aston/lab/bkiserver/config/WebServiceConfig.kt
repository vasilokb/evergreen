package aston.lab.bkiserver.config

import org.springframework.boot.web.servlet.ServletRegistrationBean
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import org.springframework.ws.config.annotation.EnableWs
import org.springframework.ws.config.annotation.WsConfigurer
import org.springframework.ws.context.MessageContext
import org.springframework.ws.server.EndpointInterceptor
import org.springframework.ws.server.endpoint.adapter.method.MethodArgumentResolver
import org.springframework.ws.server.endpoint.adapter.method.MethodReturnValueHandler
import org.springframework.ws.soap.SoapMessage
import org.springframework.ws.transport.http.MessageDispatcherServlet
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition
import org.springframework.xml.xsd.SimpleXsdSchema
import org.springframework.xml.xsd.XsdSchema


@EnableWs
@Configuration
class WebServiceConfig(val validatingInterceptor: CreditHistoryValidatingInterceptor) : WsConfigurer {

    @Bean
    fun messageDispatcherServlet(applicationContext: ApplicationContext): ServletRegistrationBean<MessageDispatcherServlet> {
        val servlet = MessageDispatcherServlet()
        servlet.setApplicationContext(applicationContext)
        servlet.isTransformWsdlLocations = true
        return ServletRegistrationBean(servlet, "/bki/*")
    }

    @Bean(name = ["creditHistory"])
    fun defaultWsdl11Definition(): DefaultWsdl11Definition {
        return DefaultWsdl11Definition().apply {
            setPortTypeName("CreditHistoryPort")
            setLocationUri("/bki")
            setTargetNamespace(GET_HISTORY_NAMESPACE)
            setSchema(creditHistorySchema())
        }
    }

    @Bean(name = ["generateCreditHistory"])
    fun generateCreditHistoryWsdl11Definition(): DefaultWsdl11Definition {
        return DefaultWsdl11Definition().apply {
            setPortTypeName("GenerateCreditHistoryPort")
            setLocationUri("/bki/generate")
            setTargetNamespace(GENERATE_HISTORY_NAMESPACE)
            setSchema(creditHistorySchema())
        }
    }

    @Bean(name = ["calcCreditRating"])
    fun calcCreditRatingWsdl11Definition(): DefaultWsdl11Definition {
        return DefaultWsdl11Definition().apply {
            setPortTypeName("CalcCreditRating")
            setLocationUri("/bki/CalcCreditRating")
            setTargetNamespace(GET_CREDIT_RATING_NAMESPACE)
            setSchema(calcCreditRatingScheme())
        }
    }

    @Bean
    fun creditHistorySchema(): XsdSchema {
        return SimpleXsdSchema(ClassPathResource(GET_HISTORY_SCHEMA))
    }

    @Bean
    fun generateCreditHistorySchema(): XsdSchema {
        return SimpleXsdSchema(ClassPathResource(GENERATE_HISTORY_SCHEMA))
    }

    @Bean
    fun calcCreditRatingScheme(): XsdSchema {
        return SimpleXsdSchema(ClassPathResource(CALC_CREDIT_RATING_SCHEMA))
    }

    override fun addInterceptors(interceptors: MutableList<EndpointInterceptor>) {
        interceptors.add(validatingInterceptor)

        interceptors.add(object : EndpointInterceptor {
            override fun handleRequest(messageContext: MessageContext, endpoint: Any) = true
            override fun handleResponse(messageContext: MessageContext, endpoint: Any) = true

            override fun handleFault(messageContext: MessageContext, endpoint: Any): Boolean {
                (messageContext.response as? SoapMessage)?.soapBody?.fault?.faultStringOrReason?.let { reason ->
                    println("SOAP fault occurred: $reason")
                }
                return true
            }

            override fun afterCompletion(messageContext: MessageContext, endpoint: Any, ex: Exception?) = Unit
        })
    }

    override fun addArgumentResolvers(argumentResolvers: MutableList<MethodArgumentResolver>) = Unit
    override fun addReturnValueHandlers(returnValueHandlers: MutableList<MethodReturnValueHandler>) = Unit
}