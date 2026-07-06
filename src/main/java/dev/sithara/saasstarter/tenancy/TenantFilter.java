package dev.sithara.saasstarter.tenancy;

import dev.sithara.saasstarter.admin.TenantAdminRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Binds each /api/** request to a tenant from the X-Tenant-Id header.
 *
 * Trusting a raw header is a demo simplification: in a real deployment this
 * value comes from a verified source — e.g. a JWT claim stamped by an API
 * gateway after authentication (see the companion tenant-aware-api-gateway
 * project, which emits exactly this header from a validated token).
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    public static final String TENANT_HEADER = "X-Tenant-Id";

    private final TenantAdminRepository tenants;

    public TenantFilter(TenantAdminRepository tenants) {
        this.tenants = tenants;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String tenantId = request.getHeader(TENANT_HEADER);
        if (tenantId == null || tenantId.isBlank()) {
            reject(response, HttpStatus.BAD_REQUEST, "Missing " + TENANT_HEADER + " header");
            return;
        }
        // One registry lookup per request; cache (e.g. Caffeine, short TTL) in production.
        if (tenants.findActive(tenantId).isEmpty()) {
            reject(response, HttpStatus.NOT_FOUND, "Unknown or inactive tenant '" + tenantId + "'");
            return;
        }

        TenantContext.set(tenantId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void reject(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
