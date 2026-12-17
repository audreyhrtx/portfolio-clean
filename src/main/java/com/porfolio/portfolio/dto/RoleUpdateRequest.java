package com.porfolio.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RoleUpdateRequest(@NotBlank @Pattern(regexp = "USER|ADMIN") String role) {
}
