package uz.pdp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner migrate(TenantMigration tenantMigration) {
        return args -> tenantMigration.run();
    }
}
