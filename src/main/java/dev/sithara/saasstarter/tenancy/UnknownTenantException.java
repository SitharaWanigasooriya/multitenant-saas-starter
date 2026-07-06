package dev.sithara.saasstarter.tenancy;

public class UnknownTenantException extends RuntimeException {

    public UnknownTenantException(String tenantId) {
        super("Unknown or inactive tenant '" + tenantId + "'");
    }
}
