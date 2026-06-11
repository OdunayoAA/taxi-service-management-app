package nl.inholland.exam.odunayo_ajakaye.controller;

import jakarta.validation.Valid;
import nl.inholland.exam.odunayo_ajakaye.dto.LoginRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.LoginResponseDto;
import nl.inholland.exam.odunayo_ajakaye.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody @Valid LoginRequestDto request) {
        return authService.login(request);
    }
}
