package com.hackorbit.admin.dto;

import com.hackorbit.registrations.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRegistrationStatusRequest(@NotNull ApplicationStatus status) {}
