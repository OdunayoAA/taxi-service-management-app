package nl.inholland.exam.odunayo_ajakaye.dto;

import java.util.List;

public record TaxiResponseDto(
        long id,
        String licensePlate,
        String model,
        int passengerCapacity,
        DriverSummaryDto driver,
        List<RideResponseDto> rides
) {
}
