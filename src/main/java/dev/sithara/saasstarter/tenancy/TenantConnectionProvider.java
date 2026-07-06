package dev.sithara.saasstarter.tenancy;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.hibernate.service.UnknownUnwrapTypeException;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Hands Hibernate a JDBC connection for the requested tenant, backed by the
 * per-tenant connection pools in {@link TenantDataSourceRegistry}.
 */
@Component
public class TenantConnectionProvider implements MultiTenantConnectionProvider<String> {

    private final DataSource masterDataSource;
    private final TenantDataSourceRegistry registry;

    public TenantConnectionProvider(DataSource masterDataSource, TenantDataSourceRegistry registry) {
        this.masterDataSource = masterDataSource;
        this.registry = registry;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return masterDataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantId) throws SQLException {
        if (TenantIdentifierResolver.MASTER.equals(tenantId)) {
            return getAnyConnection();
        }
        return registry.dataSourceFor(tenantId).getConnection();
    }

    @Override
    public void releaseConnection(String tenantId, Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        throw new UnknownUnwrapTypeException(unwrapType);
    }
}
