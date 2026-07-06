package dev.sithara.saasstarter.tenancy;

/**
 * Holds the tenant of the current request thread. Set by {@code TenantFilter},
 * read by {@code TenantIdentifierResolver}, and always cleared in a finally
 * block so pooled threads never leak a tenant into the next request.
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(String tenantId) {
        CURRENT.set(tenantId);
    }

    public static String get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
