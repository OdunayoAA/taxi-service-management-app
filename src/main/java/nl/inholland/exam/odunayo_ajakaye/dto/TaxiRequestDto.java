package nl.inholland.exam.odunayo_ajakaye.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TaxiRequestDto(
        @NotBlank(message = "License plate is required")
        String licensePlate,

        @NotBlank(message = "Model is required")
        String model,

        @Min(value = 1, message = "Passenger capacity must be at least 1")
        int passengerCapacity
) {
}
