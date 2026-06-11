package nl.inholland.exam.odunayo_ajakaye.service;

import nl.inholland.exam.odunayo_ajakaye.dto.LoginRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.LoginResponseDto;
import nl.inholland.exam.odunayo_ajakaye.mapper.DriverMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final DriverService driverService;
    private final DriverMapper driverMapper;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            DriverService driverService,
            DriverMapper driverMapper,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.driverService = driverService;
        this.driverMapper = driverMapper;
        this.jwtService = jwtService;
    }

    public LoginResponseDto login(LoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.name(), request.password())
        );

        var driver = driverService.findByName(request.name());
        return new LoginResponseDto(jwtService.generateToken(driver), driverMapper.toResponseDto(driver));
    }
}
