package com.java.fastfood.audit;

import com.java.fastfood.security.CurrentUser;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuditRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        AuditRevisionEntity revision = (AuditRevisionEntity) revisionEntity;
        revision.setAuthor(resolveCurrentAuthor());
    }

    private String resolveCurrentAuthor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return AuditorAwareImpl.SYSTEM_AUDITOR;
        }
        if (authentication.getPrincipal() instanceof CurrentUser currentUser && currentUser.username() != null) {
            return currentUser.username();
        }
        String name = authentication.getName();
        return (name == null || name.isBlank() || "anonymousUser".equals(name))
                ? AuditorAwareImpl.SYSTEM_AUDITOR
                : name;
    }
}