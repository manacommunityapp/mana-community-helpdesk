package com.manacommunity.helpdesk.security;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.GrantedAuthority;

public final class HelpdeskTenantSupport {

    private HelpdeskTenantSupport() {}

    public static Long resolveCommunityId(UserPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        if (principal.getAppUser() != null && principal.getAppUser().getCommunity() != null) {
            return principal.getAppUser().getCommunity().getId();
        }
        if (principal.getCommunityId() != null) {
            return principal.getCommunityId();
        }
        throw new UnauthorizedActionException("Community context required");
    }

    public static boolean isSuperAdmin(UserPrincipal principal) {
        return hasRole(principal, "ROLE_SUPER_ADMIN");
    }

    public static void verifySameCommunity(UserPrincipal principal, Long recordCommunityId, String entityName) {
        if (principal == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        if (isSuperAdmin(principal)) {
            return;
        }
        Long callerCommunityId = resolveCommunityId(principal);
        if (!callerCommunityId.equals(recordCommunityId)) {
            throw new UnauthorizedActionException("Access denied: " + entityName + " belongs to another community");
        }
    }

    public static void verifySameCommunity(Long callerCommunityId, Long recordCommunityId, String entityName) {
        if (callerCommunityId == null || !callerCommunityId.equals(recordCommunityId)) {
            throw new UnauthorizedActionException("Access denied: " + entityName + " belongs to another community");
        }
    }

    private static boolean hasRole(UserPrincipal principal, String role) {
        if (principal.getAuthorities() != null) {
            for (GrantedAuthority ga : principal.getAuthorities()) {
                if (role.equalsIgnoreCase(ga.getAuthority())) {
                    return true;
                }
            }
        }
        return principal.getAppUser() != null
                && principal.getAppUser().getRole() != null
                && ("ROLE_" + principal.getAppUser().getRole()).equalsIgnoreCase(role);
    }
}
