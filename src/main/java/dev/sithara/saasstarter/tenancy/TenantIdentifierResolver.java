package dev.sithara.saasstarter.tenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Tells Hibernate which tenant the current session belongs to. Hibernate
 * requires a non-null identifier even outside a request (e.g. at bootstrap),
 * so {@link #MASTER} is returned as a fallback — the connection provider maps
 * it to the master datasource, where no tenant tables exist, so an accidental
 * tenant-less query fails loudly instead of reading another tenant's data.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    public static final String MASTER = "master";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.get();
        return tenantId != null ? tenantId : MASTER;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
