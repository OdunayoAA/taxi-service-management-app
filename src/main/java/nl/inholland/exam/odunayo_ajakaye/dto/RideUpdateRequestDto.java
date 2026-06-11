package nl.inholland.exam.odunayo_ajakaye.dto;

import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;

import java.time.LocalDateTime;

public record RideUpdateRequestDto(
        String dropoffLocation,
        LocalDateTime dropoffDateTime,
        RideStatus status
) {
}
