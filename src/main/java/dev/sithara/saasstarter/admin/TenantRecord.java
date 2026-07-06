package dev.sithara.saasstarter.admin;

import java.time.Instant;

/** A row in the master database's tenant registry. */
public record TenantRecord(
        String id,
        String displayName,
        String databaseName,
        TenantStatus status,
        Instant createdAt) {

    public enum TenantStatus { PROVISIONING, ACTIVE, FAILED }
}
