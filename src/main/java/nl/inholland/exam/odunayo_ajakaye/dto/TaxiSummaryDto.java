package nl.inholland.exam.odunayo_ajakaye.dto;

public record TaxiSummaryDto(
        long id,
        String licensePlate,
        String model,
        int passengerCapacity
) {
}
