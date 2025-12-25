package aston.lab.notificationsserver.controller

import aston.lab.notificationsserver.config.kafka.KafkaErrorHandlerConfig
import aston.lab.notificationsserver.integration.feign.ConfigFeignClient
import org.slf4j.LoggerFactory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.cloud.client.discovery.DiscoveryClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@EnableConfigurationProperties(HealthCheck.HealthCheckProperties::class)
@RestController
class HealthCheck (
    private val discoveryClient: DiscoveryClient,
    private val feignClient: ConfigFeignClient,
    private val properties: HealthCheckProperties
) {

    @ConfigurationProperties(prefix = "health-check")
    data class HealthCheckProperties(
        val services: List<Service>
    ) {
        data class Service(
            val name: String,
            val client: String
        )
    }

    /***
     * Проверка доступа к сервису
     * @param check c true проверяет коннект с feign client других сервисов
     */
    @GetMapping(path = ["/api/v1/notifications"], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun getHealthCheck(@RequestParam(defaultValue = "false") check: Boolean): String {
        return (if (check) getHealthCheck() else "notifications server available")
            .apply { log.info("Получен запрос getHealthCheck Boolean: {}", check) }
    }

    private fun getHealthCheck(): String {
        val sb = StringBuilder()

        properties.services.forEach { service ->
            val result = checkService(service.name) {
                val clientField = ConfigFeignClient::class.java
                    .getDeclaredField(service.client)
                    .apply { isAccessible = true }
                val client = clientField.get(feignClient)
                val method = client?.javaClass?.getMethod("getHealthCheck", Boolean::class.java)
                method?.invoke(client, false)
            }
            sb.append(result)
        }

        printServiceInstances(sb)
        return sb.toString()
    }

    private fun checkService(serviceName: String, call: () -> Unit): String {
        return try {
            call()
            ", \n$serviceName available"
        } catch (e: Exception) {
            log.error("Ошибка при проверке сервиса {}: {}", serviceName, e.localizedMessage)
            ", \n$serviceName not available\n ${e.localizedMessage}"
        }
    }

    private fun printServiceInstances(sb: StringBuilder) {
        discoveryClient.services?.let { services ->
            sb.append("\n=== Список сервисов в кластере ===\n")
            for (service in services) {
                sb.append("\n🔹 **Сервис**: $service\n")
                discoveryClient.getInstances(service).forEach { instance ->
                    sb.append("    ├── 🆔 **Instance ID**: ${instance.instanceId}\n")
                    sb.append("    ├── 🌐 **URI**: ${instance.uri}\n")
                    sb.append("    ├── 🏷 **Метаданные**:\n")

                    instance.metadata.forEach { (key, value) ->
                        sb.append("    │   ├── $key: $value\n")
                    }
                    sb.append("    └─────────────────────────────\n")
                }
            }
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(KafkaErrorHandlerConfig::class.java)
    }
}
