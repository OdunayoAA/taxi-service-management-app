package nl.inholland.exam.odunayo_ajakaye.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Password is required")
        String password
) {
}
