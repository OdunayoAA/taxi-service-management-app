package nl.inholland.exam.odunayo_ajakaye.dto;

public record LoginResponseDto(
        String token,
        DriverResponseDto driver
) {
}
