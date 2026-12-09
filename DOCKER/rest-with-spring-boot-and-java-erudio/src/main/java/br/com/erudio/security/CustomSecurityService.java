package br.com.erudio.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Custom security service for advanced authorization checks.
 * Provides utility methods for fine-grained authorization logic in @PreAuthorize expressions.
 * Usage: @PreAuthorize("@customSecurityService.isCurrentUser(#userId)")
 */
@Service("customSecurityService")
public class CustomSecurityService {

    /**
     * Check if the given userId matches the currently authenticated user's ID.
     * Enables ownership-based authorization checks.
     *
     * @param userId The user ID to check
     * @return true if userId matches authenticated principal ID, false otherwise
     */
    public boolean isCurrentUser(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        // For UserDetails implementations that have getId()
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            // Cast to your User class if it has getId()
            // This assumes your User class is the principal and has getId() method
            if (principal instanceof br.com.erudio.model.User) {
                Long currentUserId = ((br.com.erudio.model.User) principal).getId();
                return currentUserId != null && currentUserId.equals(userId);
            }
        }

        return false;
    }

    /**
     * Check if the currently authenticated user has a specific role.
     * Provides additional role checking capability beyond @PreAuthorize hasAnyRole().
     *
     * @param role The role to check (e.g., "ADMIN", "MANAGER", "COMMON_USER")
     * @return true if user has the specified role, false otherwise
     */
    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    /**
     * Check if the currently authenticated user has any of the specified roles.
     *
     * @param roles The roles to check (e.g., "ADMIN", "MANAGER")
     * @return true if user has at least one of the specified roles, false otherwise
     */
    public boolean hasAnyRole(String... roles) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> {
                    String auth = authority.getAuthority();
                    for (String role : roles) {
                        if (auth.equals(role)) {
                            return true;
                        }
                    }
                    return false;
                });
    }
}
