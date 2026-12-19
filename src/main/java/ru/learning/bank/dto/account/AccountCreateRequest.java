package ru.learning.bank.dto.account;

import jakarta.validation.constraints.*;

public record AccountCreateRequest(
        @NotNull @Positive Long clientId,
        @Size(min = 1, max = 100) @Pattern(regexp = "(?s).*\\S.*") String name
) {}
