package com.nextstep.api.identity;

public record AuthUserPrincipal(
        String id,
        String email,
        UserRole role
) {
}
