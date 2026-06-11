package nl.inholland.exam.odunayo_ajakaye.controller;

import jakarta.validation.Valid;
import nl.inholland.exam.odunayo_ajakaye.dto.TaxiRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.TaxiResponseDto;
import nl.inholland.exam.odunayo_ajakaye.mapper.TaxiMapper;
import nl.inholland.exam.odunayo_ajakaye.service.TaxiService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/taxis")
public class TaxiController {
    private final TaxiService taxiService;
    private final TaxiMapper taxiMapper;

    public TaxiController(TaxiService taxiService, TaxiMapper taxiMapper) {
        this.taxiService = taxiService;
        this.taxiMapper = taxiMapper;
    }

    @GetMapping
    public List<TaxiResponseDto> getAll() {
        return taxiService.findAll().stream().map(taxiMapper::toResponseDto).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaxiResponseDto create(@RequestBody @Valid TaxiRequestDto request) {
        return taxiMapper.toResponseDto(taxiService.create(request));
    }
}
