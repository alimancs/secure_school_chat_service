package com.flexisaf.secure_school_chat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class DevRosterSeedRunner implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DevRosterSeedRunner.class);
    private final DevRosterSeedService seedService;

    public DevRosterSeedRunner(DevRosterSeedService seedService) {
        this.seedService = seedService;
    }

    @Override
    public void run(String... args) {
        seedService.seed();
        logger.info("Development roster seeded. Accounts: admin@example.org, t1@example.org, "
                + "t2@example.org, s1@example.org, s2@example.org, s3@example.org, "
                + "p1@example.org, p2@example.org");
    }
}
