package dev.sithara.saasstarter.config;

import dev.sithara.saasstarter.tenancy.TenantConnectionProvider;
import dev.sithara.saasstarter.tenancy.TenantIdentifierResolver;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Plugs the DATABASE multi-tenancy strategy into the auto-configured
 * EntityManagerFactory: Hibernate asks {@link TenantIdentifierResolver} who
 * the current tenant is and {@link TenantConnectionProvider} for a connection
 * to that tenant's database — every repository call is tenant-routed with no
 * changes to entities or repositories.
 */
@Configuration
public class HibernateMultiTenancyConfig {

    @Bean
    public HibernatePropertiesCustomizer multiTenancyCustomizer(TenantConnectionProvider connectionProvider,
                                                                TenantIdentifierResolver identifierResolver) {
        return properties -> {
            properties.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, connectionProvider);
            properties.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, identifierResolver);
        };
    }
}
