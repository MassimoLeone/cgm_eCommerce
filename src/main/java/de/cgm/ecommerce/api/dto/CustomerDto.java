package de.cgm.ecommerce.api.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CustomerDto(
    UUID id,
    @NotBlank String fullName,
    @Email @NotBlank String email,
    boolean active
) {}