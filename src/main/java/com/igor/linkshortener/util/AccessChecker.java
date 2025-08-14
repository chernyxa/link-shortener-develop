package com.igor.linkshortener.util;

import com.igor.linkshortener.property.LinkShortenerProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component("accessChecker")
@RequiredArgsConstructor
public class AccessChecker {

    private final LinkShortenerProperty prop;

    public boolean canEdit(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(prop.accessGroups().edit()::contains);
    }

    public boolean canRead(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role ->
                        prop.accessGroups().read().contains(role) ||
                                prop.accessGroups().edit().contains(role)
                );
    }
}
