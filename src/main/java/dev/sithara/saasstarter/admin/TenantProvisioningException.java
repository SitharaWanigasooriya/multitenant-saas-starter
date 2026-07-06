package dev.sithara.saasstarter.admin;

public class TenantProvisioningException extends RuntimeException {

    public TenantProvisioningException(String tenantId, Throwable cause) {
        super("Provisioning failed for tenant '" + tenantId + "'", cause);
    }
}
