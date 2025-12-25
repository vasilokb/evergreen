package aston.lab.loandealserver

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.retry.annotation.EnableRetry

@EnableFeignClients
@EnableDiscoveryClient
@SpringBootApplication
@EnableRetry
class LoanDealServerApplication

fun main(args: Array<String>) {
    SpringApplication.run(LoanDealServerApplication::class.java, *args)
}
