package net.hmi.creditservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SubmitCreditRequest(
        @NotNull @DecimalMin("1000") @DecimalMax("5000000") BigDecimal amount,
        @Min(6) @Max(360) int durationMonths) { }
