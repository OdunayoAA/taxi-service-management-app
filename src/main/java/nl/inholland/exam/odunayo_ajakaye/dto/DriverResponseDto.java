package nl.inholland.exam.odunayo_ajakaye.dto;

public record DriverResponseDto(
        long id,
        String name,
        String licenseNumber,
        Long taxiId
) {
}
