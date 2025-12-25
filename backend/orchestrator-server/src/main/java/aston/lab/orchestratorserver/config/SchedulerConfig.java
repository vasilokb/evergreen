package aston.lab.orchestratorserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
@EnableScheduling
public class SchedulerConfig {

    @Bean(name = "limitApprovalScheduler")
    public TaskScheduler limitApprovalScheduler() {

        return createScheduler(5, "LimitApproval-");
    }

    @Bean(name = "limitUpdatingScheduler")
    public TaskScheduler limitUpdatingScheduler() {
        return createScheduler(5, "LimitUpdating-");
    }

    private ThreadPoolTaskScheduler createScheduler(int poolSize, String threadPrefix) {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(poolSize);
        scheduler.setThreadNamePrefix(threadPrefix);
        return scheduler;
    }
}
