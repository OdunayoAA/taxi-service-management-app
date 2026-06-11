package nl.inholland.exam.odunayo_ajakaye.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DriverRequestDto(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "License number is required")
        String licenseNumber,

        @NotBlank(message = "Password is required")
        String password,

        @NotNull(message = "Taxi id is required")
        Long taxiId
) {
}
