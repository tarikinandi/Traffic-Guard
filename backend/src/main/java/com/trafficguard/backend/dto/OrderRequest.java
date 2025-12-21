package com.trafficguard.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderRequest(
        @NotBlank(message = "Müşteri adı boş olamaz")
        String customerName,

        @NotBlank(message = "Ürün adı boş olamaz")
        String product,

        @Min(value = 1, message = "Adet en az 1 olmalıdır")
        int quantity,

        @NotNull(message = "Fiyat boş olamaz")
        @Min(value = 0, message = "Fiyat negatif olamaz")
        BigDecimal price
) {
}
