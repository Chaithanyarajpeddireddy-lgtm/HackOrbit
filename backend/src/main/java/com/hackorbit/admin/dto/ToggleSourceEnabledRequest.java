package com.hackorbit.admin.dto;

import jakarta.validation.constraints.NotNull;

public record ToggleSourceEnabledRequest(@NotNull Boolean enabled) {}
