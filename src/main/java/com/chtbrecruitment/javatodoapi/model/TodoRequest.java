package com.chtbrecruitment.javatodoapi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TodoRequest(
        @NotNull @Positive Integer userId,
        @NotBlank String title,
        @NotNull Boolean completed) {
}
