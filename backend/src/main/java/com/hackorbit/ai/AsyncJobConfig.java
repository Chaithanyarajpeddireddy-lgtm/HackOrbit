package com.hackorbit.ai;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncJobConfig {

    @Bean(name = "researchTaskExecutor")
    @Profile("test")
    public Executor syncTestExecutor() {
        return new SyncTaskExecutor();
    }

    @Bean(name = "researchTaskExecutor")
    @Profile("!test")
    public Executor asyncTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("hackorbit-ai-");
        executor.initialize();
        return executor;
    }
}
