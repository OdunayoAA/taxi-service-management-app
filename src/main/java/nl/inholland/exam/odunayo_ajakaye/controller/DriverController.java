package nl.inholland.exam.odunayo_ajakaye.controller;

import jakarta.validation.Valid;
import nl.inholland.exam.odunayo_ajakaye.dto.DriverRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.DriverResponseDto;
import nl.inholland.exam.odunayo_ajakaye.mapper.DriverMapper;
import nl.inholland.exam.odunayo_ajakaye.service.DriverService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/drivers")
public class DriverController {
    private final DriverService driverService;
    private final DriverMapper driverMapper;

    public DriverController(DriverService driverService, DriverMapper driverMapper) {
        this.driverService = driverService;
        this.driverMapper = driverMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriverResponseDto create(@RequestBody @Valid DriverRequestDto request) {
        return driverMapper.toResponseDto(driverService.create(request));
    }
}
