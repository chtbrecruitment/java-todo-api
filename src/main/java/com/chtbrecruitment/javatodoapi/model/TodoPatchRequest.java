package com.chtbrecruitment.javatodoapi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TodoPatchRequest(
        @Positive Integer userId,
        @NotBlank String title,
        Boolean completed) {
}
