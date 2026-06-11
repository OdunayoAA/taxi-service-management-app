package nl.inholland.exam.odunayo_ajakaye.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;

import java.time.LocalDateTime;

public record RideRequestDto(
        @NotBlank(message = "Pickup location is required")
        String pickupLocation,

        @NotBlank(message = "Dropoff location is required")
        String dropoffLocation,

        @NotNull(message = "Taxi id is required")
        Long taxiId,

        @NotNull(message = "Pickup date time is required")
        @FutureOrPresent(message = "Pickup date time must not be in the past")
        LocalDateTime pickupDateTime,

        @NotNull(message = "Status is required")
        RideStatus status
) {
}
