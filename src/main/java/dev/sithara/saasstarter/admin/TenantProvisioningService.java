package dev.sithara.saasstarter.admin;

import dev.sithara.saasstarter.admin.TenantRecord.TenantStatus;
import dev.sithara.saasstarter.config.MultiTenancyProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;

/**
 * The tenant onboarding flow:
 *
 *   1. validate the tenant id (it becomes part of a DDL statement)
 *   2. register the tenant as PROVISIONING in the master registry
 *   3. CREATE DATABASE tenant_&lt;id&gt;
 *   4. run the tenant-schema Flyway migrations against the new database
 *   5. flip the registry entry to ACTIVE
 *
 * A failure after step 2 leaves the tenant in FAILED status rather than
 * half-provisioned-but-live; nothing routes to a tenant that isn't ACTIVE.
 * (Production systems typically run this as an async, retryable workflow.)
 */
@Service
public class TenantProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(TenantProvisioningService.class);

    private final DataSource masterDataSource;
    private final TenantAdminRepository tenants;
    private final TenantSchemaMigrator migrator;
    private final MultiTenancyProperties properties;

    public TenantProvisioningService(DataSource masterDataSource,
                                     TenantAdminRepository tenants,
                                     TenantSchemaMigrator migrator,
                                     MultiTenancyProperties properties) {
        this.masterDataSource = masterDataSource;
        this.tenants = tenants;
        this.migrator = migrator;
        this.properties = properties;
    }

    public synchronized TenantRecord provision(String tenantId, String displayName) {
        TenantIdValidator.requireValid(tenantId);
        if (tenants.findById(tenantId).isPresent()) {
            throw new TenantAlreadyExistsException(tenantId);
        }

        String databaseName = properties.databaseNameFor(tenantId);
        tenants.insert(new TenantRecord(tenantId, displayName, databaseName,
                TenantStatus.PROVISIONING, Instant.now()));

        try {
            createDatabase(databaseName);
            migrator.migrate(databaseName);
            tenants.updateStatus(tenantId, TenantStatus.ACTIVE);
            log.info("Provisioned tenant '{}' with database {}", tenantId, databaseName);
            return tenants.findById(tenantId).orElseThrow();
        } catch (Exception e) {
            tenants.updateStatus(tenantId, TenantStatus.FAILED);
            throw new TenantProvisioningException(tenantId, e);
        }
    }

    private void createDatabase(String databaseName) throws SQLException {
        // CREATE DATABASE cannot run inside a transaction or take bind
        // parameters. The identifier is safe to concatenate because it is
        // prefix + tenant id, and the id passed TenantIdValidator.
        try (Connection connection = masterDataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE \"" + databaseName + "\"");
        }
    }
}
