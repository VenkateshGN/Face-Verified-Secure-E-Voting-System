package com.votesystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Holds container/pod-level tenant isolation configuration.
 * When APP_ORG_NAME is unset or "ALL", the instance runs in shared multi-organization mode.
 * When APP_ORG_NAME is set to a specific organization (e.g., "CRCE College"), the pod/container
 * operates as a dedicated isolated service for that organization.
 */
@Component
public class TenantConfig {

    @Value("${app.tenant.organization:ALL}")
    private String tenantOrganization;

    @Value("${app.tenant.type:GENERAL}")
    private String tenantType;

    @Value("${app.tenant.election-title:}")
    private String tenantElectionTitle;

    @Value("${app.tenant.admin-username:}")
    private String tenantAdminUsername;

    @Value("${app.tenant.admin-password:}")
    private String tenantAdminPassword;

    public boolean isDedicatedOrgMode() {
        return tenantOrganization != null
                && !tenantOrganization.isBlank()
                && !"ALL".equalsIgnoreCase(tenantOrganization.trim());
    }

    public String getTenantOrganization() {
        return isDedicatedOrgMode() ? tenantOrganization.trim() : "ALL";
    }

    public String getTenantType() {
        return (tenantType != null && !tenantType.isBlank()) ? tenantType.trim() : "GENERAL";
    }

    public String getTenantElectionTitle() {
        if (tenantElectionTitle != null && !tenantElectionTitle.isBlank()) {
            return tenantElectionTitle.trim();
        }
        if (isDedicatedOrgMode()) {
            return getTenantOrganization() + " Leadership Election 2026";
        }
        return "Annual Leadership Election 2026";
    }

    public String getTenantAdminUsername() {
        return tenantAdminUsername != null ? tenantAdminUsername.trim() : "";
    }

    public String getTenantAdminPassword() {
        return tenantAdminPassword != null ? tenantAdminPassword : "";
    }
}
