
package com.campusconnect.auth.dto;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        List<String> roles
) {}
