package com.omnistore.config;

import com.omnistore.repository.StoreConfigRepository;
import com.omnistore.service.AuthService;
import com.omnistore.service.StorePresetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StoreConfigRepository storeConfigRepository;
    private final StorePresetService storePresetService;
    private final AuthService authService;

    public DataSeeder(StoreConfigRepository storeConfigRepository,
                      StorePresetService storePresetService,
                      AuthService authService) {
        this.storeConfigRepository = storeConfigRepository;
        this.storePresetService = storePresetService;
        this.authService = authService;
    }

    @Override
    public void run(ApplicationArguments args) {
        authService.ensureDefaultAdminExists();
        if (storeConfigRepository.count() == 0) {
            log.info("Database is empty — seeding default FASHION store preset...");
            storePresetService.applyPreset("FASHION");
            log.info("Default store preset seeded successfully.");
        }
    }
}
