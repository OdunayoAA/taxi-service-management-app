package nl.inholland.exam.odunayo_ajakaye.dto;

import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;

import java.time.LocalDateTime;

public record RideResponseDto(
        long id,
        String pickupLocation,
        String dropoffLocation,
        LocalDateTime pickupDateTime,
        LocalDateTime dropoffDateTime,
        RideStatus status,
        TaxiSummaryDto taxi
) {
}
