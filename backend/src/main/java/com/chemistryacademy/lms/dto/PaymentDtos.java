package com.chemistryacademy.lms.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class PaymentDtos {
    public record SubmitRequest(@NotNull Long courseId, @NotBlank String transactionId, @NotNull @DecimalMin("0.01") BigDecimal amount, String note) {}
    public record ReviewRequest(@NotNull Boolean approve, String note) {}
}
