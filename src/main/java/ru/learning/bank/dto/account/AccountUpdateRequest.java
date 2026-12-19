package ru.learning.bank.dto.account;

import jakarta.validation.constraints.*;

public record AccountUpdateRequest(@NotBlank @Size(max = 100) String name) {}
