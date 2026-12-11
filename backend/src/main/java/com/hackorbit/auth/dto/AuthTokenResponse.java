package com.hackorbit.auth.dto;

import com.hackorbit.users.UserSummaryDto;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UserSummaryDto user
) {}
