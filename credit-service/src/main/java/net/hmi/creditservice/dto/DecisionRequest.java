package net.hmi.creditservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import net.hmi.creditservice.entities.CreditStatus;

public record DecisionRequest(@NotNull CreditStatus decision, @NotBlank String reason) { }
