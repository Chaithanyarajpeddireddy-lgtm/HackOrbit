package com.hackorbit.admin.dto;

import com.hackorbit.users.UserRole;

public record UpdateAdminUserRequest(
        UserRole role,
        Boolean enabled,
        String name
) {}
