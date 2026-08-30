package com.rest.server.domain.community.crawler;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.tomshardware", name = "run-once", havingValue = "true")
public class TomshardwareOneTimeImportRunner implements ApplicationRunner {

    private final TomshardwareIngestionService ingestionService;
    private final ConfigurableApplicationContext applicationContext;

    @Override
    public void run(ApplicationArguments args) {
        ingestionService.importDailyArticles();
        SpringApplication.exit(applicationContext);
    }
}
