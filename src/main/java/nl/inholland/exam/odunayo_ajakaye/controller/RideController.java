package nl.inholland.exam.odunayo_ajakaye.controller;

import jakarta.validation.Valid;
import nl.inholland.exam.odunayo_ajakaye.dto.RideRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.RideResponseDto;
import nl.inholland.exam.odunayo_ajakaye.dto.RideUpdateRequestDto;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import nl.inholland.exam.odunayo_ajakaye.mapper.RideMapper;
import nl.inholland.exam.odunayo_ajakaye.service.RideService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rides")
public class RideController {
    private final RideService rideService;
    private final RideMapper rideMapper;

    public RideController(RideService rideService, RideMapper rideMapper) {
        this.rideService = rideService;
        this.rideMapper = rideMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RideResponseDto create(@RequestBody @Valid RideRequestDto request) {
        return rideMapper.toResponseDto(rideService.create(request));
    }

    @GetMapping
    public List<RideResponseDto> getAll(
            @RequestParam(required = false) RideStatus status,
            @RequestParam(required = false) Long taxiId
    ) {
        return rideService.findAll(status, taxiId).stream().map(rideMapper::toResponseDto).toList();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('DRIVER')")
    public RideResponseDto update(
            @PathVariable long id,
            @RequestBody RideUpdateRequestDto request
    ) {
        return rideMapper.toResponseDto(rideService.update(id, request));
    }
}
