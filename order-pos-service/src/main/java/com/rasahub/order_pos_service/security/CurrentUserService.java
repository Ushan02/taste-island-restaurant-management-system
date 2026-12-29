package com.rasahub.order_pos_service.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@Service
public class CurrentUserService {


    public OrderUserPrincipal getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication is required"
            );
        }

        if (!(authentication.getPrincipal()
                instanceof OrderUserPrincipal principal)) {

            throw new AccessDeniedException(
                    "Invalid authenticated user"
            );
        }

        return principal;
    }


    public Long getCurrentAccountId() {

        return getCurrentUser().getAccountId();
    }


    public String getCurrentRole() {

        return getCurrentUser().getRole();
    }


    public Long getCurrentBranchId() {

        return getCurrentUser().getBranchId();
    }

    public void validatePosBranchAccess(Long requestedBranchId) {

        OrderUserPrincipal currentUser = getCurrentUser();

        String role = currentUser.getRole();

        Long assignedBranchId = currentUser.getBranchId();

        if (!"CASHIER".equals(role)
                && !"BRANCH_MANAGER".equals(role)) {

            throw new AccessDeniedException(
                    "You are not authorized to manage POS orders"
            );
        }

        if (assignedBranchId == null || assignedBranchId <= 0) {

            throw new AccessDeniedException(
                    "No valid branch assigned to this account"
            );
        }

        if (!assignedBranchId.equals(requestedBranchId)) {

            throw new AccessDeniedException(
                    "You cannot access orders from another branch"
            );
        }
    }
}