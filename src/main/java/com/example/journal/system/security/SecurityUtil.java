package com.example.journal.system.security;

import com.example.journal.system.entity.UserAccount;
import com.example.journal.system.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityUtil {

    private static UserAccountRepository userAccountRepository;

    public SecurityUtil(UserAccountRepository userAccountRepository) {
        SecurityUtil.userAccountRepository = userAccountRepository;
    }

    public static UserAccount getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;

        return userAccountRepository.findByUsername(auth.getName()).orElse(null);
    }

    public static boolean isAdmin() {
        UserAccount userAccount = getCurrentUser();
        return userAccount != null && userAccount.getRole().equals("ROLE_ADMIN");
    }

    public static UUID currentPatientId() {
        UserAccount userAccount = getCurrentUser();
        return userAccount != null ? userAccount.getPatientId() : null;
    }
}
