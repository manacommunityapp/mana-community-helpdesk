package com.manacommunity.helpdesk;

import com.manacommunity.common.util.SecurityErrorWriter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.manacommunity.helpdesk", "com.manacommunity.common.security", "com.manacommunity.common.outbox", "com.manacommunity.common.notification"})
@EnableJpaRepositories(basePackages = {"com.manacommunity.helpdesk.repository", "com.manacommunity.common.user.repository", "com.manacommunity.common.repository", "com.manacommunity.common.outbox"})
@EntityScan(basePackages = {"com.manacommunity.helpdesk.model", "com.manacommunity.common.user.model", "com.manacommunity.common.model", "com.manacommunity.common.outbox"})
@EnableScheduling
public class HelpdeskApplication {

    @Bean
    public SecurityErrorWriter securityErrorWriter() {
        return new SecurityErrorWriter();
    }

    public static void main(String[] args) {
        SpringApplication.run(HelpdeskApplication.class, args);
    }
}
