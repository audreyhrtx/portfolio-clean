package com.porfolio.portfolio.dto;

import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaintRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 8000) String description,
        @NotBlank @Size(max = 255) String category,
        @NotNull @DecimalMin("0.0") @DecimalMax("1000000") Double price,
        @Size(max = 20) List<@NotBlank @Size(max = 255) String> dimensions,
        @Pattern(regexp = "available|sold") String status,
        @Min(0) @Max(10000) Integer quantity,
        // chemin local ("/images/x.jpg") ou https, jamais "//hote" ni http/javascript
        @Size(max = 20) List<@Pattern(regexp = "^(/(?!/)|https://)\\S{1,500}$") String> imageUrls) {
}
