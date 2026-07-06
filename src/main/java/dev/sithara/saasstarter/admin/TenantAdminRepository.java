package dev.sithara.saasstarter.admin;

import dev.sithara.saasstarter.admin.TenantRecord.TenantStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Tenant registry access, always against the master database. Uses plain SQL
 * (JdbcClient) on purpose: the JPA EntityManager is multi-tenant-routed and
 * must never be used for control-plane data.
 */
@Repository
public class TenantAdminRepository {

    private static final RowMapper<TenantRecord> ROW_MAPPER = (rs, rowNum) -> new TenantRecord(
            rs.getString("id"),
            rs.getString("display_name"),
            rs.getString("database_name"),
            TenantStatus.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at").toInstant());

    private final JdbcClient jdbc;

    public TenantAdminRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(TenantRecord tenant) {
        jdbc.sql("""
                insert into tenant (id, display_name, database_name, status, created_at)
                values (:id, :displayName, :databaseName, :status, :createdAt)
                """)
                .param("id", tenant.id())
                .param("displayName", tenant.displayName())
                .param("databaseName", tenant.databaseName())
                .param("status", tenant.status().name())
                .param("createdAt", Timestamp.from(tenant.createdAt()))
                .update();
    }

    public void updateStatus(String tenantId, TenantStatus status) {
        jdbc.sql("update tenant set status = :status where id = :id")
                .param("status", status.name())
                .param("id", tenantId)
                .update();
    }

    public Optional<TenantRecord> findById(String tenantId) {
        return jdbc.sql("select * from tenant where id = :id")
                .param("id", tenantId)
                .query(ROW_MAPPER)
                .optional();
    }

    public Optional<TenantRecord> findActive(String tenantId) {
        return jdbc.sql("select * from tenant where id = :id and status = 'ACTIVE'")
                .param("id", tenantId)
                .query(ROW_MAPPER)
                .optional();
    }

    public List<TenantRecord> findAll() {
        return jdbc.sql("select * from tenant order by created_at")
                .query(ROW_MAPPER)
                .list();
    }

    public List<TenantRecord> findAllActive() {
        return jdbc.sql("select * from tenant where status = 'ACTIVE' order by created_at")
                .query(ROW_MAPPER)
                .list();
    }
}
