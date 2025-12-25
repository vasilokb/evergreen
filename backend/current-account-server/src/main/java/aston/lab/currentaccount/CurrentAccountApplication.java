package aston.lab.currentaccount;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableAsync
@EnableDiscoveryClient
@EnableScheduling
@EnableCaching
public class CurrentAccountApplication {

	public static void main(String[] args) {
		SpringApplication.run(CurrentAccountApplication.class, args);
	}

}
