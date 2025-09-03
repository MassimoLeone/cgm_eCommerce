package de.cgm.ecommerce.demo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Seeds demo data on startup (demo profile only) if database is empty.
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private final DemoDataService service;

    public DemoDataSeeder(DemoDataService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        service.seedIfEmpty();
    }
}
