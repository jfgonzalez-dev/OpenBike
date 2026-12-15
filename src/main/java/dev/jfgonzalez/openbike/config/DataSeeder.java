package dev.jfgonzalez.openbike.config;

import javax.sql.DataSource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import dev.jfgonzalez.openbike.repository.CompeticionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final DatabaseSeeder databaseSeeder;

    @Bean
    @Profile("!prod")
    CommandLineRunner seedDatabase() {
        return args -> databaseSeeder.seedIfEmpty();
    }

    @Slf4j
    @Component
    @RequiredArgsConstructor
    public static class DatabaseSeeder {

        private final CompeticionRepository competicionRepository;
        private final DataSource dataSource;

        public void seedIfEmpty() {
            if (competicionRepository.count() > 0) {
                log.info("Database already contains data; skipping DataSeeder.");
                return;
            }

            ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                    false,
                    false,
                    "UTF-8",
                    new ClassPathResource("sql/seed.sql")
            );
            populator.execute(dataSource);
            log.info("Database seeded successfully from classpath:sql/seed.sql.");
        }
    }
}