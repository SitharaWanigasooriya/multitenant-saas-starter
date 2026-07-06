package dev.sithara.saasstarter.admin;

public class TenantAlreadyExistsException extends RuntimeException {

    public TenantAlreadyExistsException(String tenantId) {
        super("Tenant '" + tenantId + "' already exists");
    }
}
