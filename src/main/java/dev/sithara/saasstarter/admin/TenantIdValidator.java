package dev.sithara.saasstarter.admin;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Tenant ids end up inside a CREATE DATABASE statement, and DDL identifiers
 * cannot be bound as prepared-statement parameters — so this whitelist
 * validation is the security boundary that makes string-built DDL safe.
 * Lowercase letters, digits and underscores only, starting with a letter.
 */
public final class TenantIdValidator {

    private static final Pattern VALID = Pattern.compile("^[a-z][a-z0-9_]{0,29}$");

    private static final Set<String> RESERVED =
            Set.of("master", "postgres", "template0", "template1", "public", "admin");

    private TenantIdValidator() {}

    public static void requireValid(String tenantId) {
        if (tenantId == null || !VALID.matcher(tenantId).matches()) {
            throw new InvalidTenantIdException(
                    "Tenant id must match [a-z][a-z0-9_]{0,29} (got: '" + tenantId + "')");
        }
        if (RESERVED.contains(tenantId)) {
            throw new InvalidTenantIdException("Tenant id '" + tenantId + "' is reserved");
        }
    }
}
