package dev.sithara.saasstarter.tenancy;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.sithara.saasstarter.admin.TenantAdminRepository;
import dev.sithara.saasstarter.admin.TenantRecord;
import dev.sithara.saasstarter.config.MultiTenancyProperties;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lazily creates and caches one small Hikari pool per tenant, using the
 * tenant registry in the master database as the source of truth.
 *
 * A pool per tenant is the simplest correct model and fine for tens of
 * tenants. At hundreds+, prefer schema-per-tenant with a shared pool
 * (switching via search_path) or an external pooler such as PgBouncer.
 */
@Component
public class TenantDataSourceRegistry {

    private final Map<String, HikariDataSource> dataSources = new ConcurrentHashMap<>();
    private final TenantAdminRepository tenants;
    private final MultiTenancyProperties properties;

    public TenantDataSourceRegistry(TenantAdminRepository tenants, MultiTenancyProperties properties) {
        this.tenants = tenants;
        this.properties = properties;
    }

    public DataSource dataSourceFor(String tenantId) {
        return dataSources.computeIfAbsent(tenantId, this::create);
    }

    private HikariDataSource create(String tenantId) {
        TenantRecord tenant = tenants.findActive(tenantId)
                .orElseThrow(() -> new UnknownTenantException(tenantId));

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.urlFor(tenant.databaseName()));
        config.setUsername(properties.username());
        config.setPassword(properties.password());
        config.setMaximumPoolSize(properties.poolSizePerTenant());
        config.setPoolName("tenant-" + tenantId);
        return new HikariDataSource(config);
    }

    /** Closes and forgets a tenant's pool (offboarding, credential rotation). */
    public void evict(String tenantId) {
        HikariDataSource dataSource = dataSources.remove(tenantId);
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
