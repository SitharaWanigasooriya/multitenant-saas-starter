package dev.sithara.saasstarter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * How tenant databases are reached. The same PostgreSQL credentials are used
 * for every tenant here; a hardened deployment would create a dedicated,
 * least-privilege role per tenant during provisioning.
 */
@ConfigurationProperties(prefix = "multitenancy")
public record MultiTenancyProperties(
        String jdbcUrlTemplate,
        String username,
        String password,
        String databasePrefix,
        int poolSizePerTenant) {

    public String urlFor(String databaseName) {
        return jdbcUrlTemplate.formatted(databaseName);
    }

    public String databaseNameFor(String tenantId) {
        return databasePrefix + tenantId;
    }
}
