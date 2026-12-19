package ru.learning.bank.dto.client;

import jakarta.validation.constraints.*;

public record ClientUpdateRequest(
        @Size(min = 1, max = 100) @Pattern(regexp = "(?s).*\\S.*") String name,
        @Email @Size(min = 1, max = 254) String email,
        @Min(18) @Max(120) Integer age
) {}
