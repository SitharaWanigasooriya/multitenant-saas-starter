package dev.sithara.saasstarter.admin;

import dev.sithara.saasstarter.config.MultiTenancyProperties;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Runs the tenant-schema migrations (db/migration/tenant) against a tenant
 * database — once at provisioning, and against every active tenant on each
 * startup so all tenant schemas stay current as the app evolves.
 */
@Component
public class TenantSchemaMigrator implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TenantSchemaMigrator.class);

    private final TenantAdminRepository tenants;
    private final MultiTenancyProperties properties;

    public TenantSchemaMigrator(TenantAdminRepository tenants, MultiTenancyProperties properties) {
        this.tenants = tenants;
        this.properties = properties;
    }

    public void migrate(String databaseName) {
        Flyway.configure()
                .dataSource(properties.urlFor(databaseName), properties.username(), properties.password())
                .locations("classpath:db/migration/tenant")
                .load()
                .migrate();
    }

    @Override
    public void run(ApplicationArguments args) {
        for (TenantRecord tenant : tenants.findAllActive()) {
            log.info("Migrating tenant database {}", tenant.databaseName());
            migrate(tenant.databaseName());
        }
    }
}
