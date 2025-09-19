package com.example.gamestolik.model;

import org.springframework.security.core.GrantedAuthority;

public enum RoleEnum implements GrantedAuthority {
    ADMIN, SELLER, BUYER;

    @Override
    public String getAuthority() {
        return name();
    }
}
