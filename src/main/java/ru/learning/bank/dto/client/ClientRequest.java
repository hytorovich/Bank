package ru.learning.bank.dto.client;

import jakarta.validation.constraints.*;

public record ClientRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull @Min(18) @Max(120) Integer age,
        @NotBlank @Size(min = 8, max = 72) String password
) {}
